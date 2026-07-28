package com.dannymedrano.fraudrisk.infrastructure.persistence.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.dannymedrano.fraudrisk.application.port.in.authentication.EvaluateAuthenticationRiskCommand;
import com.dannymedrano.fraudrisk.application.port.in.authentication.EvaluateAuthenticationRiskUseCase;
import com.dannymedrano.fraudrisk.application.port.in.transaction.EvaluateTransactionRiskCommand;
import com.dannymedrano.fraudrisk.application.port.in.transaction.EvaluateTransactionRiskUseCase;
import com.dannymedrano.fraudrisk.application.port.out.audit.FindRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.evaluation.authentication.AuthenticationRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.evaluation.transaction.TransactionRiskEvaluation;
import com.dannymedrano.fraudrisk.domain.event.authentication.AuthenticationChannel;
import com.dannymedrano.fraudrisk.domain.event.transaction.TransactionType;

@Testcontainers
@SpringBootTest(properties = {
    "spring.autoconfigure.exclude=",
    "fraud-risk.audit.persistence.enabled=true"
})
@AutoConfigureMockMvc
class RiskEvaluationAuditApplicationIntegrationTest {

  @Container
  @SuppressWarnings("resource")
  private static final PostgreSQLContainer POSTGRESQL = new PostgreSQLContainer("postgres:16-alpine")
      .withDatabaseName("fraud_risk_application_test")
      .withUsername("fraud_risk")
      .withPassword("fraud_risk");

  @DynamicPropertySource
  static void configurePostgreSql(
      DynamicPropertyRegistry registry) {
    registry.add(
        "spring.datasource.url",
        POSTGRESQL::getJdbcUrl);
    registry.add(
        "spring.datasource.username",
        POSTGRESQL::getUsername);
    registry.add(
        "spring.datasource.password",
        POSTGRESQL::getPassword);
  }

  @Autowired
  private EvaluateAuthenticationRiskUseCase authenticationRiskUseCase;

  @Autowired
  private EvaluateTransactionRiskUseCase transactionRiskUseCase;

  @Autowired
  private FindRiskEvaluationAuditPort findAuditPort;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private MockMvc mockMvc;

  @BeforeEach
  void cleanDatabase() {
    jdbcTemplate.update(
        "DELETE FROM risk_evaluation_audit");
  }

  @Test
  void shouldPersistAuthenticationEvaluationThroughApplicationService() {
    EvaluateAuthenticationRiskCommand command = new EvaluateAuthenticationRiskCommand(
        "synthetic-auth-application-event-001",
        java.time.Instant.parse(
            "2026-07-26T05:30:00Z"),
        "synthetic-auth-actor-001",
        AuthenticationChannel.MOBILE,
        true,
        3);

    AuthenticationRiskEvaluation evaluation = authenticationRiskUseCase.evaluate(command);

    String evaluationId = findEvaluationIdByEventId(
        command.eventId());

    assertFalse(evaluationId.isBlank());

    RiskEvaluationAudit audit = findAuditPort
        .findByEvaluationId(evaluationId)
        .orElseThrow();

    assertEquals(
        evaluation.eventId(),
        audit.eventId());
    assertEquals(
        RiskEvaluationType.AUTHENTICATION,
        audit.evaluationType());
    assertEquals(
        new RiskScore(60),
        audit.riskScore());
    assertEquals(
        Decision.REVIEW,
        audit.decision());
    assertEquals(
        evaluation.ruleResults(),
        audit.ruleResults());
    assertEquals(
        1,
        countAuditsForEvent(command.eventId()));
  }

  @Test
  void shouldPersistTransactionEvaluationThroughApplicationService() {
    EvaluateTransactionRiskCommand command = new EvaluateTransactionRiskCommand(
        "synthetic-transaction-application-event-001",
        java.time.Instant.parse(
            "2026-07-26T05:45:00Z"),
        "synthetic-transaction-actor-001",
        TransactionType.TRANSFER,
        new BigDecimal("1500.00"),
        "USD",
        "synthetic-destination-001",
        true,
        5);

    TransactionRiskEvaluation evaluation = transactionRiskUseCase.evaluate(command);

    String evaluationId = findEvaluationIdByEventId(
        command.eventId());

    assertFalse(evaluationId.isBlank());

    RiskEvaluationAudit audit = findAuditPort
        .findByEvaluationId(evaluationId)
        .orElseThrow();

    assertEquals(
        evaluation.eventId(),
        audit.eventId());
    assertEquals(
        RiskEvaluationType.TRANSACTION,
        audit.evaluationType());
    assertEquals(
        new RiskScore(65),
        audit.riskScore());
    assertEquals(
        Decision.REVIEW,
        audit.decision());
    assertEquals(
        evaluation.ruleResults(),
        audit.ruleResults());
    assertEquals(
        "NEW_BENEFICIARY",
        audit.ruleResults()
            .get(0)
            .ruleCode());
    assertEquals(
        "TRANSACTION_VELOCITY",
        audit.ruleResults()
            .get(1)
            .ruleCode());
    assertEquals(
        1,
        countAuditsForEvent(command.eventId()));
  }

  @Test
  void shouldGenerateUniqueNonBlankEvaluationIds() {
    EvaluateAuthenticationRiskCommand firstCommand = new EvaluateAuthenticationRiskCommand(
        "synthetic-auth-unique-event-001",
        java.time.Instant.parse(
            "2026-07-26T06:00:00Z"),
        "synthetic-auth-actor-unique-001",
        AuthenticationChannel.WEB,
        false,
        0);

    EvaluateAuthenticationRiskCommand secondCommand = new EvaluateAuthenticationRiskCommand(
        "synthetic-auth-unique-event-002",
        java.time.Instant.parse(
            "2026-07-26T06:01:00Z"),
        "synthetic-auth-actor-unique-002",
        AuthenticationChannel.WEB,
        false,
        0);

    authenticationRiskUseCase.evaluate(firstCommand);
    authenticationRiskUseCase.evaluate(secondCommand);

    List<String> evaluationIds = jdbcTemplate.queryForList(
        """
            SELECT evaluation_id
            FROM risk_evaluation_audit
            ORDER BY event_id
            """,
        String.class);

    assertEquals(2, evaluationIds.size());
    assertTrue(
        evaluationIds.stream()
            .noneMatch(String::isBlank));
    assertNotEquals(
        evaluationIds.get(0),
        evaluationIds.get(1));
  }

  @Test
  void shouldPersistAndRetrieveAuthenticationAuditThroughRestApi()
      throws Exception {
    EvaluateAuthenticationRiskCommand command = new EvaluateAuthenticationRiskCommand(
        "synthetic-auth-rest-event-001",
        java.time.Instant.parse(
            "2026-07-27T06:00:00Z"),
        "synthetic-auth-rest-actor-001",
        AuthenticationChannel.MOBILE,
        true,
        3);

    AuthenticationRiskEvaluation evaluation = authenticationRiskUseCase.evaluate(
        command);

    String evaluationId = findEvaluationIdByEventId(
        command.eventId());

    mockMvc.perform(
        get(
            "/api/v1/audits/{evaluationId}",
            evaluationId))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.evaluationId")
                .value(evaluationId))
        .andExpect(
            jsonPath("$.eventId")
                .value(command.eventId()))
        .andExpect(
            jsonPath("$.evaluationType")
                .value("AUTHENTICATION"))
        .andExpect(
            jsonPath("$.evaluatedAt")
                .exists())
        .andExpect(
            jsonPath("$.riskScore")
                .value(
                    evaluation
                        .riskScore()
                        .value()))
        .andExpect(
            jsonPath("$.decision")
                .value(
                    evaluation
                        .decision()
                        .name()))
        .andExpect(
            jsonPath("$.ruleResults.length()")
                .value(
                    evaluation
                        .ruleResults()
                        .size()))
        .andExpect(
            jsonPath("$.ruleResults[0].ruleCode")
                .value(
                    evaluation
                        .ruleResults()
                        .get(0)
                        .ruleCode()))
        .andExpect(
            jsonPath("$.ruleResults[1].ruleCode")
                .value(
                    evaluation
                        .ruleResults()
                        .get(1)
                        .ruleCode()));
  }

  @Test
  void shouldPersistAndRetrieveTransactionAuditThroughRestApi()
      throws Exception {
    EvaluateTransactionRiskCommand command = new EvaluateTransactionRiskCommand(
        "synthetic-transaction-rest-event-001",
        java.time.Instant.parse(
            "2026-07-27T06:15:00Z"),
        "synthetic-transaction-rest-actor-001",
        TransactionType.TRANSFER,
        new BigDecimal("1500.00"),
        "USD",
        "synthetic-rest-destination-001",
        true,
        5);

    TransactionRiskEvaluation evaluation = transactionRiskUseCase.evaluate(
        command);

    String evaluationId = findEvaluationIdByEventId(
        command.eventId());

    mockMvc.perform(
        get(
            "/api/v1/audits/{evaluationId}",
            evaluationId))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.evaluationId")
                .value(evaluationId))
        .andExpect(
            jsonPath("$.eventId")
                .value(command.eventId()))
        .andExpect(
            jsonPath("$.evaluationType")
                .value("TRANSACTION"))
        .andExpect(
            jsonPath("$.evaluatedAt")
                .exists())
        .andExpect(
            jsonPath("$.riskScore")
                .value(
                    evaluation
                        .riskScore()
                        .value()))
        .andExpect(
            jsonPath("$.decision")
                .value(
                    evaluation
                        .decision()
                        .name()))
        .andExpect(
            jsonPath("$.ruleResults.length()")
                .value(
                    evaluation
                        .ruleResults()
                        .size()))
        .andExpect(
            jsonPath("$.ruleResults[0].ruleCode")
                .value(
                    "NEW_BENEFICIARY"))
        .andExpect(
            jsonPath("$.ruleResults[1].ruleCode")
                .value(
                    "TRANSACTION_VELOCITY"));
  }

  @Test
  void shouldReturnNotFoundThroughFullSpringContext()
      throws Exception {
    String evaluationId = "synthetic-missing-rest-audit-001";

    mockMvc.perform(
        get(
            "/api/v1/audits/{evaluationId}",
            evaluationId))
        .andExpect(status().isNotFound())
        .andExpect(
            jsonPath("$.status")
                .value(404))
        .andExpect(
            jsonPath("$.error")
                .value("AUDIT_NOT_FOUND"))
        .andExpect(
            jsonPath("$.message")
                .value(
                    "Risk evaluation audit not found "
                        + "for evaluation ID: "
                        + evaluationId))
        .andExpect(
            jsonPath("$.path")
                .value(
                    "/api/v1/audits/"
                        + evaluationId))
        .andExpect(
            jsonPath("$.fieldErrors.length()")
                .value(0));
  }

  private String findEvaluationIdByEventId(
      String eventId) {
    return jdbcTemplate.queryForObject(
        """
            SELECT evaluation_id
            FROM risk_evaluation_audit
            WHERE event_id = ?
            """,
        String.class,
        eventId);
  }

  private int countAuditsForEvent(
      String eventId) {
    Integer count = jdbcTemplate.queryForObject(
        """
            SELECT COUNT(*)
            FROM risk_evaluation_audit
            WHERE event_id = ?
            """,
        Integer.class,
        eventId);

    return count == null ? 0 : count;
  }
}
