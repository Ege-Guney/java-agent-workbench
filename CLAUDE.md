@AGENTS.md

# Claude Code notes

- Use plan mode before changing `AgentEngine`, `ApprovalPolicy`, or the tool-risk model.
- Keep changes scoped and run `./mvnw verify` before declaring them complete.
- Do not bypass permission prompts for commands with external side effects.
