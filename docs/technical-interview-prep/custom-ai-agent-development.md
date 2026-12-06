# Custom AI Agent Development

Source: https://chatgpt.com/share/6b125677-dea4-83e8-adad-c63cf561b7fa

Messages: 2

---

## Message 1 — User

**Milestone 6 — Custom AI Agent Development**

---

## Message 2 — Assistant

# Milestone 6 — Custom AI Agent Development

⭐⭐⭐⭐⭐ **Very important for the EPAM managerial interview**

In previous milestones, we studied Generative AI, LLMs, LLM application development, RAG, AI Agents and Agentic AI.

Now we will connect all these concepts and understand how to develop our own custom AI agent.

Our objective is to understand the internal architecture, implementation and execution flow so that you can confidently explain how you would develop an AI agent in a real project.

## 6.1 What is a Custom AI Agent?

A custom AI agent is an AI-powered application designed to achieve a specific business objective using an LLM, custom instructions, tools, memory and decision-making capabilities.

For example\:

| Custom agent | Responsibility |
|--------|--------|
| Customer Support Agent | Resolve customer queries and create tickets |
| Diet Planning Agent | Generate personalized meal plans |
| Coding Agent | Analyze, generate and modify code |
| HR Agent | Answer employee queries and process requests |
| Database Agent | Retrieve and analyze database information |
| Monitoring Agent | Analyze application logs and investigate errors |

The underlying LLM can be the same for all these agents. What makes each agent different is its **instructions, available tools, knowledge, permissions and execution logic.**

## 6.2 Internal architecture of a custom AI agent

| Component | Responsibility |
|--------|--------|
| LLM | Understands requests and selects appropriate actions |
| System Prompt | Defines role, responsibilities and restrictions |
| Tools | Perform actual operations |
| Memory | Maintains conversation context and execution state |
| RAG | Provides relevant external knowledge |
| Orchestrator | Manages the agent execution lifecycle |
| Guardrails | Enforce security, permissions and safety |

**Important\:** An LLM is not the entire agent. It is the intelligence component of the agent.

## 6.3 Practical example — Custom Diet AI Agent

We will use your Nourish application and personalized diet planning module as our example because you already understand its business logic and backend architecture.

Suppose we want to develop an AI agent that can\:

- Retrieve customer profiles.
- Understand dietary preferences.
- Check weight history.
- Generate personalized diet plans.
- Retrieve recipes and nutritional information.
- Save approved diet plans.
- Answer customer queries.

Instead of creating another application from scratch, we can expose existing backend functionality as **tools for the AI agent**\.

Your existing algorithms can continue handling deterministic business logic. The LLM decides **which functionality to use, when to use it and how to communicate the result.**

## 6.4 Steps to develop a custom AI agent

| Step | Implementation |
|--------|--------|
| 1 | Define agent objective |
| 2 | Select an LLM |
| 3 | Create system instructions |
| 4 | Develop and register tools |
| 5 | Implement tool calling |
| 6 | Integrate RAG if required |
| 7 | Implement memory |
| 8 | Implement agent orchestration |
| 9 | Add guardrails and validation |
| 10 | Test, monitor and deploy |

### Step 1 — Define agent objective

Before writing code, define what the agent can and cannot do.

For our Diet AI Agent\:

- Can retrieve customer information.
- Can generate personalized diet plans using approved business rules.
- Can recommend available recipes.
- Cannot diagnose medical conditions.
- Cannot modify customer information without authorization.

### Step 2 — Select an LLM

We can use different LLM providers.

| Provider | Model family |
|--------|--------|
| OpenAI | GPT |
| Google | Gemini |
| Anthropic | Claude |
| Meta | Llama |
| Mistral AI | Mistral |

For agent development, we should consider tool-calling support, reasoning capability, context window, accuracy, latency, cost and data privacy.

### Step 3 — Create system instructions

A system prompt defines the behaviour of the agent.



```text
You are a personalized diet planning assistant.

Your responsibilities:
1. Understand customer requirements.
2. Retrieve the customer profile.
3. Check dietary preferences and restrictions.
4. Use the diet planning tool to generate plans.
5. Recommend suitable recipes.

Rules:
- Never invent customer information.
- Use available tools whenever required.
- Do not provide medical diagnoses.
- Obtain approval before saving a diet plan.
```



The LLM receives these instructions along with the user request and available tool definitions.

However, system instructions alone are not sufficient for enforcing security. Critical restrictions must also be implemented in backend code.

### Step 4 — Develop tools

A tool is a function that the LLM can request the application to execute.

For example\:



```java
getCustomerProfile(customerId);

getWeightHistory(customerId);

generateDietPlan(customerId, goal);

getRecipes(mealType);

saveDietPlan(customerId, planId);
```



These are normal Java methods connected to existing services, APIs or databases.

**There is nothing inherently AI-related inside these methods.** They become AI tools when we expose their descriptions and input schemas to the LLM.

### Step 5 — Implement tool calling

This is the most important part of custom agent development.

Suppose the user asks\:

> Generate a weight-loss diet plan for customer 101.

The application sends the request and available tool definitions to the LLM.

The LLM may return a structured tool call instead of a natural-language response.



```json
{
  "name": "getCustomerProfile",
  "arguments": {
    "customerId": 101
  }
}
```



The application executes the Java method and returns its result to the LLM.



```json
{
  "customerId": 101,
  "weight": 80,
  "foodPreference": "Vegetarian",
  "goal": "Weight Loss"
}
```



The LLM can then request another tool based on this information.



```json
{
  "name": "generateDietPlan",
  "arguments": {
    "customerId": 101,
    "goal": "WEIGHT_LOSS"
  }
}
```



The process continues until the LLM has sufficient information to provide a final response or the execution limit is reached.

## 6.5 Internal agent execution — Dry run

Use the Next button to understand how the agent executes each operation.

Execution step  of

[Previous]  [Reset] [Next]

Notice that we did not explicitly hardcode the complete sequence of tool calls.

The LLM dynamically selects the next tool based on the user objective and previous tool results. The orchestrator controls and validates its execution.

This is the fundamental difference between traditional automation and an LLM-based agent.

---

## 6.6 Developing a custom agent using Java and Spring Boot

For a Java backend developer, **Spring AI** is a suitable framework to understand for the interview.

### Technology stack

| Technology | Purpose |
|--------|--------|
| Java | Business logic |
| Spring Boot | Backend application |
| Spring AI | LLM integration and tool calling |
| OpenAI API | LLM inference |
| MySQL | Structured business data |
| PGVector / Pinecone | Vector storage, if RAG is required |
| Redis | Optional session and conversation state |

### Project structure



```text
diet-ai-agent/
├── controller/
│   └── AgentController.java
├── service/
│   ├── AgentService.java
│   ├── CustomerService.java
│   └── DietService.java
├── tools/
│   └── DietTools.java
├── config/
│   └── AIConfig.java
└── application.properties
```



### 1\. Configure the LLM

Add the Spring AI OpenAI starter dependency, using a compatible Spring AI BOM.



```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>
        spring-ai-starter-model-openai
    </artifactId>
</dependency>
```



`application.properties`



```properties
spring.ai.openai.api-key=${OPENAI_API_KEY}
```



### 2\. Create custom tools



```java
@Component
public class DietTools {

    private final CustomerService customerService;
    private final DietService dietService;

    public DietTools(CustomerService customerService,
                     DietService dietService) {
        this.customerService = customerService;
        this.dietService = dietService;
    }

    @Tool(description = "Retrieve customer profile")
    public Customer getCustomerProfile(
            @ToolParam(description = "Customer ID")
            Long customerId) {

        return customerService.getCustomer(customerId);
    }

    @Tool(description = "Generate personalized diet plan")
    public DietPlan generateDietPlan(
            @ToolParam(description = "Customer ID")
            Long customerId,

            @ToolParam(description = "Diet goal")
            String goal) {

        return dietService.generatePlan(customerId, goal);
    }
}
```



**What does `@Tool` do internally?**

Spring AI uses method metadata and annotations to construct tool definitions, including the function name, description and input schema.

These definitions are sent to the LLM so that it can determine which tool to request.

### 3\. Create the Agent Service



```java
@Service
public class AgentService {

    private final ChatClient chatClient;
    private final DietTools dietTools;

    public AgentService(ChatClient.Builder builder,
                        DietTools dietTools) {

        this.chatClient = builder
                .defaultSystem("""
                    You are a diet planning assistant.
                    Use available tools to retrieve data.
                    Never invent customer information.
                    Follow approved dietary restrictions.
                    """)
                .build();

        this.dietTools = dietTools;
    }

    public String execute(String message) {

        return chatClient.prompt()
                .user(message)
                .tools(dietTools)
                .call()
                .content();
    }
}
```



Spring AI can manage the standard tool-calling execution loop internally.

### 4\. Create REST Controller



```java
@RestController
@RequestMapping("/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody String message) {

        return agentService.execute(message);
    }
}
```



Now the application can receive a natural-language request through the REST API and use registered backend tools to answer it.

*This is an illustrative implementation, not a tested production application. Existing business services, DTOs, imports, authentication, dependency versions and execution limits still need to be configured.*

## 6.7 How does the agent execution loop work internally?

Even though frameworks handle much of the execution, you should understand the underlying logic.



```java
while (iterations < maxIterations) {

    response = callLLM(messages, tools);

    if (response.hasToolCalls()) {

        for (ToolCall toolCall : response.getToolCalls()) {

            validateToolCall(toolCall);

            result = executeTool(toolCall);

            addToolResultToMessages(toolCall, result);
        }

    } else {

        return response.getContent();
    }

    iterations++;
}
```



This is conceptual pseudocode representing the agent loop.

![Agent execution loop](../assets/diagrams/custom-ai-agent-execution-loop.svg)

This resembles the **ReAct (Reasoning and Acting)** pattern.

The agent repeatedly determines an action, executes it, observes the result and determines the next action.

## 6.8 How RAG, tools and memory work together

This connects our previous milestones.

| Component | Example in Diet AI Agent |
|--------|--------|
| LLM | Understand the customer request |
| RAG | Retrieve nutrition guidelines and company policies |
| Tools | Retrieve live customer data and generate diet plans |
| Memory | Remember previous conversation and preferences |
| Agent | Decide which capability to use |
| Orchestrator | Execute and control the entire process |

**RAG provides knowledge. Tools provide capabilities. Memory provides context. The LLM provides intelligence. The orchestrator provides execution control.**

Not every agent requires RAG, a vector database or persistent memory. These components are selected according to business requirements.

## 6.9 Custom AI agent development frameworks

| Framework | Language | Purpose |
|--------|--------|--------|
| Spring AI | Java | LLM integration, RAG and tools |
| LangChain4j | Java | LLM applications and agents |
| LangChain | Python / JavaScript | LLM application development |
| LangGraph | Python / JavaScript | Stateful agent orchestration |
| CrewAI | Python | Multi-agent collaboration |
| AutoGen | Python | Multi-agent systems |
| OpenAI Agents SDK | Python / TypeScript | Agent development and orchestration |

You can also develop a custom agent without using any agent framework by directly integrating an LLM API and implementing the execution loop yourself.

For your interview, focus on **Spring AI and the internal execution mechanism** rather than memorizing every framework.

## 6.10 What is MCP?

**MCP — Model Context Protocol**

MCP is a standardized protocol that allows AI applications to connect to external tools, resources and services.

### Tool calling vs MCP

| Tool calling | MCP |
|--------|--------|
| Mechanism for requesting function execution | Standard protocol for connecting external capabilities |
| Tools are provided to the LLM | Tools can be discovered from MCP servers |
| Can use local Java methods | Can integrate remote or local services |
| Does not require MCP | Can work together with tool calling |

Think of MCP as a standardized integration layer between AI applications and external systems.

## 6.11 Traditional automation vs custom AI agent

| Traditional automation | Custom AI agent |
|--------|--------|
| Predefined execution flow | Can dynamically select execution flow |
| Rule-based decisions | LLM-based decisions |
| Developer defines the sequence | Agent selects the next action |
| Predictable execution | Execution can vary |
| Easier to test | Requires additional evaluation |
| Usually lower execution cost | Additional LLM cost |
| Suitable for fixed processes | Suitable for flexible objectives |

For enterprise applications, a **hybrid approach** is often preferable: use AI for understanding and decision-making, and deterministic backend services for critical business operations.

## 6.12 Production-level challenges

This section is particularly important for a managerial interview.

| Challenge | Solution |
|--------|--------|
| Hallucination | RAG, tool-based data retrieval and validation |
| Infinite execution loop | Maximum iterations and timeout |
| Unauthorized tool execution | Authentication, RBAC and tool-level authorization |
| Incorrect tool parameters | Schema and business validation |
| Prompt injection | Treat external content as untrusted and enforce backend policies |
| High token cost | Context optimization and execution budgets |
| Slow response | Caching and parallel independent tool calls |
| Duplicate operations | Idempotency |
| Sensitive data exposure | Data masking and least-privilege access |
| Incorrect critical decisions | Human-in-the-loop approval |
| Debugging difficulties | Logging, tracing and observability |

### Human-in-the-loop (HITL)

For critical operations, the agent must obtain human approval before executing an action.



![Human approval flow](../assets/diagrams/custom-ai-agent-human-approval.svg)



Examples include financial transactions, deleting records, sending important emails and modifying production systems.

---

# 6.13 EPAM managerial interview questions

### Q1. How do you develop a custom AI agent?

First, I define the business objective and agent responsibilities. Then I select an LLM, create system instructions and expose existing business services as tools. I implement tool calling, memory and RAG if required. Finally, I add orchestration, security, validation, monitoring and human approval for critical operations.

### Q2. Does the LLM directly execute Java methods?

No. The LLM generates a structured tool-call request containing the function name and arguments. The application validates and executes the actual Java method and returns the result to the LLM.

### Q3. How does an agent decide which tool to use?

The LLM receives tool names, descriptions and parameter schemas along with the user request. Based on the objective and available context, it selects the appropriate tool.

### Q4. Can we develop an agent without LangChain?

Yes. We can directly integrate an LLM API, register tool definitions and implement our own execution loop, memory management and orchestration.

### Q5. Is RAG mandatory for an AI agent?

No. RAG is required when the agent needs to retrieve relevant external knowledge. An agent can work using tools and LLM capabilities without RAG.

### Q6. How do you prevent an agent from running indefinitely?

I implement maximum iterations, execution timeouts, token budgets, repeated-action detection and explicit termination conditions.

### Q7. How do you evaluate an AI agent?

I evaluate task completion rate, tool selection accuracy, parameter accuracy, response correctness, latency, token cost and compliance with security restrictions.

### Q8. What is the difference between a custom agent and a fine-tuned LLM?

A custom agent is an application built around an LLM using instructions, tools, memory and orchestration.

Fine-tuning modifies the model's parameters through additional training.

Developing a custom agent does not necessarily require model training or fine-tuning.

## 6.14 Have you developed any custom AI agent?

⭐⭐⭐⭐⭐ **Most important question for your interview.**

You already have relevant experience developing a personalized Diet AI module, including personalized meal planning, recipe recommendations, carb cycling and dynamic meal planning based on eating history.

However, we should distinguish your existing algorithm-based AI module from an LLM-based agent. Do not claim that you have implemented LLM-based agent orchestration unless you have actually done so.

You can explain your experience like this\:

> I have developed a personalized diet planning AI module for a nutrition application. It generates personalized meal plans, recommends recipes, manages food quantity quotas and dynamically adjusts meal plans based on customer preferences and eating history.
>
> The existing implementation primarily uses custom algorithms and business rules.
>
> I understand how to extend this module into an LLM-based custom AI agent by exposing existing backend services as tools. The LLM can understand natural-language requests, retrieve customer information, select appropriate tools and generate personalized responses.
>
> I would use Spring Boot and Spring AI for implementation, RAG for retrieving nutritional knowledge, and guardrails for validating agent actions.

This answer connects your actual development experience with your understanding of modern agentic AI without overstating your experience.

---

## 6.15 Quick revision

Conceptual learning progression — not a strict technical dependency hierarchy.

| Concept | Remember |
|--------|--------|
| LLM | Intelligence |
| System Prompt | Instructions |
| RAG | External knowledge |
| Tools | Actual operations |
| Memory | Context and state |
| Orchestration | Execution control |
| Guardrails | Security and restrictions |
| MCP | Standardized integration |
| ReAct | Reason, act and observe |
| HITL | Human approval |
| Custom Agent | Business-specific intelligent application |

**Milestone 6 completed — Custom AI Agent Development (conceptual and interview preparation).**

For now, understanding the agent execution loop, tool calling, Spring AI integration and explaining your existing diet AI project should be your highest priorities. We do not need to spend time implementing an entire production agent before the managerial interview.
