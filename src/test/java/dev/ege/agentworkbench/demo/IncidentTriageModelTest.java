package dev.ege.agentworkbench.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.ege.agentworkbench.runtime.AgentEngine;
import dev.ege.agentworkbench.runtime.ApprovalPolicy;
import dev.ege.agentworkbench.runtime.AuditEvent;
import dev.ege.agentworkbench.runtime.InMemoryAuditLog;
import dev.ege.agentworkbench.runtime.RunStatus;
import dev.ege.agentworkbench.runtime.ToolRegistry;
import dev.ege.agentworkbench.tool.ActionPlanTool;
import dev.ege.agentworkbench.tool.RunbookSearchTool;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.Test;

class IncidentTriageModelTest {
  @Test
  void readOnlyModeProducesAnalysisWithoutPersistingAPlan() {
    var plans = new ActionPlanTool();
    var engine = engine(plans, ApprovalPolicy.readOnly());

    var run = engine.run("Database latency is affecting checkout");

    assertEquals(RunStatus.COMPLETED, run.status());
    assertTrue(plans.plans().isEmpty());
    assertTrue(run.answer().contains("not approved"));
    assertTrue(run.auditEvents().stream()
        .anyMatch(event -> event.type() == AuditEvent.Type.TOOL_DENIED));
  }

  @Test
  void approvedModePersistsOnePlan() {
    var plans = new ActionPlanTool();
    var engine = engine(plans, ApprovalPolicy.allowAll());

    var run = engine.run("Database latency is affecting checkout");

    assertEquals(RunStatus.COMPLETED, run.status());
    assertEquals(1, plans.plans().size());
    assertTrue(run.answer().contains("action plan was created"));
  }

  private static AgentEngine engine(ActionPlanTool plans, ApprovalPolicy approvals) {
    return new AgentEngine(
        new IncidentTriageModel(),
        new ToolRegistry(List.of(new RunbookSearchTool(), plans)),
        approvals,
        new InMemoryAuditLog(),
        Clock.systemUTC(),
        5);
  }
}
