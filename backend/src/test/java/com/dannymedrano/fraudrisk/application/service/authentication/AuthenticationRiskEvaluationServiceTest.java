package com.dannymedrano.fraudrisk.application.service.authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dannymedrano.fraudrisk.application.port.in.authentication.EvaluateAuthenticationRiskCommand;
import com.dannymedrano.fraudrisk.application.port.out.audit.SaveRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.application.service.audit.RiskEvaluationAuditFactory;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluator;
import com.dannymedrano.fraudrisk.domain.event.authentication.AuthenticationChannel;
import com.dannymedrano.fraudrisk.domain.rule.authentication.FailedAttemptsAuthenticationRule;
import com.dannymedrano.fraudrisk.domain.rule.authentication.NewDeviceAuthenticationRule;

class AuthenticationRiskEvaluationServiceTest {

  private static final Instant OCCURRED_AT = Instant.parse("2026-07-14T23:00:00Z");

  private static final Instant EVALUATED_AT = Instant.parse("2026-07-26T04:30:00Z");

  private final AuthenticationRiskEvaluator evaluator = new AuthenticationRiskEvaluator(
      List.of(
          new NewDeviceAuthenticationRule(),
          new FailedAttemptsAuthenticationRule()));

  private final RiskEvaluationAuditFactory auditFactory = new RiskEvaluationAuditFactory(
      () -> "synthetic-auth-evaluation-001",
      Clock.fixed(
          EVALUATED_AT,
          ZoneOffset.UTC));

  private final AtomicInteger saveCount = new AtomicInteger();

  private final AtomicReference<RiskEvaluationAudit> savedAudit = new AtomicReference<>();

  private final SaveRiskEvaluationAuditPort saveAuditPort = audit -> {
    saveCount.incrementAndGet();
    savedAudit.set(audit);
  };

  private final AuthenticationRiskEvaluationService service = new AuthenticationRiskEvaluationService(
      evaluator,
      auditFactory,
      saveAuditPort);

  @Test
  void shouldEvaluateAuthenticationRiskCommand() {
    EvaluateAuthenticationRiskCommand command = createValidCommand();

    AuthenticationRiskEvaluation evaluation = service.evaluate(command);

    assertEquals(
        "synthetic-auth-event-005",
        evaluation.eventId());
    assertEquals(
        new RiskScore(60),
        evaluation.riskScore());
    assertEquals(
        Decision.REVIEW,
        evaluation.decision());
    assertEquals(
        2,
        evaluation.ruleResults().size());
    assertEquals(
        "AUTH_NEW_DEVICE",
        evaluation.ruleResults()
            .get(0)
            .ruleCode());
    assertEquals(
        "AUTH_REPEATED_FAILURES",
        evaluation.ruleResults()
            .get(1)
            .ruleCode());
  }

  @Test
  void shouldSaveAuthenticationAuditExactlyOnce() {
    AuthenticationRiskEvaluation evaluation = service.evaluate(
        createValidCommand());

    RiskEvaluationAudit audit = savedAudit.get();

    assertEquals(1, saveCount.get());
    assertEquals(
        "synthetic-auth-evaluation-001",
        audit.evaluationId());
    assertEquals(
        evaluation.eventId(),
        audit.eventId());
    assertEquals(
        RiskEvaluationType.AUTHENTICATION,
        audit.evaluationType());
    assertEquals(
        EVALUATED_AT,
        audit.evaluatedAt());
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
  void shouldRejectNullEvaluator() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new AuthenticationRiskEvaluationService(
            null,
            auditFactory,
            saveAuditPort));

    assertEquals(
        "Authentication risk evaluator must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullAuditFactory() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new AuthenticationRiskEvaluationService(
            evaluator,
            null,
            saveAuditPort));

    assertEquals(
        "Risk evaluation audit factory must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullSaveAuditPort() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> new AuthenticationRiskEvaluationService(
            evaluator,
            auditFactory,
            null));

    assertEquals(
        "Save risk evaluation audit port must not be null",
        exception.getMessage());
  }

  @Test
  void shouldRejectNullCommandWithoutSavingAudit() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> service.evaluate(null));

    assertEquals(
        "Authentication risk command must not be null",
        exception.getMessage());
    assertEquals(0, saveCount.get());
  }

  @Test
  void shouldNotSaveAuditWhenDomainValidationFails() {
    EvaluateAuthenticationRiskCommand command = new EvaluateAuthenticationRiskCommand(
        "   ",
        OCCURRED_AT,
        "synthetic-user-005",
        AuthenticationChannel.WEB,
        false,
        0);

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> service.evaluate(command));

    assertEquals(
        "Event ID must not be blank",
        exception.getMessage());
    assertEquals(0, saveCount.get());
  }

  @Test
  void shouldPropagateDomainValidationForNegativeFailedAttempts() {
    EvaluateAuthenticationRiskCommand command = new EvaluateAuthenticationRiskCommand(
        "synthetic-auth-event-005",
        OCCURRED_AT,
        "synthetic-user-005",
        AuthenticationChannel.WEB,
        false,
        -1);

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> service.evaluate(command));

    assertEquals(
        "Failed attempts must not be negative",
        exception.getMessage());
    assertEquals(0, saveCount.get());
  }

  @Test
  void shouldPropagateAuditPersistenceFailure() {
    SaveRiskEvaluationAuditPort failingPort = audit -> {
      throw new IllegalStateException(
          "Synthetic audit persistence failure");
    };

    AuthenticationRiskEvaluationService failingService = new AuthenticationRiskEvaluationService(
        evaluator,
        auditFactory,
        failingPort);

    IllegalStateException exception = assertThrows(
        IllegalStateException.class,
        () -> failingService.evaluate(
            createValidCommand()));

    assertEquals(
        "Synthetic audit persistence failure",
        exception.getMessage());
  }

  private EvaluateAuthenticationRiskCommand createValidCommand() {
    return new EvaluateAuthenticationRiskCommand(
        "synthetic-auth-event-005",
        OCCURRED_AT,
        "synthetic-user-005",
        AuthenticationChannel.MOBILE,
        true,
        3);
  }
}
