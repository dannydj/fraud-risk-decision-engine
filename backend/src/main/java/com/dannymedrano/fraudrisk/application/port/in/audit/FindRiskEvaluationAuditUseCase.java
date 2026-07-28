package com.dannymedrano.fraudrisk.application.port.in.audit;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;

public interface FindRiskEvaluationAuditUseCase {

  RiskEvaluationAudit findByEvaluationId(
      String evaluationId);
}
