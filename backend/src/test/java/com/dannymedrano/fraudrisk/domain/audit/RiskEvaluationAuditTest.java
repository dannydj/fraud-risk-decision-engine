package com.dannymedrano.fraudrisk.domain.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

class RiskEvaluationAuditTest {

  private static final Instant EVALUATED_AT = Instant.parse("2026-07-24T04:30:00Z");

  private static final RuleResult RULE_RESULT = new RuleResult(
      "SYNTHETIC_RULE",
      "Synthetic audit rule",
      true,
      25,
      "A synthetic risk signal was detected",
      "1.0");

  @Test
  void shouldCreateValidRiskEvaluationAudit() {
    RiskEvaluationAudit audit = createAudit(List.of(RULE_RESULT));

    assertEquals(
        "synthetic-evaluation-001",
        audit.evaluationId());
    assertEquals(
        "synthetic-event-001",
        audit.eventId());
    assertEquals(
        RiskEvaluationType.TRANSACTION,
        audit.evaluationType());
    assertEquals(EVALUATED_AT, audit.evaluatedAt());
    assertEquals(new RiskScore(25), audit.riskScore());
    assertEquals(Decision.ALLOW, audit.decision());
    assertEquals(List.of(RULE_RESULT), audit.ruleResults());
  }

  @Test
  void shouldRejectBlankEvaluationId() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            " ",
            "synthetic-event-001",
            RiskEvaluationType.TRANSACTION,
            EVALUATED_AT,
            new RiskScore(25),
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Evaluation ID must not be blank",
        exception.getMessage());
  }

  @Test
  void shouldRejectBlankEventId() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            "",
            RiskEvaluationType.TRANSACTION,
            EVALUATED_AT,
            new RiskScore(25),
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Event ID must not be blank",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullEvaluationType() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            "synthetic-event-001",
            null,
            EVALUATED_AT,
            new RiskScore(25),
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Evaluation type must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullEvaluatedAt() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            "synthetic-event-001",
            RiskEvaluationType.AUTHENTICATION,
            null,
            new RiskScore(25),
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Evaluated at must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullRiskScore() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            "synthetic-event-001",
            RiskEvaluationType.AUTHENTICATION,
            EVALUATED_AT,
            null,
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Risk score must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullDecision() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            "synthetic-event-001",
            RiskEvaluationType.AUTHENTICATION,
            EVALUATED_AT,
            new RiskScore(25),
            null,
            List.of(RULE_RESULT)));

    assertEquals(
        "Decision must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullRuleResults() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            "synthetic-event-001",
            RiskEvaluationType.AUTHENTICATION,
            EVALUATED_AT,
            new RiskScore(25),
            Decision.ALLOW,
            null));

    assertEquals(
        "Rule results must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullRuleResultEntry() {
    List<RuleResult> ruleResults = new ArrayList<>();
    ruleResults.add(RULE_RESULT);
    ruleResults.add(null);

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> createAudit(ruleResults));

    assertEquals(
        "Rule results must not contain null entries",
        exception.getMessage());
  }

  @Test
  void shouldMakeDefensiveImmutableCopyOfRuleResults() {
    List<RuleResult> originalRuleResults = new ArrayList<>(List.of(RULE_RESULT));

    RiskEvaluationAudit audit = createAudit(originalRuleResults);

    originalRuleResults.clear();

    assertEquals(1, audit.ruleResults().size());

    assertThrows(
        UnsupportedOperationException.class,
        () -> audit.ruleResults().add(RULE_RESULT));
  }

  private RiskEvaluationAudit createAudit(
      List<RuleResult> ruleResults) {
    return new RiskEvaluationAudit(
        "synthetic-evaluation-001",
        "synthetic-event-001",
        RiskEvaluationType.TRANSACTION,
        EVALUATED_AT,
        new RiskScore(25),
        Decision.ALLOW,
        ruleResults);
  }

  @Test
  void shouldRejectNullEvaluationId() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            null,
            "synthetic-event-001",
            RiskEvaluationType.TRANSACTION,
            EVALUATED_AT,
            new RiskScore(25),
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Evaluation ID must not be blank",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullEventId() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAudit(
            "synthetic-evaluation-001",
            null,
            RiskEvaluationType.TRANSACTION,
            EVALUATED_AT,
            new RiskScore(25),
            Decision.ALLOW,
            List.of(RULE_RESULT)));

    assertEquals(
        "Event ID must not be blank",
        exception.getMessage());
  }
}
