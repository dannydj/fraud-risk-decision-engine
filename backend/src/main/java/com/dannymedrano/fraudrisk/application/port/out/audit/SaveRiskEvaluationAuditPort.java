package com.dannymedrano.fraudrisk.application.port.out.audit;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;

public interface SaveRiskEvaluationAuditPort {

  void save(RiskEvaluationAudit audit);
}
