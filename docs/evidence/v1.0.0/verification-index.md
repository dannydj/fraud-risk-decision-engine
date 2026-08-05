# Version 1.0.0 Verification Index

## Purpose

This index connects the main version `1.0.0` capabilities to repository issues, pull requests, implementation files, tests, benchmark outputs, and documentation.

Issue and pull-request activity documents the development history, but it does not prove technical correctness by itself. Each development reference is therefore paired with repository-verifiable source, tests, outputs, or reproduction instructions.

All project examples and evidence use fictional and synthetic data only.

## Stable release references

The following links become the stable release anchors after version `v1.0.0` is published:

- [Git tag `v1.0.0`](https://github.com/dannydj/fraud-risk-decision-engine/tree/v1.0.0)
- [GitHub Release `v1.0.0`](https://github.com/dannydj/fraud-risk-decision-engine/releases/tag/v1.0.0)
- [Version `1.0.0` changelog](../../../CHANGELOG.md)
- [Version `1.0.0` evidence package](README.md)
- [End-to-end reproduction guide](reproduction.md)

The final release commit is recorded in the Git tag and GitHub Release once publication is complete.

## Capability verification

| Capability | Development history | Repository evidence | Verification evidence |
|---|---|---|---|
| Authentication evaluation | [Issue #17](https://github.com/dannydj/fraud-risk-decision-engine/issues/17), [PR #18](https://github.com/dannydj/fraud-risk-decision-engine/pull/18) | [Authentication controller](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/authentication/AuthenticationRiskController.java), [request contract](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/authentication/AuthenticationRiskRequest.java), [response contract](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/authentication/AuthenticationRiskResponse.java) | [Authentication controller integration test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/web/authentication/AuthenticationRiskControllerIntegrationTest.java), [reproduction guide](reproduction.md#5-submit-a-synthetic-authentication-evaluation) |
| Transaction evaluation | [Issue #33](https://github.com/dannydj/fraud-risk-decision-engine/issues/33), [PR #38](https://github.com/dannydj/fraud-risk-decision-engine/pull/38) | [Transaction controller](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/transaction/TransactionRiskController.java), [request contract](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/transaction/TransactionRiskRequest.java), [response contract](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/transaction/TransactionRiskResponse.java) | [Transaction controller integration test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/web/transaction/TransactionRiskControllerIntegrationTest.java), [reproduction guide](reproduction.md#7-submit-a-synthetic-transaction-evaluation) |
| Explainable authentication rules | [Issues #9](https://github.com/dannydj/fraud-risk-decision-engine/issues/9) and [#11](https://github.com/dannydj/fraud-risk-decision-engine/issues/11), [PRs #10](https://github.com/dannydj/fraud-risk-decision-engine/pull/10) and [#12](https://github.com/dannydj/fraud-risk-decision-engine/pull/12) | [New-device rule](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/rule/authentication/NewDeviceAuthenticationRule.java), [failed-attempts rule](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/rule/authentication/FailedAttemptsAuthenticationRule.java), [shared rule result](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/rule/RuleResult.java) | [Authentication rule tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/domain/rule/authentication), [benchmark report](../../../benchmark/report.md) |
| Explainable transaction rules | [Issues #25](https://github.com/dannydj/fraud-risk-decision-engine/issues/25) and [#27](https://github.com/dannydj/fraud-risk-decision-engine/issues/27), [PRs #26](https://github.com/dannydj/fraud-risk-decision-engine/pull/26) and [#28](https://github.com/dannydj/fraud-risk-decision-engine/pull/28) | [New-beneficiary rule](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/rule/transaction/NewBeneficiaryTransactionRule.java), [transaction-velocity rule](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/rule/transaction/TransactionVelocityRiskRule.java) | [Transaction rule tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/domain/rule/transaction), [benchmark report](../../../benchmark/report.md) |
| Threshold decision policy | [Issue #5](https://github.com/dannydj/fraud-risk-decision-engine/issues/5), [PR #6](https://github.com/dannydj/fraud-risk-decision-engine/pull/6) | [Threshold policy](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/evaluation/ThresholdDecisionPolicy.java), [risk score](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/evaluation/RiskScore.java), [decision enum](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/evaluation/Decision.java) | [Threshold policy test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/domain/evaluation/ThresholdDecisionPolicyTest.java), [benchmark reachability explanation](../../../benchmark/report.md#outcome-reachability) |
| Audit domain model and ports | [Issue #34](https://github.com/dannydj/fraud-risk-decision-engine/issues/34), [PR #39](https://github.com/dannydj/fraud-risk-decision-engine/pull/39) | [Audit domain model](../../../backend/src/main/java/com/dannymedrano/fraudrisk/domain/audit/RiskEvaluationAudit.java), [audit output ports](../../../backend/src/main/java/com/dannymedrano/fraudrisk/application/port/out/audit) | [Audit model test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/domain/audit/RiskEvaluationAuditTest.java), [port tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/application/port/out/audit) |
| PostgreSQL audit adapter | [Issue #40](https://github.com/dannydj/fraud-risk-decision-engine/issues/40), [PR #41](https://github.com/dannydj/fraud-risk-decision-engine/pull/41) | [PostgreSQL adapter package](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/persistence/audit), [Flyway migration](../../../backend/src/main/resources/db/migration/V1__create_risk_evaluation_audit_tables.sql) | [PostgreSQL adapter integration test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/persistence/audit/PostgreSqlRiskEvaluationAuditAdapterIntegrationTest.java) |
| Automatic audit persistence | [Issue #42](https://github.com/dannydj/fraud-risk-decision-engine/issues/42), [PR #43](https://github.com/dannydj/fraud-risk-decision-engine/pull/43), [main commit `8acc509`](https://github.com/dannydj/fraud-risk-decision-engine/commit/8acc50981195641ad1f91ad3fc7eb49d2d1fe5a6) | [Audit factory](../../../backend/src/main/java/com/dannymedrano/fraudrisk/application/service/audit/RiskEvaluationAuditFactory.java), authentication and transaction evaluation services | [Audit factory test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/application/service/audit/RiskEvaluationAuditFactoryTest.java), [application persistence integration test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/persistence/audit/RiskEvaluationAuditApplicationIntegrationTest.java) |
| Audit retrieval API | [Issue #44](https://github.com/dannydj/fraud-risk-decision-engine/issues/44), [PR #45](https://github.com/dannydj/fraud-risk-decision-engine/pull/45), [main commit `96fca5f`](https://github.com/dannydj/fraud-risk-decision-engine/commit/96fca5fef117bb0af961042c7805d9fbc7c3568f) | [Audit controller](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/audit/RiskEvaluationAuditController.java), [audit response](../../../backend/src/main/java/com/dannymedrano/fraudrisk/infrastructure/web/audit/RiskEvaluationAuditResponse.java), [audit lookup service](../../../backend/src/main/java/com/dannymedrano/fraudrisk/application/service/audit/FindRiskEvaluationAuditService.java) | [Audit controller integration test](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/web/audit/RiskEvaluationAuditControllerIntegrationTest.java), [reproduction guide](reproduction.md#6-retrieve-the-persisted-authentication-audit) |
| Docker Compose local runtime | [Issue #46](https://github.com/dannydj/fraud-risk-decision-engine/issues/46), [PR #47](https://github.com/dannydj/fraud-risk-decision-engine/pull/47), [main commit `884401a`](https://github.com/dannydj/fraud-risk-decision-engine/commit/884401a05e161459969886b7bb53b165022a2a0e) | [Compose configuration](../../../compose.yaml), [backend Dockerfile](../../../backend/Dockerfile), [root README](../../../README.md) | `docker compose config --quiet`, container health checks, [reproduction guide](reproduction.md#2-validate-docker-compose-configuration) |
| Reproducible synthetic benchmark | [Issue #48](https://github.com/dannydj/fraud-risk-decision-engine/issues/48), [PR #49](https://github.com/dannydj/fraud-risk-decision-engine/pull/49), [main commit `7b64480`](https://github.com/dannydj/fraud-risk-decision-engine/commit/7b644803e1074d35b6cccbad6f9eaab37e47c1bf) | [Benchmark guide](../../../benchmark/README.md), [dataset](../../../benchmark/data/scenarios-v1.json), [runner](../../../benchmark/run_benchmark.py), [validator](../../../benchmark/validate_benchmark.py) | [Deterministic results](../../../benchmark/results/benchmark-results-v1.json), [benchmark report](../../../benchmark/report.md), [reproduction guide](reproduction.md#8-execute-the-complete-synthetic-benchmark) |
| Security architecture and STRIDE threat model | [Issue #50](https://github.com/dannydj/fraud-risk-decision-engine/issues/50), [PR #51](https://github.com/dannydj/fraud-risk-decision-engine/pull/51), [main commit `9fd9fcc`](https://github.com/dannydj/fraud-risk-decision-engine/commit/9fd9fcc3052c61fd054f1e713af9687afc861f8a) | [Security architecture](../../security/architecture.md), [STRIDE threat model](../../security/threat-model.md) | Four Mermaid diagrams, 20 consistently structured threats, backend tests and Compose validation documented in PR #51 |
| Version `1.0.0` release and evidence package | [Issue #52](https://github.com/dannydj/fraud-risk-decision-engine/issues/52) | [Changelog](../../../CHANGELOG.md), [executive summary](executive-summary.md), [reproduction guide](reproduction.md), this verification index | Final release PR, tag, release notes, and release commit are added when publication is completed |

## Test evidence

The complete backend test suite verifies domain, application, web, and PostgreSQL persistence behavior.

Primary test locations:

- [Application service tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/application/service)
- [Domain tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/domain)
- [Web tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/web)
- [PostgreSQL persistence tests](../../../backend/src/test/java/com/dannymedrano/fraudrisk/infrastructure/persistence/audit)

Version `1.0.0` expected summary:

```text
Tests run: 186, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

This count describes the verified release state. Future versions may contain a different test count.

## Benchmark evidence

The benchmark evidence consists of:

- [Versioned synthetic dataset](../../../benchmark/data/scenarios-v1.json)
- [REST benchmark runner](../../../benchmark/run_benchmark.py)
- [Report generator](../../../benchmark/generate_report.py)
- [Automatic validator](../../../benchmark/validate_benchmark.py)
- [Deterministic functional output](../../../benchmark/results/benchmark-results-v1.json)
- [Environment-dependent timing output](../../../benchmark/results/benchmark-timing-v1.json)
- [Human-readable report](../../../benchmark/report.md)

The benchmark covers all eight currently possible version 1 rule combinations. This is scenario coverage, not predictive accuracy.

## Architecture and security evidence

- [Security Architecture](../../security/architecture.md)
- [STRIDE Threat Model](../../security/threat-model.md)
- [Executive summary](executive-summary.md)

The architecture document provides text-source Mermaid diagrams. The threat model separates current controls from residual gaps and future mitigations.

## Repository policy and legal references

- [Root README and synthetic-data policy](../../../README.md)
- [Apache License 2.0](../../../LICENSE)
- [Security policy](../../../SECURITY.md)
- [Contribution guidance](../../../CONTRIBUTING.md)
- [Version `1.0.0` changelog](../../../CHANGELOG.md)

## Captures

Captures are supplementary evidence only. Repository source, tests, benchmark outputs, and reproduction commands remain the primary verifiable evidence.

Any captures prepared for version `1.0.0` must:

- use fictional and synthetic data only;
- avoid credentials, tokens, certificates, keys, private endpoints, and local absolute paths where practical;
- exclude employer, client, vendor, production, personal, and proprietary information;
- include enough context and a caption describing what is verified;
- avoid replacing text-source evidence that GitHub can render directly.

A final capture index may be added after the GitHub Release is published.

## Interpretation limitations

This index does not claim that:

- an issue or pull request alone proves correctness;
- test success proves production readiness;
- scenario coverage proves fraud-detection accuracy;
- local timing proves production performance;
- architecture documentation certifies security;
- the release satisfies regulatory obligations;
- the project has been adopted by any employer, client, vendor, or financial institution;
- the project has prevented financial loss or produced real-world impact.

## Final publication checklist

- [ ] release-preparation PR merged to `main`;
- [ ] verified release commit identified;
- [ ] annotated tag `v1.0.0` created from that commit;
- [ ] tag pushed to GitHub;
- [ ] GitHub Release `v1.0.0` published;
- [ ] release date confirmed as `2026-08-05`;
- [ ] release notes link to this evidence package;
- [ ] stable release and tag links verified;
- [ ] final release capture recorded if materially useful;
- [ ] Issue #52 closed through the release-preparation PR.
