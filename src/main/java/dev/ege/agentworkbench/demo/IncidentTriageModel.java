package dev.ege.agentworkbench.demo;

import dev.ege.agentworkbench.runtime.AgentContext;
import dev.ege.agentworkbench.runtime.AgentDecision;
import dev.ege.agentworkbench.runtime.ModelClient;
import java.util.Map;

/** A deterministic model substitute that makes the demo and tests API-key free. */
public final class IncidentTriageModel implements ModelClient {
  @Override
  public AgentDecision nextDecision(AgentContext context) {
    if (context.observations().isEmpty()) {
      return new AgentDecision.ToolCall(
          "runbook.search",
          Map.of("query", context.request()));
    }

    var last = context.observations().getLast();
    if (last.toolName().equals("runbook.search")) {
      if (!last.result().success()) {
        return new AgentDecision.FinalAnswer(
            "I could not find a matching runbook, so no action was proposed.");
      }
      return new AgentDecision.ToolCall(
          "action-plan.create",
          Map.of("summary", "Inspect pool saturation and p95 latency; shed nonessential traffic if needed."));
    }

    if (last.toolName().equals("action-plan.create") && last.result().success()) {
      return new AgentDecision.FinalAnswer(
          "The database-latency runbook was found and an action plan was created.");
    }

    return new AgentDecision.FinalAnswer(
        "The runbook was found, but the write action was not approved. No plan was created.");
  }
}
