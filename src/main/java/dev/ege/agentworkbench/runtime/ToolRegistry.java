package dev.ege.agentworkbench.runtime;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ToolRegistry {
  private final Map<String, AgentTool> tools;

  public ToolRegistry(Collection<? extends AgentTool> tools) {
    var byName = new LinkedHashMap<String, AgentTool>();
    for (var tool : tools) {
      var previous = byName.put(tool.definition().name(), tool);
      if (previous != null) {
        throw new IllegalArgumentException("Duplicate tool: " + tool.definition().name());
      }
    }
    this.tools = Map.copyOf(byName);
  }

  public Optional<AgentTool> find(String name) {
    return Optional.ofNullable(tools.get(name));
  }

  public Collection<ToolDefinition> definitions() {
    return tools.values().stream().map(AgentTool::definition).toList();
  }
}
