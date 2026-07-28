package com.dannymedrano.fraudrisk.infrastructure.web.audit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dannymedrano.fraudrisk.application.port.in.audit.FindRiskEvaluationAuditUseCase;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;

@RestController
@RequestMapping("/api/v1/audits")
public class RiskEvaluationAuditController {

  private final FindRiskEvaluationAuditUseCase useCase;

  public RiskEvaluationAuditController(
      FindRiskEvaluationAuditUseCase useCase) {
    if (useCase == null) {
      throw new IllegalArgumentException(
          "Find risk evaluation audit use case must not be null");
    }

    this.useCase = useCase;
  }

  @GetMapping("/{evaluationId}")
  public RiskEvaluationAuditResponse findByEvaluationId(
      @PathVariable String evaluationId) {
    RiskEvaluationAudit audit = useCase.findByEvaluationId(
        evaluationId);

    return RiskEvaluationAuditResponse.from(
        audit);
  }
}
