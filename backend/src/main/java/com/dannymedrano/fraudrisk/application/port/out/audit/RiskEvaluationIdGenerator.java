package com.dannymedrano.fraudrisk.application.port.out.audit;

@FunctionalInterface
public interface RiskEvaluationIdGenerator {

  String generate();
}
