package com.dannymedrano.fraudrisk.application.service.audit;

public final class RiskEvaluationAuditNotFoundException
    extends RuntimeException {

  private final String evaluationId;

  public RiskEvaluationAuditNotFoundException(
      String evaluationId) {
    super(
        "Risk evaluation audit not found for evaluation ID: "
            + evaluationId);

    this.evaluationId = evaluationId;
  }

  public String evaluationId() {
    return evaluationId;
  }
}
