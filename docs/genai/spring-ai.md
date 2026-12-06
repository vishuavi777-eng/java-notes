# Spring AI integration for Java developers

Spring AI provides Java abstractions for chat, embeddings, vector stores, tools and advisors. LangChain4j is another Java option; LangChain and LangGraph are popular application/orchestration libraries in Python and JavaScript ecosystems. Frameworks do not replace backend policies.

## Version boundary

The existing Employee examples target Spring Boot 4.1.0 and Java 17. Spring AI's [2.0 getting-started reference](https://docs.spring.io/spring-ai/reference/2.0/getting-started.html) states compatibility with Boot 4.0.x and 4.1.x. Use a released 2.0.x BOM verified against your selected Boot patch and provider. Do not paste 1.x examples into 2.x blindly: [2.0 upgrade notes](https://docs.spring.io/spring-ai/reference/2.0/upgrade-notes.html) explain the tool-loop change. Boot 4.1.0 compatibility is documented, not locally integration-tested here.

## Read-only example (illustrative Spring AI 2.0 API)

Add an appropriate Spring AI BOM, provider starter (for example spring-ai-starter-model-openai), and configure the key through an environment variable or secrets manager, never a repository credential.

```properties
spring.ai.openai.api-key=${OPENAI_API_KEY}
```

```java
import org.springframework.ai.tool.annotation.Tool;

final class TaskTools {
    private final TaskQueryService tasks;
    private final Actor actor;

    TaskTools(TaskQueryService tasks, Actor actor) {
        this.tasks = tasks;
        this.actor = actor;
    }

    @Tool(description = "Read a task visible to the authenticated actor")
    TaskView getTask(long taskId) {
        return tasks.readAuthorized(actor, taskId);
    }
}
```

Create a per-request tool using the authenticated actor from server context. TaskQueryService, Actor and TaskView are application types; the service enforces resource authorization.

```java
String answer = chatClient.prompt()
    .system("Answer from authorized tool results; say unknown if unavailable.")
    .user(question)
    .tools(new TaskTools(taskQueryService, actor))
    .call()
    .content();
```

In 2.0 ChatClient manages the normal loop using a ToolCallingAdvisor. Low-level ChatModel returns tool requests without invoking them; build a manual bounded loop for workflows that need persisted approvals. Avoid risky write tools in shared defaults. For RAG, use a VectorStore and an advisor (such as QuestionAnswerAdvisor) with server-derived access filters and a final evidence check, or custom retrieval before calling the model. Validate outputs separately.

See [Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html), [ChatModel Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools/chatmodel-tool-calling.html), [RAG](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html) and [ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html).

## Production integration

Configure provider timeouts, credentials, model ID and quota per environment. Test client with stubs, then integration-test actual provider, vector store, filters and tool calls in a non-production environment. Use model gateways and eval fixtures rather than asserting exact nondeterministic natural-language output. Keep the mutation/approval flow outside automatic tool execution unless the tool itself enforces all gates.

The [offline Java lab](employee-task-ai-lab.md) demonstrates control flow and invariants without Spring, API keys or a live model. The framework snippets above are illustrative, not claimed compiled or executed.
