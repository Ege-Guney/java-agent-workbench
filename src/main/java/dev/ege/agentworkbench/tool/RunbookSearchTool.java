package dev.ege.agentworkbench.tool;

import dev.ege.agentworkbench.runtime.AgentTool;
import dev.ege.agentworkbench.runtime.ToolDefinition;
import dev.ege.agentworkbench.runtime.ToolResult;
import dev.ege.agentworkbench.runtime.ToolRisk;
import java.util.Map;
import java.util.Set;

public final class RunbookSearchTool implements AgentTool {
  private static final ToolDefinition DEFINITION = new ToolDefinition(
      "runbook.search",
      "Find operational guidance for an incident",
      ToolRisk.READ_ONLY,
      Set.of("query"));

  @Override
  public ToolDefinition definition() {
    return DEFINITION;
  }

  @Override
  public ToolResult execute(Map<String, String> arguments) {
    var query = arguments.get("query").toLowerCase();
    if (query.contains("database") || query.contains("latency")) {
      return ToolResult.success(
          "DB-LATENCY-01: check connection-pool saturation, compare p95 latency, "
              + "then reduce nonessential traffic before scaling.");
    }
    return ToolResult.failure("No matching runbook for: " + arguments.get("query"));
  }
}
