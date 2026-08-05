# Fraud Risk Decision Engine v1.0.0 Evidence Package

## Purpose

This package consolidates the primary repository-verifiable evidence for version `1.0.0` of the Fraud Risk Decision Engine.

It is designed to help a technical reviewer understand:

- what problem the project addresses;
- what version `1.0.0` implements;
- how the architecture is organized;
- how explainability and auditability are demonstrated;
- how the synthetic benchmark can be reproduced;
- what security controls and limitations are documented;
- where the relevant source, tests, issues, pull requests, and release artifacts are located.

The package is text-first and reviewable directly in GitHub.

## Release status

Version `1.0.0` is the first stable portfolio release.

The final publication sequence is:

1. merge the release-preparation changes to `main`;
2. identify and verify the resulting release commit;
3. create the annotated tag `v1.0.0`;
4. push the tag to GitHub;
5. publish the GitHub Release `v1.0.0`;
6. confirm that the release links back to this evidence package.

The stable release links become authoritative after publication:

- [Git tag `v1.0.0`](https://github.com/dannydj/fraud-risk-decision-engine/tree/v1.0.0)
- [GitHub Release `v1.0.0`](https://github.com/dannydj/fraud-risk-decision-engine/releases/tag/v1.0.0)

## Start here

A reviewer should read the package in this order:

1. [Executive summary](executive-summary.md)
2. [Reproduction guide](reproduction.md)
3. [Verification index](verification-index.md)
4. [Security Architecture](../../security/architecture.md)
5. [STRIDE Threat Model](../../security/threat-model.md)
6. [Benchmark report](../../../benchmark/report.md)

## Package contents

### Executive summary

[`executive-summary.md`](executive-summary.md) explains:

- the engineering problem addressed;
- implemented version 1 capabilities;
- architecture and technical approach;
- explainability;
- auditability;
- benchmark coverage;
- security analysis;
- intended professional and educational use;
- explicit limitations.

### Reproduction guide

[`reproduction.md`](reproduction.md) provides a clean-checkout verification sequence covering:

- Docker Compose validation;
- PostgreSQL and backend startup;
- health verification;
- synthetic authentication evaluation;
- synthetic transaction evaluation;
- audit retrieval;
- benchmark execution;
- deterministic output comparison;
- report regeneration and validation;
- all backend tests;
- runtime shutdown.

### Verification index

[`verification-index.md`](verification-index.md) connects capabilities to:

- GitHub issues;
- pull requests;
- main-branch commits;
- implementation files;
- tests;
- benchmark outputs;
- architecture and security documentation;
- release artifacts.

## Implemented version 1 capabilities

Version `1.0.0` includes:

- deterministic authentication-risk evaluation;
- deterministic transaction-risk evaluation;
- explainable rule results;
- threshold-based `ALLOW` and `REVIEW` decisions;
- PostgreSQL-backed audit persistence;
- audit retrieval by evaluation identifier;
- Flyway database migrations;
- Docker Compose local execution;
- unit, controller, application, and PostgreSQL integration tests;
- a reproducible synthetic benchmark;
- security architecture documentation;
- a lightweight STRIDE threat model;
- Apache License 2.0;
- explicit synthetic-data and confidentiality policies.

## Verification snapshot

The verified release-preparation state includes:

- 186 backend tests;
- 0 failures;
- 0 errors;
- 0 skipped tests;
- 8 successful benchmark scenarios;
- byte-identical deterministic benchmark results across repeated execution;
- valid Docker Compose configuration;
- healthy PostgreSQL and backend containers during local verification;
- 4 repository-native Mermaid diagrams;
- 20 consistently documented STRIDE threats.

Exact runtime durations may vary by environment.

## Benchmark evidence

The benchmark covers every currently possible version 1 triggered and non-triggered rule combination:

- 4 authentication scenarios;
- 4 transaction scenarios;
- 6 `ALLOW` decisions;
- 2 `REVIEW` decisions;
- 0 reachable `DENY` decisions under the current version 1 rules.

References:

- [Benchmark guide](../../../benchmark/README.md)
- [Synthetic dataset](../../../benchmark/data/scenarios-v1.json)
- [Benchmark runner](../../../benchmark/run_benchmark.py)
- [Automatic validator](../../../benchmark/validate_benchmark.py)
- [Deterministic results](../../../benchmark/results/benchmark-results-v1.json)
- [Timing results](../../../benchmark/results/benchmark-timing-v1.json)
- [Benchmark report](../../../benchmark/report.md)

The benchmark demonstrates deterministic scenario behavior and version 1 rule-combination coverage. It does not measure predictive accuracy or real-world fraud-prevention effectiveness.

## Architecture and security evidence

References:

- [Security Architecture](../../security/architecture.md)
- [STRIDE Threat Model](../../security/threat-model.md)

The documentation identifies:

- protected assets;
- four trust boundaries;
- authentication, transaction, audit, and benchmark flows;
- current repository-verifiable controls;
- controls not implemented in version 1;
- residual risks;
- recommended future mitigations;
- explicit production and compliance limitations.

## Changelog

The version history and release summary are recorded in:

- [CHANGELOG.md](../../../CHANGELOG.md)

The `1.0.0` entry documents:

- implemented capabilities;
- verification results;
- known limitations;
- intended use;
- stable release link.

## Data and confidentiality policy

All examples, identifiers, timestamps, events, actors, devices, destinations, amounts, currencies, rule outcomes, audit records, benchmark scenarios, and documentation in this project are fictional and synthetic.

The repository and evidence package must not include:

- real customer, employee, or user data;
- real account, card, transaction, device, or session identifiers;
- employer, client, vendor, or financial-institution information;
- credentials, tokens, private endpoints, keys, or certificates;
- production transactions;
- proprietary source code;
- proprietary fraud rules;
- confidential operational information.

## Non-production limitations

This release does not claim:

- production readiness;
- regulatory compliance;
- penetration-test approval;
- predictive fraud-detection accuracy;
- real-world fraud-prevention effectiveness;
- false-positive or false-negative performance;
- prevented financial losses;
- adoption by any employer, client, vendor, or financial institution;
- production performance guarantees;
- national-scale or commercial impact.

Version 1 does not implement several production controls, including API authentication, authorization, rate limiting, centralized secrets management, centralized monitoring, backup, disaster recovery, and immutable audit storage.

## Captures

Captures are optional and supplementary.

Repository source, tests, benchmark outputs, and reproduction commands remain the primary evidence.

A capture should be added only when it materially improves reviewability, such as:

- the published GitHub Release page;
- a rendered Mermaid diagram;
- healthy Docker Compose services;
- the successful benchmark summary;
- the successful backend test summary;
- a representative synthetic evaluation and audit response.

Any capture must avoid sensitive, personal, employer, client, vendor, production, credential, certificate, and proprietary information.

## License

The project is distributed under the [Apache License 2.0](../../../LICENSE).

## Related repository documentation

- [Root project README](../../../README.md)
- [CHANGELOG.md](../../../CHANGELOG.md)
- [Security policy](../../../SECURITY.md)
- [Contribution guidelines](../../../CONTRIBUTING.md)
- [Benchmark guide](../../../benchmark/README.md)
- [Security Architecture](../../security/architecture.md)
- [STRIDE Threat Model](../../security/threat-model.md)
