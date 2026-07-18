package dev.ege.agentworkbench.runtime;

public record ToolResult(boolean success, String message) {
  public ToolResult {
    if (message == null || message.isBlank()) {
      throw new IllegalArgumentException("message must not be blank");
    }
  }

  public static ToolResult success(String message) {
    return new ToolResult(true, message);
  }

  public static ToolResult failure(String message) {
    return new ToolResult(false, message);
  }
}
