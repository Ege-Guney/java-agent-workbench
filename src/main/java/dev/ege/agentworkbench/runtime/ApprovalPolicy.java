package dev.ege.agentworkbench.runtime;

import java.util.Map;

@FunctionalInterface
public interface ApprovalPolicy {
  boolean approve(String runId, ToolDefinition tool, Map<String, String> arguments);

  static ApprovalPolicy readOnly() {
    return (runId, tool, arguments) -> tool.risk() == ToolRisk.READ_ONLY;
  }

  static ApprovalPolicy allowAll() {
    return (runId, tool, arguments) -> true;
  }
}
