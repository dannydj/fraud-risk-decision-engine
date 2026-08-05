# Version 1.0.0 Executive Summary

## Overview

The Fraud Risk Decision Engine is a non-production software-engineering portfolio project that demonstrates how fictional authentication and transaction events can be evaluated using deterministic, explainable, and auditable risk rules.

Version `1.0.0` establishes a stable and independently reproducible reference implementation. It is intended for technical review, education, professional documentation, and later use in articles or presentations.

The project uses fictional and synthetic data only. It is not intended to process real customer or financial information or replace a production fraud-management platform.

## Problem addressed

Digital financial systems need risk decisions that can be:

- calculated consistently;
- explained to technical and operational reviewers;
- persisted for later inspection;
- reproduced through documented commands;
- tested independently;
- evaluated with transparent security limitations.

This project addresses that engineering problem through a small, reviewable backend rather than through proprietary rules, real banking data, or unsupported production claims.

## Implemented capabilities

Version `1.0.0` includes:

- authentication-risk evaluation through a public REST endpoint;
- transaction-risk evaluation through a public REST endpoint;
- deterministic rules with explicit score impacts;
- threshold-based `ALLOW` and `REVIEW` decisions;
- explainable rule results;
- PostgreSQL-backed audit persistence;
- audit retrieval by evaluation identifier;
- Flyway database migrations;
- Docker Compose local execution;
- automated unit, controller, application, and PostgreSQL integration tests;
- a reproducible synthetic benchmark;
- security architecture documentation;
- a STRIDE-based threat model.

The current version 1 rules cannot produce `DENY` because the maximum authentication and transaction scores remain below the `DENY` threshold. This limitation is documented transparently and is not hidden through benchmark-only logic or altered thresholds.

## Architecture and engineering approach

The backend is implemented as a modular monolith with a lightweight hexagonal architecture.

The main responsibilities are separated into:

- **Domain:** events, rules, scores, decisions, explanations, and policies;
- **Application:** use cases, commands, orchestration, and ports;
- **Infrastructure:** REST controllers, persistence adapters, configuration, migrations, and runtime integration;
- **Benchmark:** synthetic scenarios, public-endpoint execution, result validation, and reporting.

This separation keeps domain decision logic independent from HTTP, PostgreSQL, Docker Compose, and benchmark file formats.

Architecture and security details are documented in:

- [Security Architecture](../../security/architecture.md)
- [STRIDE Threat Model](../../security/threat-model.md)

## Explainability

Each evaluation can expose:

- total risk score;
- final decision;
- rule code;
- rule name;
- whether the rule triggered;
- score impact;
- human-readable explanation;
- rule version.

Explainability helps a reviewer understand why a deterministic outcome was produced. It does not establish predictive accuracy or real-world fraud-detection effectiveness.

## Auditability

Completed evaluations can be converted into persisted audit records containing evaluation and rule-result information.

Version 1 includes:

- PostgreSQL-backed audit persistence;
- Flyway-managed schema creation;
- audit lookup by evaluation identifier;
- unit and integration tests;
- PostgreSQL integration testing with Testcontainers.

The implementation does not provide cryptographically immutable records, authenticated caller attribution, production retention, backup, or recovery controls.

## Reproducible benchmark

The benchmark contains eight fictional scenarios covering every currently possible triggered and non-triggered rule combination in version 1:

- four authentication scenarios;
- four transaction scenarios;
- six expected `ALLOW` decisions;
- two expected `REVIEW` decisions.

The benchmark:

- calls the existing public REST evaluation endpoints;
- does not duplicate domain risk logic;
- validates scores, decisions, and triggered rule codes;
- separates deterministic functional results from environment-dependent timing;
- generates a human-readable Markdown report;
- documents limitations and interpretation.

References:

- [Benchmark guide](../../../benchmark/README.md)
- [Benchmark report](../../../benchmark/report.md)
- [Synthetic scenarios](../../../benchmark/data/scenarios-v1.json)
- [Deterministic results](../../../benchmark/results/benchmark-results-v1.json)

The reported `100%` coverage refers only to version 1 rule-combination scenarios. It does not mean 100% fraud-detection accuracy.

## Verification summary

The version 1 implementation has been verified with:

- 186 backend tests;
- 0 test failures;
- 0 test errors;
- 0 skipped tests;
- 8 successful synthetic benchmark scenarios;
- repeated deterministic benchmark output;
- Docker Compose configuration validation;
- healthy backend and PostgreSQL containers during local verification;
- documented security architecture and 20-threat STRIDE analysis.

These results demonstrate implementation consistency and reproducibility within the defined portfolio scope. They do not constitute production certification or an independent security assessment.

## Security analysis

The security documentation identifies:

- protected assets;
- four trust boundaries;
- current repository-verifiable controls;
- missing production controls;
- residual risks;
- recommended future mitigations.

Known gaps include:

- no API authentication or authorization;
- no rate limiting or WAF;
- no centralized secrets management;
- no production encryption enforcement;
- no centralized monitoring or SIEM;
- no backup or disaster recovery;
- no immutable audit storage;
- no idempotent replay protection;
- no production supply-chain attestation.

These gaps are documented rather than presented as implemented controls.

## Data, privacy, and confidentiality

This release uses exclusively fictional and synthetic data created for the project.

The repository must not contain:

- real customer, employee, user, account, card, transaction, device, or session information;
- employer, client, vendor, or financial-institution information;
- credentials, private endpoints, keys, or certificates;
- proprietary source code;
- proprietary fraud rules;
- confidential operational details.

A production adaptation would require additional access-control, encryption, privacy, retention, monitoring, legal, compliance, and governance controls.

## Intended professional and educational use

Version `1.0.0` may be used to demonstrate:

- deterministic fraud-risk decision engineering;
- explainable scoring;
- audit-oriented backend design;
- hexagonal architecture;
- PostgreSQL integration;
- reproducible testing and benchmark evidence;
- explicit security reasoning;
- transparent technical limitations.

The release can support technical articles, presentations, demonstrations, and professional evidence when its non-production and synthetic-data limitations remain explicit.

## Explicit limitations

Version `1.0.0` does not claim:

- production readiness;
- regulatory compliance;
- penetration-test approval;
- predictive accuracy;
- real-world fraud-prevention effectiveness;
- false-positive or false-negative performance;
- prevented financial losses;
- adoption by an employer, client, vendor, or financial institution;
- national-scale or commercial impact;
- production performance guarantees.

## License

The project is distributed under the Apache License 2.0.

## Related project documentation

- [Root project README](../../../README.md)
- [Version 1.0.0 changelog](../../../CHANGELOG.md)
- [Security Architecture](../../security/architecture.md)
- [STRIDE Threat Model](../../security/threat-model.md)
- [Benchmark guide](../../../benchmark/README.md)
- [Benchmark report](../../../benchmark/report.md)
