package com.dannymedrano.fraudrisk.infrastructure.persistence.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;

@Testcontainers
class PostgreSqlRiskEvaluationAuditAdapterIntegrationTest {

  @Container
  @SuppressWarnings("resource")
  private static final PostgreSQLContainer POSTGRESQL = new PostgreSQLContainer("postgres:16-alpine")
      .withDatabaseName("fraud_risk_test")
      .withUsername("fraud_risk")
      .withPassword("fraud_risk");

  private static JdbcTemplate jdbcTemplate;

  private static PostgreSqlRiskEvaluationAuditAdapter adapter;

  @BeforeAll
  static void setUpInfrastructure() {
    DriverManagerDataSource dataSource = new DriverManagerDataSource();

    dataSource.setDriverClassName("org.postgresql.Driver");
    dataSource.setUrl(POSTGRESQL.getJdbcUrl());
    dataSource.setUsername(POSTGRESQL.getUsername());
    dataSource.setPassword(POSTGRESQL.getPassword());

    Flyway.configure()
        .dataSource(dataSource)
        .load()
        .migrate();

    jdbcTemplate = new JdbcTemplate(dataSource);

    TransactionTemplate transactionTemplate = new TransactionTemplate(
        new DataSourceTransactionManager(dataSource));

    adapter = new PostgreSqlRiskEvaluationAuditAdapter(
        jdbcTemplate,
        transactionTemplate);
  }

  @BeforeEach
  void cleanDatabase() {
    jdbcTemplate.update(
        "DELETE FROM risk_evaluation_audit");
  }

  @Test
  void shouldSaveAndRetrieveAuthenticationAudit() {
    RiskEvaluationAudit audit = createAuthenticationAudit();

    adapter.save(audit);

    Optional<RiskEvaluationAudit> result = adapter.findByEvaluationId(
        audit.evaluationId());

    assertTrue(result.isPresent());
    assertEquals(audit, result.orElseThrow());
  }

  @Test
  void shouldSaveAndRetrieveTransactionAuditAndPreserveRuleOrder() {
    RiskEvaluationAudit audit = createTransactionAudit();

    adapter.save(audit);

    RiskEvaluationAudit storedAudit = adapter
        .findByEvaluationId(audit.evaluationId())
        .orElseThrow();

    assertEquals(audit, storedAudit);
    assertEquals(
        "NEW_BENEFICIARY",
        storedAudit.ruleResults().get(0).ruleCode());
    assertEquals(
        "TRANSACTION_VELOCITY",
        storedAudit.ruleResults().get(1).ruleCode());
  }

  @Test
  void shouldReturnEmptyWhenEvaluationDoesNotExist() {
    Optional<RiskEvaluationAudit> result = adapter.findByEvaluationId(
        "synthetic-missing-evaluation");

    assertTrue(result.isEmpty());
  }

  @Test
  void shouldRejectDuplicateEvaluationIdWithoutReplacingOriginalAudit() {
    RiskEvaluationAudit originalAudit = createTransactionAudit();

    RiskEvaluationAudit duplicateAudit = new RiskEvaluationAudit(
        originalAudit.evaluationId(),
        "synthetic-duplicate-event",
        RiskEvaluationType.TRANSACTION,
        Instant.parse("2026-07-25T21:30:00Z"),
        new RiskScore(0),
        Decision.ALLOW,
        List.of());

    adapter.save(originalAudit);

    assertThrows(
        DuplicateKeyException.class,
        () -> adapter.save(duplicateAudit));

    RiskEvaluationAudit storedAudit = adapter
        .findByEvaluationId(
            originalAudit.evaluationId())
        .orElseThrow();

    assertEquals(originalAudit, storedAudit);
  }

  @Test
  void shouldRollBackAuditWhenRuleResultInsertionFails() {
    RuleResult oversizedRuleResult = new RuleResult(
        "R".repeat(121),
        "Synthetic oversized rule",
        true,
        20,
        "This synthetic rule exceeds the database code length",
        "1.0");

    RiskEvaluationAudit audit = new RiskEvaluationAudit(
        "synthetic-evaluation-rollback-001",
        "synthetic-event-rollback-001",
        RiskEvaluationType.AUTHENTICATION,
        Instant.parse("2026-07-25T21:45:00Z"),
        new RiskScore(20),
        Decision.ALLOW,
        List.of(oversizedRuleResult));

    assertThrows(
        DataIntegrityViolationException.class,
        () -> adapter.save(audit));

    Integer auditCount = jdbcTemplate.queryForObject(
        """
            SELECT COUNT(*)
            FROM risk_evaluation_audit
            WHERE evaluation_id = ?
            """,
        Integer.class,
        audit.evaluationId());

    Integer ruleResultCount = jdbcTemplate.queryForObject(
        """
            SELECT COUNT(*)
            FROM risk_evaluation_audit_rule_result
            WHERE evaluation_id = ?
            """,
        Integer.class,
        audit.evaluationId());

    assertEquals(0, auditCount);
    assertEquals(0, ruleResultCount);
  }

  private RiskEvaluationAudit createAuthenticationAudit() {
    RuleResult newDeviceRule = new RuleResult(
        "AUTH_NEW_DEVICE",
        "Authentication from a new device",
        true,
        25,
        "The synthetic authentication uses a new device",
        "1.0");

    RuleResult failedAttemptsRule = new RuleResult(
        "AUTH_REPEATED_FAILURES",
        "Repeated failed authentication attempts",
        true,
        35,
        "The synthetic authentication contains repeated failures",
        "1.0");

    return new RiskEvaluationAudit(
        "synthetic-auth-evaluation-001",
        "synthetic-auth-event-001",
        RiskEvaluationType.AUTHENTICATION,
        Instant.parse("2026-07-25T21:00:00Z"),
        new RiskScore(60),
        Decision.REVIEW,
        List.of(
            newDeviceRule,
            failedAttemptsRule));
  }

  private RiskEvaluationAudit createTransactionAudit() {
    RuleResult newBeneficiaryRule = new RuleResult(
        "NEW_BENEFICIARY",
        "Transaction to a new beneficiary",
        true,
        30,
        "The synthetic transaction uses a new beneficiary",
        "1.0");

    RuleResult velocityRule = new RuleResult(
        "TRANSACTION_VELOCITY",
        "Elevated recent transaction activity",
        true,
        35,
        "The synthetic transaction meets the velocity threshold",
        "1.0");

    return new RiskEvaluationAudit(
        "synthetic-transaction-evaluation-001",
        "synthetic-transaction-event-001",
        RiskEvaluationType.TRANSACTION,
        Instant.parse("2026-07-25T21:15:00Z"),
        new RiskScore(65),
        Decision.REVIEW,
        List.of(
            newBeneficiaryRule,
            velocityRule));
  }
}
