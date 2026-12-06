# Custom AI Agent Development

<span id="milestone-6-custom-ai-agent-development"></span>

Start with the [complete GenAI learning path](../genai/index.md). This interview guide retains the original topic anchors while the dedicated lessons contain the authoritative explanations.

## 6.1 What is a Custom AI Agent?

A custom agent combines a model and a bounded runtime to pursue a business objective.

[Detailed lesson](../genai/agents-orchestration.md)

## 6.2 Internal architecture of a custom AI agent

Model, instructions, tools, optional RAG and memory, orchestration and guardrails each have distinct responsibilities.

[Detailed lesson](../genai/agents-orchestration.md)

## 6.3 Practical example — Custom Diet AI Agent

Expose existing deterministic business services as typed tools rather than asking a model to invent business rules. The Employee/Task example replaces the earlier domain-specific illustration.

[Detailed lesson](../genai/employee-task-ai-lab.md)

## 6.4 Steps to develop a custom AI agent

Define objective and limits; select model; write instructions; register tools; implement calling, retrieval and state as needed; enforce policies; test and monitor.

[Detailed lesson](../genai/production-architecture.md)

## 6.5 Internal agent execution — Dry run

The runtime reads tool requests, checks them, executes allowed operations, returns observations and pauses or terminates when required.

[Detailed lesson](../genai/agents-orchestration.md)

## 6.6 Developing a custom agent using Java and Spring Boot

Use a compatible Spring AI release and keep authorization in the Java services. The model does not execute Java methods directly.

[Detailed lesson](../genai/spring-ai.md)

## 6.7 How does the agent execution loop work internally?

A bounded loop continues only until final answer, approval, cancellation, error or budget exhaustion.

[Detailed lesson](../genai/agents-orchestration.md)

## 6.8 How RAG, tools and memory work together

RAG supplies evidence; tools supply operations; memory supplies context; orchestration controls execution.

[Detailed lesson](../genai/rag-pipeline.md)

## 6.9 Custom AI agent development frameworks

Spring AI and LangChain4j serve Java applications; LangChain, LangGraph, CrewAI, AutoGen and Agents SDKs provide other orchestration approaches. Choose by requirements and evaluated reliability.

[Detailed lesson](../genai/spring-ai.md)

## 6.10 What is MCP?

MCP standardizes connection to external capabilities; function calling defines model-requested operations.

[Detailed lesson](../genai/tools-mcp.md)

## 6.11 Traditional automation vs custom AI agent

Use deterministic workflows for known sequences, agents for dynamic decisions and a hybrid for critical business operations.

[Detailed lesson](../genai/agents-orchestration.md)

## 6.12 Production-level challenges

Ground answers, validate tool arguments, restrict privileges, enforce limits, protect secrets and require human approval for consequential writes.

[Detailed lesson](../genai/security-guardrails.md)

# 6.13 EPAM managerial interview questions

Practice the interview questions and explain tool calling and evaluation in your own words.

[Detailed lesson](../quick-revision/genai.md)

## 6.14 Have you developed any custom AI agent?

Describe real algorithm-based experience honestly. Distinguish rule-based automation from LLM-based orchestration and explain how existing services could be exposed as tools.

[Detailed lesson](../quick-revision/genai.md)

## 6.15 Quick revision

Remember model, context, retrieval, tools, memory, policy and orchestration as separate responsibilities.

[Detailed lesson](../quick-revision/genai.md)

## Original question and implementation anchors

### Step 1 — Define agent objective

Specify the supported read/write operations, authorization boundaries and measurable success criteria.

### Step 2 — Select an LLM

Compare quality, tool calling, context, latency, privacy and price on a representative evaluation set.

### Step 3 — Create system instructions

State the task and how to handle missing evidence; enforce mandatory rules in backend code.

### Step 4 — Develop tools

Expose typed service operations with descriptive schemas and resource-level authorization.

### Step 5 — Implement tool calling

Register tools, validate requested parameters, execute authorized operations and correlate results to call IDs.

### Technology stack

Java and Spring Boot for business services; Spring AI for model integration; MySQL for transactional truth; an optional vector store for retrieval; Redis for ephemeral state. See [Spring AI](../genai/spring-ai.md).

### Project structure

Separate controllers, orchestration, model adapters, tools, policies and repositories. See [production architecture](../genai/production-architecture.md) and [Java lab](../genai/employee-task-ai-lab.md).

### 1\. Configure the LLM

Use the compatible BOM, provider starter, model configuration and secret management.

### 2\. Create custom tools

Wrap existing Java services in authenticated per-request tools.

### 3\. Create the Agent Service

Use ChatClient for read-only tool calls or explicit orchestration for durable approvals.

### 4\. Create REST Controller

Authenticate requests, derive the actor server-side and return a run ID for pending approvals.

### Tool calling vs MCP

A model tool request describes an intended operation; MCP is a protocol to discover and invoke capabilities from external servers. See [tool calling and MCP](../genai/tools-mcp.md).

### Human-in-the-loop (HITL)

Pause before consequential writes; approve the exact operation, then recheck permissions and resource version.

### Q1. How do you develop a custom AI agent?

Define scope, select the model, expose tools, implement a bounded loop, add retrieval and memory if needed, then evaluate security and quality.

### Q2. Does the LLM directly execute Java methods?

No. It proposes a call; Java validates and executes it.

### Q3. How does an agent decide which tool to use?

The model receives tool descriptions and schemas and selects a call based on context and observations.

### Q4. Can we develop an agent without LangChain?

Yes. An application can implement the loop using the provider API directly.

### Q5. Is RAG mandatory for an AI agent?

No. Use it when document knowledge is needed.

### Q6. How do you prevent an agent from running indefinitely?

Bound iterations, wall-clock time, tokens and cost; stop on repeated unproductive calls.

### Q7. How do you evaluate an AI agent?

Measure completion, tool and argument correctness, groundedness, policy compliance, latency and cost.

### Q8. What is the difference between a custom agent and a fine-tuned LLM?

An agent is an application with orchestration and tools; fine-tuning changes learned weights or adapters.

