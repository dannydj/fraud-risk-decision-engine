package com.dannymedrano.fraudrisk.infrastructure.persistence.audit;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import com.dannymedrano.fraudrisk.application.port.out.audit.FindRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.application.port.out.audit.SaveRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

public final class PostgreSqlRiskEvaluationAuditAdapter
    implements SaveRiskEvaluationAuditPort,
    FindRiskEvaluationAuditPort {

  private static final String INSERT_AUDIT = """
      INSERT INTO risk_evaluation_audit (
          evaluation_id,
          event_id,
          evaluation_type,
          evaluated_at,
          risk_score,
          decision
      )
      VALUES (?, ?, ?, ?, ?, ?)
      """;

  private static final String INSERT_RULE_RESULT = """
      INSERT INTO risk_evaluation_audit_rule_result (
          evaluation_id,
          rule_position,
          rule_code,
          rule_name,
          triggered,
          score_impact,
          explanation,
          rule_version
      )
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
      """;

  private static final String SELECT_AUDIT = """
      SELECT
          evaluation_id,
          event_id,
          evaluation_type,
          evaluated_at,
          risk_score,
          decision
      FROM risk_evaluation_audit
      WHERE evaluation_id = ?
      """;

  private static final String SELECT_RULE_RESULTS = """
      SELECT
          rule_code,
          rule_name,
          triggered,
          score_impact,
          explanation,
          rule_version
      FROM risk_evaluation_audit_rule_result
      WHERE evaluation_id = ?
      ORDER BY rule_position
      """;

  private final JdbcTemplate jdbcTemplate;
  private final TransactionTemplate transactionTemplate;

  public PostgreSqlRiskEvaluationAuditAdapter(
      JdbcTemplate jdbcTemplate,
      TransactionTemplate transactionTemplate) {
    if (jdbcTemplate == null) {
      throw new IllegalArgumentException(
          "JDBC template must not be null");
    }

    if (transactionTemplate == null) {
      throw new IllegalArgumentException(
          "Transaction template must not be null");
    }

    this.jdbcTemplate = jdbcTemplate;
    this.transactionTemplate = transactionTemplate;
  }

  @Override
  public void save(RiskEvaluationAudit audit) {
    if (audit == null) {
      throw new IllegalArgumentException(
          "Risk evaluation audit must not be null");
    }

    transactionTemplate.executeWithoutResult(
        transactionStatus -> {
          insertAudit(audit);
          insertRuleResults(audit);
        });
  }

  @Override
  public Optional<RiskEvaluationAudit> findByEvaluationId(
      String evaluationId) {
    if (evaluationId == null || evaluationId.isBlank()) {
      throw new IllegalArgumentException(
          "Evaluation ID must not be blank");
    }

    List<AuditHeader> auditHeaders = jdbcTemplate.query(
        SELECT_AUDIT,
        (resultSet, rowNumber) -> new AuditHeader(
            resultSet.getString("evaluation_id"),
            resultSet.getString("event_id"),
            RiskEvaluationType.valueOf(
                resultSet.getString("evaluation_type")),
            resultSet
                .getTimestamp("evaluated_at")
                .toInstant(),
            new RiskScore(
                resultSet.getInt("risk_score")),
            Decision.valueOf(
                resultSet.getString("decision"))),
        evaluationId);

    if (auditHeaders.isEmpty()) {
      return Optional.empty();
    }

    AuditHeader header = auditHeaders.get(0);

    List<RuleResult> ruleResults = jdbcTemplate.query(
        SELECT_RULE_RESULTS,
        (resultSet, rowNumber) -> new RuleResult(
            resultSet.getString("rule_code"),
            resultSet.getString("rule_name"),
            resultSet.getBoolean("triggered"),
            resultSet.getInt("score_impact"),
            resultSet.getString("explanation"),
            resultSet.getString("rule_version")),
        evaluationId);

    return Optional.of(
        new RiskEvaluationAudit(
            header.evaluationId(),
            header.eventId(),
            header.evaluationType(),
            header.evaluatedAt(),
            header.riskScore(),
            header.decision(),
            ruleResults));
  }

  private void insertAudit(RiskEvaluationAudit audit) {
    jdbcTemplate.update(
        INSERT_AUDIT,
        audit.evaluationId(),
        audit.eventId(),
        audit.evaluationType().name(),
        Timestamp.from(audit.evaluatedAt()),
        audit.riskScore().value(),
        audit.decision().name());
  }

  private void insertRuleResults(
      RiskEvaluationAudit audit) {
    List<RuleResult> ruleResults = audit.ruleResults();

    for (int position = 0; position < ruleResults.size(); position++) {
      RuleResult ruleResult = ruleResults.get(position);

      jdbcTemplate.update(
          INSERT_RULE_RESULT,
          audit.evaluationId(),
          position,
          ruleResult.ruleCode(),
          ruleResult.ruleName(),
          ruleResult.triggered(),
          ruleResult.scoreImpact(),
          ruleResult.explanation(),
          ruleResult.ruleVersion());
    }
  }

  private record AuditHeader(
      String evaluationId,
      String eventId,
      RiskEvaluationType evaluationType,
      Instant evaluatedAt,
      RiskScore riskScore,
      Decision decision) {
  }
}
