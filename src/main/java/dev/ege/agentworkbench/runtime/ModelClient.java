package dev.ege.agentworkbench.runtime;

/** Provider-neutral seam for an LLM, deterministic policy, or test double. */
@FunctionalInterface
public interface ModelClient {
  AgentDecision nextDecision(AgentContext context);
}
