package dev.ege.agentworkbench.runtime;

import java.util.Map;
import java.util.Objects;

/** A model may either request one tool call or finish the run. */
public sealed interface AgentDecision
    permits AgentDecision.ToolCall, AgentDecision.FinalAnswer {

  record ToolCall(String toolName, Map<String, String> arguments) implements AgentDecision {
    public ToolCall {
      if (toolName == null || toolName.isBlank()) {
        throw new IllegalArgumentException("toolName must not be blank");
      }
      arguments = Map.copyOf(Objects.requireNonNull(arguments, "arguments"));
    }
  }

  record FinalAnswer(String content) implements AgentDecision {
    public FinalAnswer {
      if (content == null || content.isBlank()) {
        throw new IllegalArgumentException("content must not be blank");
      }
    }
  }
}
