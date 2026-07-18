package dev.ege.agentworkbench.runtime;

import java.time.Instant;

public record AuditEvent(
    Instant occurredAt,
    String runId,
    Type type,
    String detail) {

  public enum Type {
    RUN_STARTED,
    MODEL_DECISION,
    TOOL_APPROVED,
    TOOL_DENIED,
    TOOL_COMPLETED,
    TOOL_FAILED,
    RUN_COMPLETED,
    STEP_LIMIT_REACHED
  }
}
