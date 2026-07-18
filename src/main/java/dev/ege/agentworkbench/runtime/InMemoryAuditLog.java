package dev.ege.agentworkbench.runtime;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryAuditLog implements AuditLog {
  private final List<AuditEvent> events = new CopyOnWriteArrayList<>();

  @Override
  public void append(AuditEvent event) {
    events.add(event);
  }

  @Override
  public List<AuditEvent> eventsFor(String runId) {
    return events.stream().filter(event -> event.runId().equals(runId)).toList();
  }
}
