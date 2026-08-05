# Changelog

All notable changes to the Fraud Risk Decision Engine are documented in this file.

The project follows semantic versioning for stable releases.

## [1.0.0] - 2026-08-05

### Added

- Deterministic authentication-risk evaluation through a public REST endpoint.
- Deterministic transaction-risk evaluation through a public REST endpoint.
- Explainable rule results containing rule codes, names, score impacts, explanations, and rule versions.
- Threshold-based risk decisions for the outcomes currently reachable in version 1: `ALLOW` and `REVIEW`.
- PostgreSQL-backed persistence of risk-evaluation audit records.
- Audit retrieval by evaluation identifier through a public REST endpoint.
- Flyway-managed database schema migration.
- Lightweight hexagonal architecture separating domain, application, and infrastructure responsibilities.
- Docker Compose runtime for the Spring Boot backend and PostgreSQL 16.
- Container health checks and backend startup dependency on PostgreSQL health.
- Unit, controller, application, and PostgreSQL integration tests.
- Reproducible synthetic benchmark covering all eight possible version 1 rule combinations.
- Deterministic machine-readable benchmark results.
- Environment-dependent benchmark timing output with explicit limitations.
- Human-readable benchmark report and automatic benchmark validation.
- Security architecture documentation with repository-native Mermaid diagrams.
- Lightweight STRIDE threat model documenting 20 relevant threats, current controls, residual risks, and future mitigations.
- Apache License 2.0.
- Explicit fictional-and-synthetic-data-only policy.
- Explicit non-production and confidentiality limitations.

### Verification

- Complete backend test suite: 186 tests, 0 failures, 0 errors, 0 skipped.
- Eight synthetic benchmark scenarios pass through the public REST evaluation endpoints.
- Repeated benchmark execution produces identical deterministic functional results.
- Docker Compose configuration validation passes.
- Application and PostgreSQL containers reach healthy status in the documented local runtime.

### Known limitations

- Version 1 does not implement API authentication or authorization.
- Version 1 does not implement rate limiting, WAF protection, centralized monitoring, secrets management, backup, or disaster recovery.
- Audit records are not cryptographically signed or stored in immutable infrastructure.
- Idempotent or replay-resistant event processing is not implemented.
- The maximum authentication score is `60`.
- The maximum transaction score is `65`.
- The `DENY` threshold begins at `70`; therefore, `DENY` is not reachable under the current version 1 rules.
- Benchmark timing is environment-dependent and is not a production performance guarantee.
- The project uses only fictional and synthetic data.
- The release does not claim predictive accuracy, real-world fraud-prevention effectiveness, prevented financial losses, production readiness, regulatory compliance, or adoption by any organization.

### Intended use

Version `1.0.0` is an educational and professional portfolio release intended to demonstrate:

- deterministic and explainable fraud-risk decision engineering;
- audit-oriented software design;
- modular and testable backend architecture;
- reproducible technical evidence;
- explicit security analysis and transparent limitations.

It is not intended to process real customer or financial data or replace a production fraud-management platform.

[1.0.0]: https://github.com/dannydj/fraud-risk-decision-engine/releases/tag/v1.0.0
