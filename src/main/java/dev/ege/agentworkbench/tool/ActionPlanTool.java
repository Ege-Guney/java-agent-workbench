package dev.ege.agentworkbench.tool;

import dev.ege.agentworkbench.runtime.AgentTool;
import dev.ege.agentworkbench.runtime.ToolDefinition;
import dev.ege.agentworkbench.runtime.ToolResult;
import dev.ege.agentworkbench.runtime.ToolRisk;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ActionPlanTool implements AgentTool {
  private static final ToolDefinition DEFINITION = new ToolDefinition(
      "action-plan.create",
      "Persist a proposed incident action plan",
      ToolRisk.WRITE,
      Set.of("summary"));

  private final List<String> plans = new CopyOnWriteArrayList<>();

  @Override
  public ToolDefinition definition() {
    return DEFINITION;
  }

  @Override
  public ToolResult execute(Map<String, String> arguments) {
    var summary = arguments.get("summary").strip();
    if (summary.isEmpty()) {
      return ToolResult.failure("Action plan summary must not be blank");
    }
    plans.add(summary);
    return ToolResult.success("Created action plan #" + plans.size() + ": " + summary);
  }

  public List<String> plans() {
    return List.copyOf(plans);
  }
}
