# Java Agent Workbench

A small Java 21 project that explores the part of AI agents I find most interesting: the control system around the model.

The model can suggest a tool call, but it cannot execute one. The runtime validates the request, applies an approval policy, records the outcome, and stops the run if it exceeds a fixed step budget. The included incident-triage demo is deterministic, so the complete project runs without an API key.

## What it demonstrates

- A provider-neutral `ModelClient` boundary
- Typed decisions using sealed interfaces and records
- Read-only and side-effecting tools with explicit risk levels
- Approval gates before tool execution
- Required-argument validation and graceful tool failures
- A per-run audit trail
- A hard limit on agent steps
- Deterministic integration tests for safe and unsafe paths

```text
request
   │
   ▼
ModelClient ──► ToolCall or FinalAnswer
                    │
                    ▼
              validate arguments
                    │
                    ▼
              ApprovalPolicy
                    │
                    ▼
                AgentTool
                    │
                    └──── observation ────► next model step

Every transition is written to the AuditLog.
```

## Try it

Requirements: Java 21. Maven is downloaded by the included wrapper.

```bash
./mvnw test
./mvnw -q exec:java
```

The default run allows read-only tools and denies the tool that would persist an action plan:

```text
Write tools: approval required
Result: The runbook was found, but the write action was not approved. No plan was created.
```

Run it again with write approval:

```bash
./mvnw -q exec:java -Dexec.args="--approve-writes"
```

```text
Write tools: approved
Result: The database-latency runbook was found and an action plan was created.
```

Both runs print their complete audit trail.

## Design notes

The demo uses a deterministic `IncidentTriageModel` rather than hiding an API call behind sample code. A real model provider only needs to implement `ModelClient` and translate its response into either `ToolCall` or `FinalAnswer`; the approval, execution, and audit boundaries stay unchanged.

That separation is deliberate:

- Models decide what they would like to do.
- Application code decides what they are allowed to do.
- Tools own side effects.
- Tests verify the boundary between all three.

See [the agent design notes](docs/agent-design.md) for failure cases and extension points.

## Built for coding-agent workflows

The repository includes a concise [`AGENTS.md`](AGENTS.md) with its architecture, invariants, and verification commands. [`CLAUDE.md`](CLAUDE.md) imports the same instructions and adds only Claude Code-specific guidance, avoiding two copies that can drift.

This follows the documented repository-instruction patterns for [Codex](https://learn.chatgpt.com/docs/agent-configuration/agents-md) and [Claude Code](https://code.claude.com/docs/en/memory#agents-md).

## Project layout

```text
src/main/java/.../runtime   agent loop, policies, tools, and audit types
src/main/java/.../tool      example read and write tools
src/main/java/.../demo      deterministic incident-triage model and CLI
src/test/java               safety and integration tests
docs                        design notes
```

## Possible next steps

- Add an OpenAI or Anthropic adapter without changing the runtime
- Persist audit events to a database or OpenTelemetry collector
- Replace the binary approval policy with user-, tenant-, and tool-scoped rules
- Add parallel, isolated runs using Java virtual threads

## License

[MIT](LICENSE)
