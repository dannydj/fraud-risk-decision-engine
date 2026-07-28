package com.dannymedrano.fraudrisk.application.service.audit;

import com.dannymedrano.fraudrisk.application.port.in.audit.FindRiskEvaluationAuditUseCase;
import com.dannymedrano.fraudrisk.application.port.out.audit.FindRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;

public final class FindRiskEvaluationAuditService
    implements FindRiskEvaluationAuditUseCase {

  private final FindRiskEvaluationAuditPort findAuditPort;

  public FindRiskEvaluationAuditService(
      FindRiskEvaluationAuditPort findAuditPort) {
    if (findAuditPort == null) {
      throw new IllegalArgumentException(
          "Find risk evaluation audit port must not be null");
    }

    this.findAuditPort = findAuditPort;
  }

  @Override
  public RiskEvaluationAudit findByEvaluationId(
      String evaluationId) {
    if (evaluationId == null || evaluationId.isBlank()) {
      throw new IllegalArgumentException(
          "Evaluation ID must not be blank");
    }

    return findAuditPort
        .findByEvaluationId(evaluationId)
        .orElseThrow(
            () -> new RiskEvaluationAuditNotFoundException(
                evaluationId));
  }
}
