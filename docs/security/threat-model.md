# Threat Model

## Document status

This document provides a lightweight STRIDE-based threat model for version 1 of the Fraud Risk Decision Engine.

It is limited to the architecture and controls that are currently implemented in the repository. It does not imply production readiness, regulatory compliance, penetration-test coverage, or real-world fraud-prevention effectiveness.

The companion architecture document is [`architecture.md`](architecture.md).

## Scope

The threat model covers:

- authentication-risk evaluation;
- transaction-risk evaluation;
- audit persistence and retrieval;
- PostgreSQL-backed local runtime;
- Docker Compose execution;
- runtime configuration;
- repository contents;
- benchmark dataset, runner, results, and report;
- third-party dependencies and container images.

## System assumptions

The current version 1 implementation assumes:

- all data is fictional and synthetic;
- API callers are untrusted;
- the evaluation and audit endpoints are not protected by authentication or authorization;
- the application is executed locally through Docker Compose;
- PostgreSQL is reachable by the backend through the local Compose network;
- local development credentials are not production credentials;
- benchmark results demonstrate deterministic scenario behavior only;
- no real customer, account, transaction, credential, employer, client, vendor, or proprietary data is processed.

## Security objectives

The primary security objectives are:

1. preserve the integrity of incoming synthetic event data;
2. preserve the integrity and traceability of risk scores and decisions;
3. keep triggered-rule explanations consistent with the decision;
4. preserve the integrity and availability of audit records;
5. prevent confidential configuration or excluded information from entering the repository;
6. preserve the reproducibility and integrity of benchmark evidence;
7. document missing controls transparently.

## STRIDE categories

| Category | Meaning in this project |
|---|---|
| Spoofing | Pretending to be a trusted API caller, operator, repository contributor, or database client |
| Tampering | Modifying requests, rules, thresholds, configuration, audit data, benchmark inputs, or outputs |
| Repudiation | Denying that an evaluation, configuration change, or repository change occurred |
| Information disclosure | Exposing synthetic identifiers, configuration, credentials, logs, or excluded confidential information |
| Denial of service | Exhausting backend, database, container, or local machine resources |
| Elevation of privilege | Gaining access beyond the intended local application or database role |

## Threat analysis

### T01 — Unauthenticated or spoofed API caller

| Field | Detail |
|---|---|
| STRIDE category | Spoofing |
| Affected assets/components | Evaluation endpoints, audit endpoint, service availability |
| Threat | Any network client that can reach the backend can submit evaluations or request audit records because version 1 has no caller authentication |
| Likely impact | Unauthorized use, enumeration attempts, resource consumption, inability to attribute requests |
| Current mitigation | Typed request models, request validation, deterministic processing, local-only portfolio intent |
| Residual risk or gap | The system cannot identify or trust the caller |
| Recommended future mitigation | Add authenticated identities, authorization policies, least-privilege roles, and protected audit access |
| Status | `Not implemented` |

### T02 — Malformed or manipulated request payload

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | REST controllers, application commands, domain evaluation |
| Threat | A caller submits missing, malformed, out-of-range, or deliberately manipulated fields |
| Likely impact | Incorrect evaluation attempts, unexpected errors, excessive processing, inconsistent audit records |
| Current mitigation | Jakarta Bean Validation, typed request records, controller-to-command mapping, domain value validation, automated controller and integration tests |
| Residual risk or gap | Application-level maximum request size and abuse limits are not documented or enforced as project controls |
| Recommended future mitigation | Define explicit payload-size limits, reject unknown or excessive structures, add negative security tests and gateway-level request policies |
| Status | `Partially implemented` |

### T03 — Oversized request or parser resource exhaustion

| Field | Detail |
|---|---|
| STRIDE category | Denial of service |
| Affected assets/components | HTTP server, JSON parser, backend memory and CPU |
| Threat | A caller sends oversized or repeated request bodies intended to consume resources |
| Likely impact | Slow responses, memory pressure, service interruption |
| Current mitigation | Typed endpoints and framework defaults |
| Residual risk or gap | No explicit rate limit, body-size control, gateway, WAF, or abuse monitoring is implemented |
| Recommended future mitigation | Enforce request-size limits, rate limiting, connection limits, timeouts, and upstream protection |
| Status | `Not implemented` |

### T04 — Replay or repeated event submission

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | Evaluation services, audit persistence, benchmark scenarios |
| Threat | The same event is submitted repeatedly, intentionally or accidentally |
| Likely impact | Duplicate processing, duplicate audit evidence, misleading operational counts, unnecessary resource use |
| Current mitigation | Event identifiers are present and traceable in evaluation data |
| Residual risk or gap | Version 1 does not enforce idempotent processing or reject duplicate event identifiers |
| Recommended future mitigation | Add an idempotency policy, uniqueness constraint or event-state store, replay window, and explicit duplicate response behavior |
| Status | `Not implemented` |

### T05 — Tampering with risk rules or thresholds

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | Domain rules, decision policy, benchmark expectations |
| Threat | A contributor changes score impacts, rule conditions, or thresholds without appropriate review |
| Likely impact | Incorrect decisions, misleading explanations, invalid benchmark evidence |
| Current mitigation | Rules are version-controlled, deterministic, separated in the domain layer, covered by unit tests, and exercised by the benchmark |
| Residual risk or gap | Repository branch protection, mandatory review, signed commits, and release attestation are not documented as project controls |
| Recommended future mitigation | Require protected branches, pull-request review, CODEOWNERS, signed releases, change rationale, and automated regression gates |
| Status | `Partially implemented` |

### T06 — Tampering with runtime configuration

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | Datasource configuration, audit-persistence setting, Docker Compose runtime |
| Threat | An operator or local process changes environment variables or Compose configuration |
| Likely impact | Database redirection, disabled audit persistence, failed startup, altered runtime behavior |
| Current mitigation | Configuration is separated from domain code, environment-driven, and reviewable in Compose |
| Residual risk or gap | No configuration signing, centralized governance, secret manager, or runtime policy enforcement |
| Recommended future mitigation | Use managed configuration, immutable deployment definitions, policy validation, secrets management, and audited changes |
| Status | `Partially implemented` |

### T07 — Unauthorized database access

| Field | Detail |
|---|---|
| STRIDE category | Elevation of privilege |
| Affected assets/components | PostgreSQL, audit records, database credentials |
| Threat | A user or process obtains database access beyond the backend's intended role |
| Likely impact | Reading, modifying, or deleting audit records and schema objects |
| Current mitigation | PostgreSQL runs inside the Compose network, credentials are provided through environment variables, and access is mediated by an application adapter |
| Residual risk or gap | Local default credentials exist, no role separation is documented, and no production-grade access controls are implemented |
| Recommended future mitigation | Use unique secrets, restricted database roles, network policy, credential rotation, and audited administrative access |
| Status | `Partially implemented` |

### T08 — Tampering with persisted audit records

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | Audit tables, evaluation and rule-result records |
| Threat | A privileged database user or compromised process modifies or deletes persisted evidence |
| Likely impact | Loss of traceability, false explanations, inability to reconstruct decisions |
| Current mitigation | Audit records are persisted through a dedicated port and adapter, schema changes are managed by Flyway, and persistence is integration-tested |
| Residual risk or gap | Audit storage is not append-only, cryptographically signed, immutable, or externally replicated |
| Recommended future mitigation | Add append-only controls, integrity hashes, restricted update/delete permissions, immutable retention, and independent archival |
| Status | `Partially implemented` |

### T09 — Audit-record repudiation

| Field | Detail |
|---|---|
| STRIDE category | Repudiation |
| Affected assets/components | Evaluation endpoints, audit retrieval, audit records |
| Threat | A caller denies submitting an event, or an operator denies changing configuration or data |
| Likely impact | Weak accountability and limited forensic value |
| Current mitigation | Evaluation identifiers, event identifiers, timestamps, scores, decisions, and rule results are recorded |
| Residual risk or gap | No authenticated caller identity, request signature, operator identity, or tamper-evident log exists |
| Recommended future mitigation | Record authenticated principal, correlation identifiers, signed requests where appropriate, immutable operational logs, and audited administrative actions |
| Status | `Partially implemented` |

### T10 — Sensitive information disclosure through responses or logs

| Field | Detail |
|---|---|
| STRIDE category | Information disclosure |
| Affected assets/components | REST responses, error handling, application logs |
| Threat | Responses or logs reveal configuration, stack traces, internal details, identifiers, or excluded confidential data |
| Likely impact | Information leakage that assists further attacks or violates the project's data policy |
| Current mitigation | Synthetic-data-only policy, structured response models, non-production scope |
| Residual risk or gap | No centralized redaction policy, log-classification standard, or automated log-content control is documented |
| Recommended future mitigation | Add secure error mapping, log redaction, sensitive-field classification, production log levels, and disclosure-focused tests |
| Status | `Partially implemented` |

### T11 — Credentials, keys, certificates, or confidential data committed to the repository

| Field | Detail |
|---|---|
| STRIDE category | Information disclosure |
| Affected assets/components | Git history, repository contents, local runtime configuration |
| Threat | A contributor accidentally commits credentials, private endpoints, certificates, customer data, or proprietary information |
| Likely impact | Long-lived disclosure through Git history and public repository access |
| Current mitigation | Explicit synthetic-data and confidentiality policy, ignored local override files, sensitive-content checks used during benchmark validation |
| Residual risk or gap | No repository-wide secret-scanning workflow is documented as an implemented control |
| Recommended future mitigation | Enable platform secret scanning, pre-commit checks, push protection, contributor guidance, and incident-response procedures |
| Status | `Partially implemented` |

### T12 — Denial of service against PostgreSQL

| Field | Detail |
|---|---|
| STRIDE category | Denial of service |
| Affected assets/components | PostgreSQL, audit persistence, evaluation latency |
| Threat | Excessive evaluations, expensive queries, connection exhaustion, or storage exhaustion make the database unavailable |
| Likely impact | Failed audit writes, failed lookups, degraded evaluation service |
| Current mitigation | PostgreSQL health check, backend startup dependency on database health, local named volume, integration tests |
| Residual risk or gap | No connection-capacity policy, query monitoring, storage alerting, backup, failover, or recovery objective |
| Recommended future mitigation | Add bounded connection pools, query and storage monitoring, quotas, backup, restore testing, and high-availability planning |
| Status | `Not implemented` |

### T13 — Backend service denial of service

| Field | Detail |
|---|---|
| STRIDE category | Denial of service |
| Affected assets/components | Spring Boot backend, evaluation and audit endpoints |
| Threat | High request volume, repeated invalid requests, or resource exhaustion makes the backend unavailable |
| Likely impact | Evaluation and audit retrieval outage |
| Current mitigation | Backend health check and deterministic bounded rule execution for normal requests |
| Residual risk or gap | No autoscaling, load shedding, circuit breaker, rate limiting, capacity test, or production monitoring |
| Recommended future mitigation | Add capacity limits, rate limiting, timeouts, load shedding, metrics, alerting, and controlled performance testing |
| Status | `Not implemented` |

### T14 — Dependency or software-supply-chain compromise

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | Maven dependencies, base images, Python runtime, Testcontainers images |
| Threat | A compromised or vulnerable dependency or container image affects build or runtime integrity |
| Likely impact | Malicious code execution, vulnerable runtime, falsified build or benchmark results |
| Current mitigation | Version-controlled build files, reproducible local build instructions, automated tests |
| Residual risk or gap | No dependency vulnerability gate, SBOM, artifact signing, image signature verification, or provenance attestation is documented |
| Recommended future mitigation | Add dependency review, vulnerability scanning, SBOM generation, pinned digests, signed artifacts, and provenance verification |
| Status | `Not implemented` |

### T15 — Tampering with benchmark dataset or expected results

| Field | Detail |
|---|---|
| STRIDE category | Tampering |
| Affected assets/components | Synthetic scenarios, deterministic results, report |
| Threat | A contributor modifies scenarios or expected outcomes to make the engine appear stronger or to conceal regressions |
| Likely impact | Misleading evidence, invalid coverage claims, loss of reviewer trust |
| Current mitigation | Dataset and outputs are version-controlled, runner calls public REST endpoints, actual results are compared with expectations, validation checks scenario count and combinations, deterministic reruns are compared |
| Residual risk or gap | A coordinated source-and-expectation change could still pass unless independently reviewed |
| Recommended future mitigation | Require review of dataset changes, preserve versioned historical results, sign releases, and publish change rationale |
| Status | `Partially implemented` |

### T16 — Benchmark timing misrepresented as production performance

| Field | Detail |
|---|---|
| STRIDE category | Repudiation |
| Affected assets/components | Timing output, Markdown benchmark report, project evidence |
| Threat | Environment-dependent local timing is presented as a production performance guarantee |
| Likely impact | Misleading technical claims and loss of evidence credibility |
| Current mitigation | Functional and timing outputs are separated, timing notice is explicit, report states that values depend on the local environment |
| Residual risk or gap | Readers may still interpret snapshots without full context |
| Recommended future mitigation | Preserve disclaimers in publications, record environment metadata, and use a separate controlled performance methodology for any future performance claim |
| Status | `Implemented` |

### T17 — Loss of audit data

| Field | Detail |
|---|---|
| STRIDE category | Denial of service |
| Affected assets/components | Named PostgreSQL volume, audit records |
| Threat | Volume deletion, disk failure, accidental cleanup, or schema damage destroys audit records |
| Likely impact | Permanent loss of traceability and benchmark-created audit evidence |
| Current mitigation | Named volume preserves data across normal `docker compose down` operations |
| Residual risk or gap | No backup, restore, replication, recovery objective, or retention policy |
| Recommended future mitigation | Add automated backup, tested restore, retention policy, integrity verification, and recovery objectives |
| Status | `Not implemented` |

### T18 — Uncontrolled audit-record retention

| Field | Detail |
|---|---|
| STRIDE category | Information disclosure |
| Affected assets/components | PostgreSQL audit tables and volume |
| Threat | Records are retained indefinitely without policy or deletion controls |
| Likely impact | Unnecessary data accumulation and increased exposure in a production-like adaptation |
| Current mitigation | Current repository uses synthetic data only |
| Residual risk or gap | No retention period, archival policy, or deletion workflow |
| Recommended future mitigation | Define data classification, retention schedule, archival rules, and verified deletion procedures before processing real data |
| Status | `Out of scope for version 1` |

### T19 — Missing monitoring and incident detection

| Field | Detail |
|---|---|
| STRIDE category | Repudiation |
| Affected assets/components | Backend, PostgreSQL, configuration, repository evidence |
| Threat | Abuse, tampering, failures, and suspicious behavior occur without detection |
| Likely impact | Delayed response, incomplete investigation, unnoticed service degradation |
| Current mitigation | Local logs, health endpoint, automated tests |
| Residual risk or gap | No centralized metrics, alerting, SIEM, audit monitoring, or incident-response workflow |
| Recommended future mitigation | Add structured security logging, metrics, alerts, dashboards, escalation paths, and incident-response procedures |
| Status | `Not implemented` |

### T20 — Unauthorized or misleading audit retrieval

| Field | Detail |
|---|---|
| STRIDE category | Information disclosure |
| Affected assets/components | `GET /api/v1/audits/{evaluationId}`, persisted audit data |
| Threat | An unauthenticated caller guesses or obtains an evaluation identifier and retrieves its audit record |
| Likely impact | Disclosure of evaluation details and rule explanations |
| Current mitigation | Synthetic-only data and lookup by evaluation identifier |
| Residual risk or gap | No authorization policy, ownership check, or audit-access logging |
| Recommended future mitigation | Require authenticated access, apply least-privilege authorization, avoid predictable identifiers, and log audit retrieval |
| Status | `Not implemented` |

## Summary by status

| Status | Meaning |
|---|---|
| `Implemented` | A repository-verifiable control addresses the described threat for the current limited scope |
| `Partially implemented` | Some verifiable controls exist, but material gaps remain |
| `Not implemented` | No meaningful repository control currently addresses the threat |
| `Out of scope for version 1` | The control is intentionally excluded from this portfolio version and must not be implied |

The majority of threats remain partially mitigated or unmitigated because version 1 is a local portfolio implementation rather than a production banking platform.

## Current security-control strengths

Version 1 has useful engineering foundations:

- deterministic and testable domain decisions;
- clear separation of concerns;
- input validation;
- explainable rule results;
- persisted audit records;
- database migrations;
- automated unit and integration tests;
- PostgreSQL integration testing;
- Docker health checks;
- reproducible benchmark evidence;
- explicit synthetic-data and confidentiality policy;
- transparent documentation of missing controls.

These foundations improve reviewability and reduce ambiguity, but they do not substitute for production security controls.

## Priority future mitigations

A production-oriented roadmap should prioritize:

1. API authentication and least-privilege authorization;
2. idempotency and replay handling;
3. secure secrets and configuration management;
4. transport encryption and database access hardening;
5. rate limiting, request limits, and abuse protection;
6. tamper-evident audit storage and authenticated caller attribution;
7. centralized monitoring, alerting, and incident response;
8. backup, recovery, and retention controls;
9. dependency, container, and artifact supply-chain controls;
10. independent security testing and review.

## Privacy considerations

The current use of fictional and synthetic data reduces confidentiality and privacy impact, but it does not demonstrate that the architecture is suitable for real financial data.

Before processing real data, an implementation would require:

- data classification;
- lawful-purpose and minimization review;
- authenticated and authorized access;
- encryption requirements;
- retention and deletion controls;
- monitoring and breach-response procedures;
- privacy impact assessment;
- applicable legal and regulatory review.

## Explicit limitations

This threat model:

- is not a penetration test;
- is not a vulnerability scan;
- is not a compliance assessment;
- does not certify production security;
- does not validate cloud infrastructure;
- does not evaluate real customer or financial data;
- does not claim that all possible threats are identified;
- reflects only the current version 1 repository architecture;
- should be updated whenever architecture, endpoints, persistence, rules, or deployment assumptions change.
