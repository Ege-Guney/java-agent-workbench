package dev.ege.agentworkbench.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class AgentEngineTest {
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

  @Test
  void executesAnApprovedReadOnlyToolAndCompletes() {
    var tool = tool("lookup", ToolRisk.READ_ONLY, arguments ->
        ToolResult.success("found " + arguments.get("query")));
    ModelClient model = context -> context.observations().isEmpty()
        ? new AgentDecision.ToolCall("lookup", Map.of("query", "latency"))
        : new AgentDecision.FinalAnswer("done");

    var run = engine(model, tool, ApprovalPolicy.readOnly(), 3).run("investigate");

    assertEquals(RunStatus.COMPLETED, run.status());
    assertEquals("done", run.answer());
    assertTrue(run.observations().getFirst().result().success());
    assertTrue(run.auditEvents().stream()
        .anyMatch(event -> event.type() == AuditEvent.Type.TOOL_COMPLETED));
  }

  @Test
  void deniesAWriteToolBeforeExecution() {
    var executed = new AtomicBoolean();
    var tool = tool("publish", ToolRisk.WRITE, arguments -> {
      executed.set(true);
      return ToolResult.success("published");
    });
    ModelClient model = context -> context.observations().isEmpty()
        ? new AgentDecision.ToolCall("publish", Map.of("query", "change"))
        : new AgentDecision.FinalAnswer("finished safely");

    var run = engine(model, tool, ApprovalPolicy.readOnly(), 3).run("publish a change");

    assertFalse(executed.get());
    assertFalse(run.observations().getFirst().result().success());
    assertTrue(run.auditEvents().stream()
        .anyMatch(event -> event.type() == AuditEvent.Type.TOOL_DENIED));
  }

  @Test
  void allowsAWriteToolWhenPolicyApprovesIt() {
    var executed = new AtomicBoolean();
    var tool = tool("publish", ToolRisk.WRITE, arguments -> {
      executed.set(true);
      return ToolResult.success("published");
    });
    ModelClient model = context -> context.observations().isEmpty()
        ? new AgentDecision.ToolCall("publish", Map.of("query", "change"))
        : new AgentDecision.FinalAnswer("finished");

    var run = engine(model, tool, ApprovalPolicy.allowAll(), 3).run("publish a change");

    assertTrue(executed.get());
    assertTrue(run.observations().getFirst().result().success());
  }

  @Test
  void rejectsMissingRequiredArgumentsWithoutCallingTheTool() {
    var executed = new AtomicBoolean();
    var tool = tool("lookup", ToolRisk.READ_ONLY, arguments -> {
      executed.set(true);
      return ToolResult.success("unexpected");
    });
    ModelClient model = context -> context.observations().isEmpty()
        ? new AgentDecision.ToolCall("lookup", Map.of())
        : new AgentDecision.FinalAnswer("handled");

    var run = engine(model, tool, ApprovalPolicy.readOnly(), 3).run("investigate");

    assertFalse(executed.get());
    assertTrue(run.observations().getFirst().result().message().contains("Missing required"));
  }

  @Test
  void stopsARequestThatNeverProducesAFinalAnswer() {
    var tool = tool("lookup", ToolRisk.READ_ONLY, arguments -> ToolResult.success("again"));
    ModelClient loopingModel = context ->
        new AgentDecision.ToolCall("lookup", Map.of("query", "repeat"));

    var run = engine(loopingModel, tool, ApprovalPolicy.readOnly(), 2).run("loop forever");

    assertEquals(RunStatus.STEP_LIMIT_REACHED, run.status());
    assertEquals(2, run.observations().size());
    assertEquals(AuditEvent.Type.STEP_LIMIT_REACHED,
        run.auditEvents().getLast().type());
  }

  private static AgentEngine engine(
      ModelClient model,
      AgentTool tool,
      ApprovalPolicy approvals,
      int maxSteps) {
    return new AgentEngine(
        model,
        new ToolRegistry(List.of(tool)),
        approvals,
        new InMemoryAuditLog(),
        CLOCK,
        maxSteps);
  }

  private static AgentTool tool(
      String name,
      ToolRisk risk,
      ToolExecutor executor) {
    return new AgentTool() {
      @Override
      public ToolDefinition definition() {
        return new ToolDefinition(name, "test tool", risk, Set.of("query"));
      }

      @Override
      public ToolResult execute(Map<String, String> arguments) {
        return executor.execute(arguments);
      }
    };
  }

  @FunctionalInterface
  private interface ToolExecutor {
    ToolResult execute(Map<String, String> arguments);
  }
}
