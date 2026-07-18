package dev.ege.agentworkbench.demo;

import dev.ege.agentworkbench.runtime.AgentEngine;
import dev.ege.agentworkbench.runtime.ApprovalPolicy;
import dev.ege.agentworkbench.runtime.InMemoryAuditLog;
import dev.ege.agentworkbench.runtime.ToolRegistry;
import dev.ege.agentworkbench.tool.ActionPlanTool;
import dev.ege.agentworkbench.tool.RunbookSearchTool;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;

public final class App {
  private static final String DEFAULT_REQUEST =
      "Database latency is affecting checkout. Find the runbook and propose an action.";

  private App() {}

  public static void main(String[] args) {
    if (Arrays.asList(args).contains("--help")) {
      printHelp();
      return;
    }

    var approveWrites = Arrays.asList(args).contains("--approve-writes");
    var request = Arrays.stream(args)
        .filter(argument -> !argument.equals("--approve-writes"))
        .reduce((left, right) -> left + " " + right)
        .orElse(DEFAULT_REQUEST);

    var actionPlans = new ActionPlanTool();
    var auditLog = new InMemoryAuditLog();
    var engine = new AgentEngine(
        new IncidentTriageModel(),
        new ToolRegistry(List.of(new RunbookSearchTool(), actionPlans)),
        approveWrites ? ApprovalPolicy.allowAll() : ApprovalPolicy.readOnly(),
        auditLog,
        Clock.systemUTC(),
        5);

    var run = engine.run(request);

    System.out.println("Java Agent Workbench");
    System.out.println("Write tools: " + (approveWrites ? "approved" : "approval required"));
    System.out.println("Request: " + request);
    System.out.println("Result: " + run.answer());
    System.out.println();
    System.out.println("Audit trail:");
    run.auditEvents().forEach(event ->
        System.out.printf("  %-18s %s%n", event.type(), event.detail()));
  }

  private static void printHelp() {
    System.out.println("Usage: ./mvnw -q exec:java [-Dexec.args=\"--approve-writes custom request\"]");
    System.out.println("Without --approve-writes, side-effecting tools are denied by policy.");
  }
}
