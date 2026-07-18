package dev.ege.agentworkbench.runtime;

import java.util.List;

public record AgentRun(
    String runId,
    RunStatus status,
    String answer,
    List<ToolObservation> observations,
    List<AuditEvent> auditEvents) {

  public AgentRun {
    observations = List.copyOf(observations);
    auditEvents = List.copyOf(auditEvents);
  }
}
