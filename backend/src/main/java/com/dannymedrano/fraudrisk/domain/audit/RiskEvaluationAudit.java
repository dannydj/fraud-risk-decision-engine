package com.dannymedrano.fraudrisk.domain.audit;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

public record RiskEvaluationAudit(
    String evaluationId,
    String eventId,
    RiskEvaluationType evaluationType,
    Instant evaluatedAt,
    RiskScore riskScore,
    Decision decision,
    List<RuleResult> ruleResults) {

  public RiskEvaluationAudit {
    if (evaluationId == null || evaluationId.isBlank()) {
      throw new IllegalArgumentException(
          "Evaluation ID must not be blank");
    }

    if (eventId == null || eventId.isBlank()) {
      throw new IllegalArgumentException(
          "Event ID must not be blank");
    }

    if (evaluationType == null) {
      throw new IllegalArgumentException(
          "Evaluation type must not be null");
    }

    if (evaluatedAt == null) {
      throw new IllegalArgumentException(
          "Evaluated at must not be null");
    }

    if (riskScore == null) {
      throw new IllegalArgumentException(
          "Risk score must not be null");
    }

    if (decision == null) {
      throw new IllegalArgumentException(
          "Decision must not be null");
    }

    if (ruleResults == null) {
      throw new IllegalArgumentException(
          "Rule results must not be null");
    }

    if (ruleResults.stream().anyMatch(Objects::isNull)) {
      throw new IllegalArgumentException(
          "Rule results must not contain null entries");
    }

    ruleResults = List.copyOf(ruleResults);
  }
}
