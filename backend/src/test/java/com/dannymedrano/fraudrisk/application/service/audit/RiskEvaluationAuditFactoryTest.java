package com.dannymedrano.fraudrisk.application.service.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.application.port.out.audit.RiskEvaluationIdGenerator;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.evaluation.transaction.TransactionRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

class RiskEvaluationAuditFactoryTest {

  private static final Instant EVALUATED_AT = Instant.parse("2026-07-26T04:00:00Z");

  private static final Clock FIXED_CLOCK = Clock.fixed(EVALUATED_AT, ZoneOffset.UTC);

  @Test
  void shouldCreateAuthenticationAudit() {
    List<RuleResult> ruleResults = createOrderedRuleResults();

    AuthenticationRiskEvaluation evaluation = new AuthenticationRiskEvaluation(
        "synthetic-auth-event-001",
        new RiskScore(60),
        Decision.REVIEW,
        ruleResults);

    RiskEvaluationAuditFactory factory = createFactory(
        "synthetic-auth-evaluation-001");

    RiskEvaluationAudit audit = factory.createAuthenticationAudit(evaluation);

    assertEquals(
        "synthetic-auth-evaluation-001",
        audit.evaluationId());
    assertEquals(evaluation.eventId(), audit.eventId());
    assertEquals(
        RiskEvaluationType.AUTHENTICATION,
        audit.evaluationType());
    assertEquals(EVALUATED_AT, audit.evaluatedAt());
    assertEquals(
        evaluation.riskScore(),
        audit.riskScore());
    assertEquals(
        evaluation.decision(),
        audit.decision());
    assertEquals(
        evaluation.ruleResults(),
        audit.ruleResults());
  }

  @Test
  void shouldCreateTransactionAudit() {
    List<RuleResult> ruleResults = createOrderedRuleResults();

    TransactionRiskEvaluation evaluation = new TransactionRiskEvaluation(
        "synthetic-transaction-event-001",
        new RiskScore(65),
        Decision.REVIEW,
        ruleResults);

    RiskEvaluationAuditFactory factory = createFactory(
        "synthetic-transaction-evaluation-001");

    RiskEvaluationAudit audit = factory.createTransactionAudit(evaluation);

    assertEquals(
        "synthetic-transaction-evaluation-001",
        audit.evaluationId());
    assertEquals(evaluation.eventId(), audit.eventId());
    assertEquals(
        RiskEvaluationType.TRANSACTION,
        audit.evaluationType());
    assertEquals(EVALUATED_AT, audit.evaluatedAt());
    assertEquals(
        evaluation.riskScore(),
        audit.riskScore());
    assertEquals(
        evaluation.decision(),
        audit.decision());
    assertEquals(
        evaluation.ruleResults(),
        audit.ruleResults());
  }

  @Test
  void shouldRejectNullEvaluationIdGenerator() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAuditFactory(
            null,
            FIXED_CLOCK));

    assertEquals(
        "Risk evaluation ID generator must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullClock() {
    RiskEvaluationIdGenerator idGenerator = () -> "synthetic-evaluation-001";

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAuditFactory(
            idGenerator,
            null));

    assertEquals(
        "Clock must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullAuthenticationEvaluation() {
    RiskEvaluationAuditFactory factory = createFactory(
        "synthetic-auth-evaluation-001");

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> factory.createAuthenticationAudit(
            null));

    assertEquals(
        "Authentication risk evaluation must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullTransactionEvaluation() {
    RiskEvaluationAuditFactory factory = createFactory(
        "synthetic-transaction-evaluation-001");

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> factory.createTransactionAudit(
            null));

    assertEquals(
        "Transaction risk evaluation must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectBlankGeneratedEvaluationId() {
    RiskEvaluationAuditFactory factory = createFactory("   ");

    AuthenticationRiskEvaluation evaluation = new AuthenticationRiskEvaluation(
        "synthetic-auth-event-002",
        new RiskScore(0),
        Decision.ALLOW,
        List.of());

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> factory.createAuthenticationAudit(
            evaluation));

    assertEquals(
        "Evaluation ID must not be blank",
        exception.getMessage());
  }

  private RiskEvaluationAuditFactory createFactory(
      String evaluationId) {
    return new RiskEvaluationAuditFactory(
        () -> evaluationId,
        FIXED_CLOCK);
  }

  private List<RuleResult> createOrderedRuleResults() {
    return List.of(
        new RuleResult(
            "SYNTHETIC_RULE_ONE",
            "Synthetic rule one",
            true,
            25,
            "Synthetic first rule result",
            "1.0"),
        new RuleResult(
            "SYNTHETIC_RULE_TWO",
            "Synthetic rule two",
            true,
            35,
            "Synthetic second rule result",
            "1.0"));
  }
}
