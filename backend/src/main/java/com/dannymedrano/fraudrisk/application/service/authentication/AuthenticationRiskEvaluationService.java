package com.dannymedrano.fraudrisk.application.service.authentication;

import com.dannymedrano.fraudrisk.application.port.in.authentication.EvaluateAuthenticationRiskCommand;
import com.dannymedrano.fraudrisk.application.port.in.authentication.EvaluateAuthenticationRiskUseCase;
import com.dannymedrano.fraudrisk.application.port.out.audit.SaveRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.application.service.audit.RiskEvaluationAuditFactory;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluator;
import com.dannymedrano.fraudrisk.domain.event.authentication.AuthenticationEvent;

public final class AuthenticationRiskEvaluationService
    implements EvaluateAuthenticationRiskUseCase {

  private final AuthenticationRiskEvaluator evaluator;
  private final RiskEvaluationAuditFactory auditFactory;
  private final SaveRiskEvaluationAuditPort saveAuditPort;

  public AuthenticationRiskEvaluationService(
      AuthenticationRiskEvaluator evaluator,
      RiskEvaluationAuditFactory auditFactory,
      SaveRiskEvaluationAuditPort saveAuditPort) {
    if (evaluator == null) {
      throw new IllegalArgumentException(
          "Authentication risk evaluator must not be null");
    }

    if (auditFactory == null) {
      throw new IllegalArgumentException(
          "Risk evaluation audit factory must not be null");
    }

    if (saveAuditPort == null) {
      throw new IllegalArgumentException(
          "Save risk evaluation audit port must not be null");
    }

    this.evaluator = evaluator;
    this.auditFactory = auditFactory;
    this.saveAuditPort = saveAuditPort;
  }

  @Override
  public AuthenticationRiskEvaluation evaluate(
      EvaluateAuthenticationRiskCommand command) {
    if (command == null) {
      throw new IllegalArgumentException(
          "Authentication risk command must not be null");
    }

    AuthenticationEvent event = new AuthenticationEvent(
        command.eventId(),
        command.occurredAt(),
        command.actorReference(),
        command.channel(),
        command.newDevice(),
        command.failedAttempts());

    AuthenticationRiskEvaluation evaluation = evaluator.evaluate(event);

    RiskEvaluationAudit audit = auditFactory.createAuthenticationAudit(
        evaluation);

    saveAuditPort.save(audit);

    return evaluation;
  }
}
