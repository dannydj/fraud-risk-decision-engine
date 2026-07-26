package com.dannymedrano.fraudrisk.application.port.out.audit;

import java.util.Optional;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;

public interface FindRiskEvaluationAuditPort {

  Optional<RiskEvaluationAudit> findByEvaluationId(
      String evaluationId);
}
