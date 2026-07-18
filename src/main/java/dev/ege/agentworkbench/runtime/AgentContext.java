package dev.ege.agentworkbench.runtime;

import java.util.List;

/** The bounded context supplied to a model for its next decision. */
public record AgentContext(
    String runId,
    String request,
    int step,
    List<ToolObservation> observations) {

  public AgentContext {
    observations = List.copyOf(observations);
  }
}
