package com.dannymedrano.fraudrisk.infrastructure.web.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.application.port.in.audit.FindRiskEvaluationAuditUseCase;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;

class RiskEvaluationAuditControllerTest {

  @Test
  void shouldRejectNullUseCase() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new RiskEvaluationAuditController(
            null));

    assertEquals(
        "Find risk evaluation audit use case must not be null",
        exception.getMessage());
  }

  @Test
  void shouldPassEvaluationIdAndReturnAuditResponse() {
    String evaluationId = "synthetic-evaluation-controller-001";

    AtomicReference<String> capturedEvaluationId = new AtomicReference<>();

    RiskEvaluationAudit audit = new RiskEvaluationAudit(
        evaluationId,
        "synthetic-event-controller-001",
        RiskEvaluationType.AUTHENTICATION,
        Instant.parse("2026-07-27T04:30:00Z"),
        new RiskScore(0),
        Decision.ALLOW,
        List.of());

    FindRiskEvaluationAuditUseCase useCase = requestedEvaluationId -> {
      capturedEvaluationId.set(
          requestedEvaluationId);

      return audit;
    };

    RiskEvaluationAuditController controller = new RiskEvaluationAuditController(
        useCase);

    RiskEvaluationAuditResponse response = controller.findByEvaluationId(
        evaluationId);

    assertEquals(
        evaluationId,
        capturedEvaluationId.get());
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
        0,
        response.ruleResults().size());
  }
}
