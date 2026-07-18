package dev.ege.agentworkbench.runtime;

import java.util.Map;

public interface AgentTool {
  ToolDefinition definition();

  ToolResult execute(Map<String, String> arguments);
}
