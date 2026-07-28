package com.dannymedrano.fraudrisk.infrastructure.web.audit;

import java.time.Instant;
import java.util.List;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.infrastructure.web.common.RuleResultResponse;

public record RiskEvaluationAuditResponse(
    String evaluationId,
    String eventId,
    RiskEvaluationType evaluationType,
    Instant evaluatedAt,
    int riskScore,
    Decision decision,
    List<RuleResultResponse> ruleResults) {

  public RiskEvaluationAuditResponse {
    ruleResults = List.copyOf(ruleResults);
  }

  public static RiskEvaluationAuditResponse from(
      RiskEvaluationAudit audit) {
    if (audit == null) {
      throw new IllegalArgumentException(
          "Risk evaluation audit must not be null");
    }

    List<RuleResultResponse> ruleResponses = audit.ruleResults()
        .stream()
        .map(RuleResultResponse::from)
        .toList();

    return new RiskEvaluationAuditResponse(
        audit.evaluationId(),
        audit.eventId(),
        audit.evaluationType(),
        audit.evaluatedAt(),
        audit.riskScore().value(),
        audit.decision(),
        ruleResponses);
  }
}
