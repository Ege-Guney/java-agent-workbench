package dev.ege.agentworkbench.runtime;

import java.util.Map;

public record ToolObservation(
    String toolName,
    Map<String, String> arguments,
    ToolResult result) {

  public ToolObservation {
    arguments = Map.copyOf(arguments);
  }
}
