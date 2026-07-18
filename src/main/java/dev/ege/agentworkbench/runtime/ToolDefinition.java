package dev.ege.agentworkbench.runtime;

import java.util.Objects;
import java.util.Set;

public record ToolDefinition(
    String name,
    String description,
    ToolRisk risk,
    Set<String> requiredArguments) {

  public ToolDefinition {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    if (description == null || description.isBlank()) {
      throw new IllegalArgumentException("description must not be blank");
    }
    risk = Objects.requireNonNull(risk, "risk");
    requiredArguments = Set.copyOf(requiredArguments);
  }
}
