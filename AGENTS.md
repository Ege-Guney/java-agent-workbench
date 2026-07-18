# Repository guide

## Project map

- `src/main/java/dev/ege/agentworkbench/runtime`: provider-neutral agent control plane
- `src/main/java/dev/ege/agentworkbench/tool`: example tool implementations
- `src/main/java/dev/ege/agentworkbench/demo`: deterministic demo and CLI
- `src/test/java`: unit and integration tests
- `docs/agent-design.md`: architecture and failure behavior

## Commands

- Run tests: `./mvnw test`
- Run all verification: `./mvnw verify`
- Run the safe demo: `./mvnw -q exec:java`
- Run with write approval: `./mvnw -q exec:java -Dexec.args="--approve-writes"`

## Architecture invariants

- A `ModelClient` proposes decisions; it never executes tools.
- `AgentEngine` owns argument validation, approval, execution order, and step limits.
- Every side-effecting tool must use `ToolRisk.WRITE`.
- A denied or failed tool call becomes an observation; it must not crash the run.
- Runtime code must stay provider-neutral. Put provider translation behind `ModelClient`.
- Keep the demo deterministic and runnable without credentials.

## Java conventions

- Target Java 21.
- Prefer immutable records for values and sealed types for closed decisions.
- Make defensive copies of caller-owned collections.
- Inject clocks and policies where deterministic testing matters.
- Avoid reflection and framework dependencies in the runtime package.

## Done means

- `./mvnw verify` passes.
- New control-flow paths have tests, including denial and failure behavior.
- README and design notes match the implementation.
- No secrets, credentials, or provider-specific assumptions are committed.
