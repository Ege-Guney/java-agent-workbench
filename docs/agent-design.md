# Agent design notes

## The control-plane boundary

`ModelClient` is intentionally limited to producing an `AgentDecision`. It has no reference to the tool registry, approval policy, or audit log. This prevents a provider adapter from bypassing the controls owned by `AgentEngine`.

`AgentEngine` processes each decision in a fixed order:

1. Resolve the named tool.
2. Validate required arguments.
3. Ask the approval policy.
4. Execute the tool.
5. Record the result as an observation.
6. Give that observation to the next model step.

A final answer ends the run. If the model never produces one, the step budget ends it.

## Failure behavior

| Failure | Runtime behavior |
| --- | --- |
| Unknown tool | Returns a failed observation and writes `TOOL_FAILED` |
| Missing argument | Does not call the tool and writes `TOOL_FAILED` |
| Approval denied | Does not call the tool and writes `TOOL_DENIED` |
| Tool exception | Converts the exception into a failed observation |
| No final answer | Stops at `maxSteps` with `STEP_LIMIT_REACHED` |

Failures become observations instead of crashing the loop. This gives a real model a chance to recover, choose another tool, or explain the limitation to the user.

## Why the demo model is deterministic

The repository is about orchestration, not prompting a particular provider. `IncidentTriageModel` follows the same decision contract as an LLM adapter but keeps tests fast, repeatable, and free of credentials or network access.

An adapter for a hosted model should be responsible only for:

- describing the available `ToolDefinition` values to the provider;
- translating conversation context into the provider's request format;
- translating the provider response into `ToolCall` or `FinalAnswer`.

It should not execute tools or make approval decisions.

## Production extensions

The in-memory components make the boundaries easy to read. A production version could replace them independently:

- `AuditLog` with durable events and trace identifiers;
- `ApprovalPolicy` with tenant policy and interactive approvals;
- `AgentTool` implementations with idempotency keys and timeouts;
- `ModelClient` with provider routing, retries, and usage accounting.

The tests around `AgentEngine` should remain provider-independent.
