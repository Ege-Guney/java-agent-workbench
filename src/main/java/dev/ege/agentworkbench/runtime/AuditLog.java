package dev.ege.agentworkbench.runtime;

import java.util.List;

public interface AuditLog {
  void append(AuditEvent event);

  List<AuditEvent> eventsFor(String runId);
}
