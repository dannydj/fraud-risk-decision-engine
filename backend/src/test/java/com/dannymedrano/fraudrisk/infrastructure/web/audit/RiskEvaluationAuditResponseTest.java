package com.dannymedrano.fraudrisk.infrastructure.web.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

class RiskEvaluationAuditResponseTest {

  @Test
  void shouldMapCompleteAuditAndPreserveRuleOrder() {
    RuleResult firstRule = new RuleResult(
        "SYNTHETIC_AUDIT_RULE_ONE",
        "Synthetic audit rule one",
        true,
        25,
        "Synthetic first audit rule result",
        "1.0");

    RuleResult secondRule = new RuleResult(
        "SYNTHETIC_AUDIT_RULE_TWO",
        "Synthetic audit rule two",
        true,
        35,
        "Synthetic second audit rule result",
        "1.0");

    RiskEvaluationAudit audit = new RiskEvaluationAudit(
        "synthetic-evaluation-response-001",
        "synthetic-event-response-001",
        RiskEvaluationType.TRANSACTION,
        Instant.parse("2026-07-27T04:00:00Z"),
        new RiskScore(60),
        Decision.REVIEW,
        List.of(
            firstRule,
            secondRule));

    RiskEvaluationAuditResponse response = RiskEvaluationAuditResponse.from(
        audit);

    assertEquals(
        audit.evaluationId(),
        response.evaluationId());
    assertEquals(
        audit.eventId(),
        response.eventId());
    assertEquals(
        audit.evaluationType(),
        response.evaluationType());
    assertEquals(
        audit.evaluatedAt(),
        response.evaluatedAt());
    assertEquals(
        audit.riskScore().value(),
        response.riskScore());
    assertEquals(
        audit.decision(),
        response.decision());
    assertEquals(
        2,
        response.ruleResults().size());
    assertEquals(
        firstRule.ruleCode(),
        response.ruleResults()
            .get(0)
            .ruleCode());
    assertEquals(
        secondRule.ruleCode(),
        response.ruleResults()
            .get(1)
            .ruleCode());
  }

  @Test
  void shouldRejectNullAudit() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> RiskEvaluationAuditResponse.from(
            null));

    assertEquals(
        "Risk evaluation audit must not be null",
        exception.getMessage());
  }
}
