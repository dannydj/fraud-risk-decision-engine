# Fraud Risk Decision Engine

An explainable and auditable fraud-risk decision engine for evaluating fictional and synthetic authentication and transaction events.

The project demonstrates deterministic risk rules, transparent scoring, PostgreSQL-backed audit persistence, reproducible verification, and explicit security analysis through a modular Java backend.

> **Portfolio scope:** This is a non-production educational and professional project. It does not process real customer or financial data.

## Version 1.0.0

Version `1.0.0` is the first stable portfolio release.

- [GitHub Release v1.0.0](https://github.com/dannydj/fraud-risk-decision-engine/releases/tag/v1.0.0)
- [Version 1.0.0 evidence package](docs/evidence/v1.0.0/README.md)
- [Changelog](CHANGELOG.md)
- [End-to-end reproduction guide](docs/evidence/v1.0.0/reproduction.md)

The release and tag links become active when the final release publication is completed.

## Implemented capabilities

Version `1.0.0` includes:

- deterministic authentication-risk evaluation;
- deterministic transaction-risk evaluation;
- explainable rule results;
- risk scores from `0` to `100`;
- threshold-based decisions;
- PostgreSQL-backed audit persistence;
- audit retrieval by evaluation identifier;
- Flyway database migrations;
- Docker Compose local execution;
- automated domain, application, web, and PostgreSQL integration tests;
- a reproducible synthetic benchmark;
- security architecture documentation;
- a STRIDE-based threat model.

## Current decision behavior

The fictional demonstration thresholds are:

| Score | Decision |
|---:|---|
| `0–39` | `ALLOW` |
| `40–69` | `REVIEW` |
| `70–100` | `DENY` |

Under the current version 1 rules:

- authentication scores can reach a maximum of `60`;
- transaction scores can reach a maximum of `65`;
- `ALLOW` and `REVIEW` are reachable;
- `DENY` is not reachable.

This limitation is documented transparently. The benchmark does not alter rules or thresholds to manufacture a `DENY` result.

## Explainability

Each evaluation returns:

- event identifier;
- total risk score;
- final decision;
- complete ordered rule results;
- rule code;
- rule name;
- triggered status;
- score impact;
- human-readable explanation;
- rule version.

Explainability shows why the deterministic engine produced an outcome. It does not establish predictive accuracy or real-world fraud-detection effectiveness.

## Auditability

Completed authentication and transaction evaluations are stored as audit records in PostgreSQL.

The audit model preserves:

- generated evaluation identifier;
- original event identifier;
- evaluation type;
- evaluation timestamp;
- risk score;
- final decision;
- ordered rule results.

Audit records can be retrieved through:

```text
GET /api/v1/audits/{evaluationId}
```

Version 1 does not provide cryptographically immutable storage, authenticated caller attribution, production retention, backup, or recovery controls.

## Architecture

The backend is a modular monolith using a lightweight hexagonal architecture.

- **Domain:** events, rules, scores, decisions, explanations, and policies.
- **Application:** commands, use cases, orchestration, and ports.
- **Infrastructure:** REST APIs, PostgreSQL adapters, configuration, migrations, and runtime integration.
- **Benchmark:** synthetic scenarios, endpoint execution, validation, and reporting.

The domain and application layers remain independent from HTTP, SQL, PostgreSQL, Docker Compose, and benchmark file formats.

See:

- [Security Architecture](docs/security/architecture.md)
- [STRIDE Threat Model](docs/security/threat-model.md)

## Technology stack

### Backend

- Java 17
- Spring Boot 4.1.0
- Spring Web MVC
- Spring JDBC
- PostgreSQL 16
- Flyway
- JUnit
- Testcontainers
- Maven Wrapper

### Runtime and verification

- Docker Compose
- Python 3 benchmark scripts using the standard library
- GitHub Issues and pull requests
- Semantic versioning
- GitHub Releases

## REST endpoints

### Health

```text
GET /actuator/health
```

### Authentication evaluation

```text
POST /api/v1/evaluations/authentication
```

Representative synthetic request:

```json
{
  "eventId": "SYNTHETIC-AUTH-001",
  "occurredAt": "2026-01-15T10:00:00Z",
  "actorReference": "SYNTHETIC-ACTOR-001",
  "channel": "WEB",
  "newDevice": true,
  "failedAttempts": 3
}
```

Expected high-level outcome:

```json
{
  "eventId": "SYNTHETIC-AUTH-001",
  "riskScore": 60,
  "decision": "REVIEW"
}
```

The complete response also contains all rule results.

### Transaction evaluation

```text
POST /api/v1/evaluations/transactions
```

Representative synthetic request:

```json
{
  "eventId": "SYNTHETIC-TX-001",
  "occurredAt": "2026-01-15T10:05:00Z",
  "actorReference": "SYNTHETIC-ACTOR-002",
  "transactionType": "TRANSFER",
  "amount": 1250.00,
  "currency": "USD",
  "destinationReference": "SYNTHETIC-DESTINATION-001",
  "newBeneficiary": true,
  "recentTransactionCount": 6
}
```

Expected high-level outcome:

```json
{
  "eventId": "SYNTHETIC-TX-001",
  "riskScore": 65,
  "decision": "REVIEW"
}
```

The complete response also contains all rule results.

### Audit retrieval

```text
GET /api/v1/audits/{evaluationId}
```

See the [reproduction guide](docs/evidence/v1.0.0/reproduction.md) for a complete synthetic evaluation and audit retrieval sequence.

## Quick start

Validate and start the local runtime:

```bash
docker compose config --quiet

docker compose up   --build   --detach   --wait   --wait-timeout 180
```

Verify health:

```bash
curl   --fail   --silent   --show-error   http://localhost:8080/actuator/health

echo
```

Stop the runtime:

```bash
docker compose down
```

For complete verification from a clean checkout, use the [version 1.0.0 reproduction guide](docs/evidence/v1.0.0/reproduction.md).

## Synthetic benchmark

The benchmark exercises the existing public authentication and transaction REST endpoints.

It contains:

- 4 authentication scenarios;
- 4 transaction scenarios;
- all 8 currently possible version 1 rule combinations;
- 6 expected `ALLOW` decisions;
- 2 expected `REVIEW` decisions;
- deterministic functional results;
- separate environment-dependent timing results;
- automatic report generation and validation.

Run it with the local runtime available:

```bash
python3 benchmark/run_benchmark.py
python3 benchmark/generate_report.py
python3 benchmark/validate_benchmark.py
```

References:

- [Benchmark guide](benchmark/README.md)
- [Synthetic scenarios](benchmark/data/scenarios-v1.json)
- [Deterministic results](benchmark/results/benchmark-results-v1.json)
- [Benchmark report](benchmark/report.md)

The benchmark demonstrates deterministic scenario coverage. It does not measure predictive accuracy, false-positive rates, false-negative rates, or production performance.

## Tests

Run the complete backend test suite with Java 17:

```bash
cd backend
./mvnw clean test
```

Verified version `1.0.0` result:

```text
Tests run: 186, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Test coverage includes:

- domain rules and decision boundaries;
- application services and ports;
- request validation and structured errors;
- authentication and transaction controllers;
- audit persistence and retrieval;
- PostgreSQL integration through Testcontainers.

## Evidence package

The repository-native evidence package is located at:

- [Version 1.0.0 evidence package](docs/evidence/v1.0.0/README.md)

It contains:

- [Executive summary](docs/evidence/v1.0.0/executive-summary.md)
- [Reproduction guide](docs/evidence/v1.0.0/reproduction.md)
- [Verification index](docs/evidence/v1.0.0/verification-index.md)

The verification index connects capabilities to implementation files, tests, issues, pull requests, commits, benchmark outputs, and security documentation.

## Security documentation

- [Security Architecture](docs/security/architecture.md)
- [STRIDE Threat Model](docs/security/threat-model.md)

These documents describe:

- protected assets;
- four trust boundaries;
- implemented controls;
- missing production controls;
- residual risks;
- future hardening recommendations;
- privacy and non-production limitations.

They do not claim regulatory compliance, production security, or independent penetration-test approval.

## Synthetic data and confidentiality policy

This repository uses exclusively fictional and synthetic data created for this project.

It must not contain:

- real customer, employee, or user information;
- real account, card, transaction, device, or session identifiers;
- employer, client, vendor, or financial-institution information;
- credentials, tokens, private endpoints, keys, or certificates;
- production transactions;
- proprietary source code;
- proprietary fraud-detection rules;
- confidential operational information.

Any resemblance between the synthetic examples and real people, organizations, systems, or transactions is unintended.

## Known version 1 limitations

Version `1.0.0` does not implement:

- API authentication or authorization;
- idempotent or replay-resistant event processing;
- rate limiting or WAF protection;
- centralized secrets management;
- production encryption enforcement;
- centralized monitoring or SIEM;
- backup or disaster recovery;
- immutable audit storage;
- production supply-chain attestation;
- a frontend.

The project does not claim:

- production readiness;
- regulatory compliance;
- predictive fraud-detection accuracy;
- real-world fraud-prevention effectiveness;
- prevented financial losses;
- adoption by any employer, client, vendor, or financial institution;
- production performance guarantees;
- national-scale or commercial impact.

## Future work

Potential future versions may explore:

- authenticated and authorized API access;
- replay protection and idempotency;
- operational monitoring;
- stronger secrets and configuration management;
- additional synthetic risk signals;
- a separate review interface;
- deployment automation.

Future work must preserve the synthetic-data policy and must not be described as implemented until it is verifiable in the repository.

## License

This project is licensed under the [Apache License 2.0](LICENSE).
