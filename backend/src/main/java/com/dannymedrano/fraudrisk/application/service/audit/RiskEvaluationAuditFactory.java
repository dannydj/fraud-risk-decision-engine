package com.dannymedrano.fraudrisk.application.service.audit;

import java.time.Clock;
import java.util.List;

import com.dannymedrano.fraudrisk.application.port.out.audit.RiskEvaluationIdGenerator;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.evaluation.transaction.TransactionRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

public final class RiskEvaluationAuditFactory {

  private final RiskEvaluationIdGenerator evaluationIdGenerator;
  private final Clock clock;

  public RiskEvaluationAuditFactory(
      RiskEvaluationIdGenerator evaluationIdGenerator,
      Clock clock) {
    if (evaluationIdGenerator == null) {
      throw new IllegalArgumentException(
          "Risk evaluation ID generator must not be null");
    }

    if (clock == null) {
      throw new IllegalArgumentException(
          "Clock must not be null");
    }

    this.evaluationIdGenerator = evaluationIdGenerator;
    this.clock = clock;
  }

  public RiskEvaluationAudit createAuthenticationAudit(
      AuthenticationRiskEvaluation evaluation) {
    if (evaluation == null) {
      throw new IllegalArgumentException(
          "Authentication risk evaluation must not be null");
    }

    return createAudit(
        evaluation.eventId(),
        RiskEvaluationType.AUTHENTICATION,
        evaluation.riskScore(),
        evaluation.decision(),
        evaluation.ruleResults());
  }

  public RiskEvaluationAudit createTransactionAudit(
      TransactionRiskEvaluation evaluation) {
    if (evaluation == null) {
      throw new IllegalArgumentException(
          "Transaction risk evaluation must not be null");
    }

    return createAudit(
        evaluation.eventId(),
        RiskEvaluationType.TRANSACTION,
        evaluation.riskScore(),
        evaluation.decision(),
        evaluation.ruleResults());
  }

  private RiskEvaluationAudit createAudit(
      String eventId,
      RiskEvaluationType evaluationType,
      RiskScore riskScore,
      Decision decision,
      List<RuleResult> ruleResults) {
    return new RiskEvaluationAudit(
        evaluationIdGenerator.generate(),
        eventId,
        evaluationType,
        clock.instant(),
        riskScore,
        decision,
        ruleResults);
  }
}
