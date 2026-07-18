package dev.ege.agentworkbench.runtime;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.UUID;

/**
 * Owns the control loop. The model proposes actions; this class validates, authorizes, executes,
 * and records them.
 */
public final class AgentEngine {
  private final ModelClient model;
  private final ToolRegistry tools;
  private final ApprovalPolicy approvals;
  private final AuditLog auditLog;
  private final Clock clock;
  private final int maxSteps;

  public AgentEngine(
      ModelClient model,
      ToolRegistry tools,
      ApprovalPolicy approvals,
      AuditLog auditLog,
      Clock clock,
      int maxSteps) {
    this.model = Objects.requireNonNull(model, "model");
    this.tools = Objects.requireNonNull(tools, "tools");
    this.approvals = Objects.requireNonNull(approvals, "approvals");
    this.auditLog = Objects.requireNonNull(auditLog, "auditLog");
    this.clock = Objects.requireNonNull(clock, "clock");
    if (maxSteps < 1) {
      throw new IllegalArgumentException("maxSteps must be positive");
    }
    this.maxSteps = maxSteps;
  }

  public AgentRun run(String request) {
    if (request == null || request.isBlank()) {
      throw new IllegalArgumentException("request must not be blank");
    }

    var runId = UUID.randomUUID().toString();
    var observations = new ArrayList<ToolObservation>();
    audit(runId, AuditEvent.Type.RUN_STARTED, request);

    for (int step = 1; step <= maxSteps; step++) {
      var context = new AgentContext(runId, request, step, observations);
      var decision = Objects.requireNonNull(model.nextDecision(context), "model decision");
      audit(runId, AuditEvent.Type.MODEL_DECISION, describe(decision));

      if (decision instanceof AgentDecision.FinalAnswer answer) {
        audit(runId, AuditEvent.Type.RUN_COMPLETED, answer.content());
        return result(runId, RunStatus.COMPLETED, answer.content(), observations);
      }

      var call = (AgentDecision.ToolCall) decision;
      observations.add(execute(runId, call));
    }

    var answer = "Stopped after " + maxSteps + " steps without a final answer.";
    audit(runId, AuditEvent.Type.STEP_LIMIT_REACHED, answer);
    return result(runId, RunStatus.STEP_LIMIT_REACHED, answer, observations);
  }

  private ToolObservation execute(String runId, AgentDecision.ToolCall call) {
    var tool = tools.find(call.toolName()).orElse(null);
    if (tool == null) {
      var failure = ToolResult.failure("Unknown tool: " + call.toolName());
      audit(runId, AuditEvent.Type.TOOL_FAILED, failure.message());
      return new ToolObservation(call.toolName(), call.arguments(), failure);
    }

    var missing = new LinkedHashSet<>(tool.definition().requiredArguments());
    missing.removeAll(call.arguments().keySet());
    if (!missing.isEmpty()) {
      var failure = ToolResult.failure("Missing required arguments: " + String.join(", ", missing));
      audit(runId, AuditEvent.Type.TOOL_FAILED, failure.message());
      return new ToolObservation(call.toolName(), call.arguments(), failure);
    }

    if (!approvals.approve(runId, tool.definition(), call.arguments())) {
      var failure = ToolResult.failure(
          "Approval denied for " + tool.definition().risk() + " tool " + call.toolName());
      audit(runId, AuditEvent.Type.TOOL_DENIED, failure.message());
      return new ToolObservation(call.toolName(), call.arguments(), failure);
    }

    audit(runId, AuditEvent.Type.TOOL_APPROVED,
        tool.definition().risk() + " tool " + call.toolName());
    try {
      var result = Objects.requireNonNull(tool.execute(call.arguments()), "tool result");
      audit(runId,
          result.success() ? AuditEvent.Type.TOOL_COMPLETED : AuditEvent.Type.TOOL_FAILED,
          call.toolName() + ": " + result.message());
      return new ToolObservation(call.toolName(), call.arguments(), result);
    } catch (RuntimeException exception) {
      var message = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
      var failure = ToolResult.failure("Tool execution failed: " + message);
      audit(runId, AuditEvent.Type.TOOL_FAILED, call.toolName() + ": " + failure.message());
      return new ToolObservation(call.toolName(), call.arguments(), failure);
    }
  }

  private AgentRun result(
      String runId,
      RunStatus status,
      String answer,
      ArrayList<ToolObservation> observations) {
    return new AgentRun(runId, status, answer, observations, auditLog.eventsFor(runId));
  }

  private void audit(String runId, AuditEvent.Type type, String detail) {
    auditLog.append(new AuditEvent(clock.instant(), runId, type, detail));
  }

  private static String describe(AgentDecision decision) {
    return switch (decision) {
      case AgentDecision.ToolCall call -> "tool=" + call.toolName() + " arguments=" + call.arguments();
      case AgentDecision.FinalAnswer answer -> "final=" + answer.content();
    };
  }
}
