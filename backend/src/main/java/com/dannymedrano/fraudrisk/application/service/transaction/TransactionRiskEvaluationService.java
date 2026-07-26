package com.dannymedrano.fraudrisk.application.service.transaction;

import com.dannymedrano.fraudrisk.application.port.in.transaction.EvaluateTransactionRiskCommand;
import com.dannymedrano.fraudrisk.application.port.in.transaction.EvaluateTransactionRiskUseCase;
import com.dannymedrano.fraudrisk.application.port.out.audit.SaveRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.application.service.audit.RiskEvaluationAuditFactory;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.evaluation.transaction.TransactionRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.evaluation.transaction.TransactionRiskEvaluator;
import com.dannymedrano.fraudrisk.domain.event.transaction.TransactionEvent;

public final class TransactionRiskEvaluationService
    implements EvaluateTransactionRiskUseCase {

  private final TransactionRiskEvaluator evaluator;
  private final RiskEvaluationAuditFactory auditFactory;
  private final SaveRiskEvaluationAuditPort saveAuditPort;

  public TransactionRiskEvaluationService(
      TransactionRiskEvaluator evaluator,
      RiskEvaluationAuditFactory auditFactory,
      SaveRiskEvaluationAuditPort saveAuditPort) {
    if (evaluator == null) {
      throw new IllegalArgumentException(
          "Transaction risk evaluator must not be null");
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
  public TransactionRiskEvaluation evaluate(
      EvaluateTransactionRiskCommand command) {
    if (command == null) {
      throw new IllegalArgumentException(
          "Transaction risk command must not be null");
    }

    TransactionEvent event = new TransactionEvent(
        command.eventId(),
        command.occurredAt(),
        command.actorReference(),
        command.transactionType(),
        command.amount(),
        command.currency(),
        command.destinationReference(),
        command.newBeneficiary(),
        command.recentTransactionCount());

    TransactionRiskEvaluation evaluation = evaluator.evaluate(event);

    RiskEvaluationAudit audit = auditFactory.createTransactionAudit(
        evaluation);

    saveAuditPort.save(audit);

    return evaluation;
  }
}
