package com.dannymedrano.fraudrisk.infrastructure.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.dannymedrano.fraudrisk.infrastructure.persistence.audit.PostgreSqlRiskEvaluationAuditAdapter;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "fraud-risk.audit.persistence", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuditPersistenceConfiguration {

  @Bean
  PostgreSqlRiskEvaluationAuditAdapter postgreSqlRiskEvaluationAuditAdapter(
      JdbcTemplate jdbcTemplate,
      PlatformTransactionManager transactionManager) {
    return new PostgreSqlRiskEvaluationAuditAdapter(
        jdbcTemplate,
        new TransactionTemplate(transactionManager));
  }
}
