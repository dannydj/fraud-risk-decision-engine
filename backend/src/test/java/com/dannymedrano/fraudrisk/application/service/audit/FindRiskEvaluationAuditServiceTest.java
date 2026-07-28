package com.dannymedrano.fraudrisk.application.service.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.application.port.out.audit.FindRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

class FindRiskEvaluationAuditServiceTest {

  private static final String EVALUATION_ID = "synthetic-evaluation-lookup-001";

  private static final RiskEvaluationAudit AUDIT = new RiskEvaluationAudit(
      EVALUATION_ID,
      "synthetic-event-lookup-001",
      RiskEvaluationType.AUTHENTICATION,
      Instant.parse("2026-07-27T03:00:00Z"),
      new RiskScore(60),
      Decision.REVIEW,
      List.of(
          new RuleResult(
              "SYNTHETIC_LOOKUP_RULE",
              "Synthetic lookup rule",
              true,
              60,
              "Synthetic rule result for lookup testing",
              "1.0")));

  @Test
  void shouldReturnAuditWhenItExists() {
    AtomicReference<String> capturedEvaluationId = new AtomicReference<>();

    FindRiskEvaluationAuditPort findAuditPort = evaluationId -> {
      capturedEvaluationId.set(evaluationId);
      return Optional.of(AUDIT);
    };

    FindRiskEvaluationAuditService service = new FindRiskEvaluationAuditService(
        findAuditPort);

    RiskEvaluationAudit result = service.findByEvaluationId(
        EVALUATION_ID);

    assertSame(AUDIT, result);
    assertEquals(
        EVALUATION_ID,
        capturedEvaluationId.get());
  }

  @Test
  void shouldThrowNotFoundWhenAuditDoesNotExist() {
    AtomicInteger queryCount = new AtomicInteger();

    FindRiskEvaluationAuditPort findAuditPort = evaluationId -> {
      queryCount.incrementAndGet();
      return Optional.empty();
    };

    FindRiskEvaluationAuditService service = new FindRiskEvaluationAuditService(
        findAuditPort);

    RiskEvaluationAuditNotFoundException exception = assertThrows(
        RiskEvaluationAuditNotFoundException.class,
        () -> service.findByEvaluationId(
            EVALUATION_ID));

    assertEquals(
        EVALUATION_ID,
        exception.evaluationId());
    assertEquals(
        "Risk evaluation audit not found for evaluation ID: "
            + EVALUATION_ID,
        exception.getMessage());
    assertEquals(1, queryCount.get());
  }

  @Test
  void shouldRejectBlankEvaluationIdWithoutQueryingPort() {
    AtomicInteger queryCount = new AtomicInteger();

    FindRiskEvaluationAuditPort findAuditPort = evaluationId -> {
      queryCount.incrementAndGet();
      return Optional.of(AUDIT);
    };

    FindRiskEvaluationAuditService service = new FindRiskEvaluationAuditService(
        findAuditPort);

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> service.findByEvaluationId(
            "   "));

    assertEquals(
        "Evaluation ID must not be blank",
        exception.getMessage());
    assertEquals(0, queryCount.get());
  }

  @Test
  void shouldRejectNullEvaluationIdWithoutQueryingPort() {
    AtomicInteger queryCount = new AtomicInteger();

    FindRiskEvaluationAuditPort findAuditPort = evaluationId -> {
      queryCount.incrementAndGet();
      return Optional.of(AUDIT);
    };

    FindRiskEvaluationAuditService service = new FindRiskEvaluationAuditService(
        findAuditPort);

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> service.findByEvaluationId(
            null));

    assertEquals(
        "Evaluation ID must not be blank",
        exception.getMessage());
    assertEquals(0, queryCount.get());
  }

  @Test
  void shouldRejectNullFindAuditPort() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new FindRiskEvaluationAuditService(
            null));

    assertEquals(
        "Find risk evaluation audit port must not be null",
        exception.getMessage());
  }
}
