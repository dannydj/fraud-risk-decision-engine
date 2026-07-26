package com.dannymedrano.fraudrisk.infrastructure.config;

import java.time.Clock;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.dannymedrano.fraudrisk.application.port.out.audit.RiskEvaluationIdGenerator;
import com.dannymedrano.fraudrisk.application.port.out.audit.SaveRiskEvaluationAuditPort;
import com.dannymedrano.fraudrisk.application.service.audit.RiskEvaluationAuditFactory;

@Configuration(proxyBeanMethods = false)
public class AuditApplicationConfiguration {

  @Bean
  Clock auditClock() {
    return Clock.systemUTC();
  }

  @Bean
  RiskEvaluationIdGenerator riskEvaluationIdGenerator() {
    return () -> UUID.randomUUID().toString();
  }

  @Bean
  RiskEvaluationAuditFactory riskEvaluationAuditFactory(
      RiskEvaluationIdGenerator evaluationIdGenerator,
      Clock auditClock) {
    return new RiskEvaluationAuditFactory(
        evaluationIdGenerator,
        auditClock);
  }

  @Bean
  @ConditionalOnProperty(prefix = "fraud-risk.audit.persistence", name = "enabled", havingValue = "false")
  SaveRiskEvaluationAuditPort disabledAuditPersistencePort() {
    return audit -> {
      // Audit persistence is explicitly disabled.
    };
  }
}
