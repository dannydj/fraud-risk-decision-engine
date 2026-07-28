package com.dannymedrano.fraudrisk.infrastructure.web.audit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.dannymedrano.fraudrisk.application.port.in.audit.FindRiskEvaluationAuditUseCase;
import com.dannymedrano.fraudrisk.application.service.audit.RiskEvaluationAuditNotFoundException;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationAudit;
import com.dannymedrano.fraudrisk.domain.audit.RiskEvaluationType;
import com.dannymedrano.fraudrisk.domain.evaluation.Decision;
import com.dannymedrano.fraudrisk.domain.evaluation.RiskScore;
import com.dannymedrano.fraudrisk.domain.rule.RuleResult;
import com.dannymedrano.fraudrisk.infrastructure.web.error.GlobalExceptionHandler;

class RiskEvaluationAuditControllerIntegrationTest {

  @Test
  void shouldRetrieveAuthenticationAudit()
      throws Exception {
    RiskEvaluationAudit audit = new RiskEvaluationAudit(
        "synthetic-auth-audit-mvc-001",
        "synthetic-auth-event-mvc-001",
        RiskEvaluationType.AUTHENTICATION,
        Instant.parse(
            "2026-07-27T05:00:00Z"),
        new RiskScore(60),
        Decision.REVIEW,
        List.of(
            new RuleResult(
                "AUTH_NEW_DEVICE",
                "Authentication from a new device",
                true,
                25,
                "Synthetic new-device signal",
                "1.0"),
            new RuleResult(
                "AUTH_REPEATED_FAILURES",
                "Repeated authentication failures",
                true,
                35,
                "Synthetic repeated-failure signal",
                "1.0")));

    MockMvc mockMvc = createMockMvc(
        evaluationId -> audit);

    mockMvc.perform(
        get(
            "/api/v1/audits/{evaluationId}",
            audit.evaluationId()))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.evaluationId")
                .value(audit.evaluationId()))
        .andExpect(
            jsonPath("$.eventId")
                .value(audit.eventId()))
        .andExpect(
            jsonPath("$.evaluationType")
                .value("AUTHENTICATION"))
        .andExpect(
            jsonPath("$.evaluatedAt")
                .value("2026-07-27T05:00:00Z"))
        .andExpect(
            jsonPath("$.riskScore")
                .value(60))
        .andExpect(
            jsonPath("$.decision")
                .value("REVIEW"))
        .andExpect(
            jsonPath("$.ruleResults.length()")
                .value(2))
        .andExpect(
            jsonPath("$.ruleResults[0].ruleCode")
                .value("AUTH_NEW_DEVICE"))
        .andExpect(
            jsonPath("$.ruleResults[1].ruleCode")
                .value(
                    "AUTH_REPEATED_FAILURES"));
  }

  @Test
  void shouldRetrieveTransactionAuditAndPreserveRuleOrder()
      throws Exception {
    RiskEvaluationAudit audit = new RiskEvaluationAudit(
        "synthetic-transaction-audit-mvc-001",
        "synthetic-transaction-event-mvc-001",
        RiskEvaluationType.TRANSACTION,
        Instant.parse(
            "2026-07-27T05:15:00Z"),
        new RiskScore(65),
        Decision.REVIEW,
        List.of(
            new RuleResult(
                "NEW_BENEFICIARY",
                "Transaction to a new beneficiary",
                true,
                30,
                "Synthetic new-beneficiary signal",
                "1.0"),
            new RuleResult(
                "TRANSACTION_VELOCITY",
                "Elevated transaction activity",
                true,
                35,
                "Synthetic transaction-velocity signal",
                "1.0")));

    MockMvc mockMvc = createMockMvc(
        evaluationId -> audit);

    mockMvc.perform(
        get(
            "/api/v1/audits/{evaluationId}",
            audit.evaluationId()))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.evaluationId")
                .value(audit.evaluationId()))
        .andExpect(
            jsonPath("$.eventId")
                .value(audit.eventId()))
        .andExpect(
            jsonPath("$.evaluationType")
                .value("TRANSACTION"))
        .andExpect(
            jsonPath("$.evaluatedAt")
                .value("2026-07-27T05:15:00Z"))
        .andExpect(
            jsonPath("$.riskScore")
                .value(65))
        .andExpect(
            jsonPath("$.decision")
                .value("REVIEW"))
        .andExpect(
            jsonPath("$.ruleResults.length()")
                .value(2))
        .andExpect(
            jsonPath("$.ruleResults[0].ruleCode")
                .value("NEW_BENEFICIARY"))
        .andExpect(
            jsonPath("$.ruleResults[1].ruleCode")
                .value(
                    "TRANSACTION_VELOCITY"));
  }

  @Test
  void shouldReturnStructuredNotFoundResponse()
      throws Exception {
    String evaluationId = "synthetic-missing-audit-mvc-001";

    FindRiskEvaluationAuditUseCase useCase = requestedEvaluationId -> {
      throw new RiskEvaluationAuditNotFoundException(
          requestedEvaluationId);
    };

    MockMvc mockMvc = createMockMvc(useCase);

    mockMvc.perform(
        get(
            "/api/v1/audits/{evaluationId}",
            evaluationId))
        .andExpect(status().isNotFound())
        .andExpect(
            jsonPath("$.timestamp")
                .exists())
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

  private MockMvc createMockMvc(
      FindRiskEvaluationAuditUseCase useCase) {
    RiskEvaluationAuditController controller = new RiskEvaluationAuditController(
        useCase);

    return MockMvcBuilders
        .standaloneSetup(controller)
        .setControllerAdvice(
            new GlobalExceptionHandler())
        .build();
  }
}
