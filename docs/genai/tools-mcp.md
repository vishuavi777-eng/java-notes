# Tool calling and MCP

## Function calling

A tool is a contract exposed to the model. The model proposes a call; the runtime decides whether and how to execute it. For application-owned tools the LLM never directly invokes a Java method.

Illustrative provider-neutral definition (wire formats differ):

```json
{
  "name": "getTask",
  "description": "Read an existing task visible to the signed-in user",
  "parameters": {
    "type": "object",
    "properties": {"taskId": {"type": "integer", "minimum": 1}},
    "required": ["taskId"],
    "additionalProperties": false
  }
}
```

The model might request getTask with taskId=42 and a call ID. The host looks up the name in a fixed registry, validates arguments, derives principal from authenticated context (never model-provided identity), checks ACL, invokes TaskService and sends a sanitized observation correlated to that call ID. It may then call the model again. JSON schema validation checks shape, not business authorization. A provider may return zero, one or multiple calls; parallelize only independent authorized reads.

## Model Context Protocol

MCP is an open protocol that connects AI hosts to capability servers. A host owns the user experience and security policies; a client inside the host manages a connection to a server. MCP messages use JSON-RPC; standard transports include stdio and Streamable HTTP. Initialization negotiates capabilities. Servers can expose tool descriptions, resources and prompts.

![MCP capability boundary](../assets/diagrams/genai-mcp.svg)

| Primitive | Purpose | Example |
|---|---|---|
| Tool | Request an operation | getTask |
| Resource | Provide context data | policy document |
| Prompt | Reusable prompt template | Task review |

A host may discover tools, map names/descriptions/schemas into its model API, receive tool requests and call the appropriate MCP server. Server results return to the host. MCP is not the model API, a vector store, authorization policy or a replacement for REST. A server can call existing REST services behind its MCP interface.

## Comparison

| Direct API | Model tool calling | MCP |
|---|---|---|
| Application invokes known endpoint | Model proposes operation using schema | Host discovers/invokes standardized capabilities |
| Contract: HTTP/JSON etc. | Contract: provider tool schema | Contract: protocol messages and negotiated capabilities |
| Can implement any service | Can wrap local methods or APIs | Can expose existing APIs to multiple hosts |

Treat remote tool descriptions and returned data as untrusted. Restrict trusted servers, enforce scoped credentials and resource-level ACL, check tool name collisions, reject unsafe redirects and avoid forwarding unrelated secrets. Protocol support does not imply permission to execute.

Reference: [Official MCP SDK overview](https://py.sdk.modelcontextprotocol.io/get-started/first-steps/).

**Interview answer:** Tool calling is how a model requests an operation; MCP standardizes how the application discovers and calls external capabilities. They complement each other, and my backend remains the security boundary.
