package com.dannymedrano.fraudrisk.application.port.out.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

class RiskEvaluationAuditPortTest {

  @Test
  void shouldSaveAndFindAuditByEvaluationId() {
    InMemoryRiskEvaluationAuditAdapter adapter = new InMemoryRiskEvaluationAuditAdapter();

    RiskEvaluationAudit audit = createAudit();

    adapter.save(audit);

    Optional<RiskEvaluationAudit> result = adapter.findByEvaluationId(audit.evaluationId());

    assertTrue(result.isPresent());
    assertEquals(audit, result.orElseThrow());
  }

  @Test
  void shouldReturnEmptyWhenAuditDoesNotExist() {
    InMemoryRiskEvaluationAuditAdapter adapter = new InMemoryRiskEvaluationAuditAdapter();

    Optional<RiskEvaluationAudit> result = adapter.findByEvaluationId(
        "synthetic-missing-evaluation");

    assertTrue(result.isEmpty());
  }

  private RiskEvaluationAudit createAudit() {
    RuleResult ruleResult = new RuleResult(
        "SYNTHETIC_AUDIT_RULE",
        "Synthetic audit rule",
        true,
        30,
        "A synthetic risk signal was detected",
        "1.0");

    return new RiskEvaluationAudit(
        "synthetic-evaluation-port-001",
        "synthetic-event-port-001",
        RiskEvaluationType.AUTHENTICATION,
        Instant.parse("2026-07-24T05:00:00Z"),
        new RiskScore(30),
        Decision.ALLOW,
        List.of(ruleResult));
  }

  private static final class InMemoryRiskEvaluationAuditAdapter
      implements SaveRiskEvaluationAuditPort,
      FindRiskEvaluationAuditPort {

    private final Map<String, RiskEvaluationAudit> audits = new HashMap<>();

    @Override
    public void save(RiskEvaluationAudit audit) {
      audits.put(audit.evaluationId(), audit);
    }

    @Override
    public Optional<RiskEvaluationAudit> findByEvaluationId(
        String evaluationId) {
      return Optional.ofNullable(
          audits.get(evaluationId));
    }
  }
}
