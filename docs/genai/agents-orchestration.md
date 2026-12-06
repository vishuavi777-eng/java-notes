# Agentic AI and orchestration

A tool-using agent is an application in which a model can choose subsequent actions using its goal and observations. Agentic AI describes systems with this kind of iterative, bounded decision-making. A single model call returning a JSON classification is not necessarily an agent.

## Components

| Component | Responsibility |
|---|---|
| Model | Propose an answer, tool or next step |
| Instructions | Describe the task, limits and output |
| Tools | Query or change external state |
| Retrieval | Provide relevant document evidence if needed |
| Memory | Supply previous conversation or task state if needed |
| Orchestrator | Run the loop, validate, enforce policy and persist state |

![Agent loop](../assets/diagrams/custom-ai-agent-execution-loop.svg)

## Execution dry run

User: "Why is task 42 delayed, and assign it to employee 7 if appropriate."

1. Host authenticates user, creates run ID, deadline and tool budget.
2. Model sees authorized tool descriptions and proposes getTask(42).
3. Host validates ID and tenant; service returns status OPEN, blocked by dependency 19.
4. Model calls getTask(19); it is also OPEN. It retrieves a relevant assignment policy.
5. Model proposes an assignment with precise arguments. Host pauses before write; human sees current/proposed assignee and relevant policy.
6. If approved, host checks current authorization, task version and exact approved arguments; executes idempotently.
7. Model receives result and summarizes confirmed facts. If denied, it reports no change. On budget exhaustion it returns incomplete status instead of inventing success.

This resembles the ReAct idea of choosing an action, observing its result and using that observation to choose another action. The host needs structured decisions and observable tool results, not private model reasoning.

## Workflows vs agents

| Pattern | Use when |
|---|---|
| Prompt chaining | Ordered steps are known |
| Routing | Classify request and choose a predefined handler |
| Parallelization | Independent reads can run concurrently |
| Evaluator-optimizer | A bounded reviewer suggests revisions against criteria |
| Agent loop | Next step depends on uncertain observations |
| Multi-agent | Specialized roles make complex work demonstrably better |

A manager-worker or handoff design can delegate subgoals, but increases cost, communication and permission complexity. Workers get only required context and tools. Do not grant a manager unrestricted ability to expand permissions.

## Memory and state

Short-term context contains recent messages and tool results. Durable state records run ID, actor, status, deadlines, pending approvals and tool receipts. Long-term retrieval can select relevant prior information, with consent and retention controls. A vector index alone is not durable workflow state. Use database transactions/optimistic versioning for state transitions; Redis may cache ephemeral context.

## Termination

Stop on final answer, approval pause, cancellation, deadline, max calls/tokens/cost, repeated unproductive action or nonrecoverable failure. Handle errors explicitly rather than feeding unrestricted exception details to the model.

**Interview answer:** An agent is not simply an LLM. It is a bounded application that lets a model propose next steps, while the application executes authorized tools and maintains state. I prefer a deterministic workflow unless dynamic planning adds measurable value.
