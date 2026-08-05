# Security Architecture

## Document status

This document describes the security-relevant architecture implemented in version 1 of the Fraud Risk Decision Engine.

The project is a non-production portfolio implementation. It uses fictional and synthetic data only and does not claim production readiness, regulatory compliance, real-world fraud-prevention effectiveness, or financial impact.

Controls described as implemented are limited to behavior that can be verified in the repository. Missing controls are stated explicitly rather than implied.

## System context

The system exposes public REST endpoints for:

- authentication-risk evaluation;
- transaction-risk evaluation;
- audit-record retrieval;
- application health.

A local Docker Compose environment runs:

- the Spring Boot backend;
- PostgreSQL 16;
- a named PostgreSQL data volume;
- a private Compose network.

The benchmark runner is an external local client. It sends synthetic scenarios through the same public evaluation endpoints used by any other API caller.

```mermaid
flowchart LR
    subgraph External["Untrusted external environment"]
        Caller["API caller"]
        Benchmark["Synthetic benchmark runner"]
        Repo["Git repository"]
        RuntimeConfig["Local runtime configuration"]
    end

    subgraph Runtime["Local Docker Compose runtime"]
        Backend["Spring Boot backend<br/>REST, application services, domain rules"]
        Database[("PostgreSQL 16<br/>audit records")]
        Volume[("Named database volume")]
    end

    Caller -->|"HTTP requests"| Backend
    Benchmark -->|"HTTP synthetic evaluations"| Backend
    Backend -->|"JDBC"| Database
    Database --> Volume
    Repo -->|"source, migrations, benchmark data"| Backend
    RuntimeConfig -->|"environment variables"| Backend

    TB1["Trust boundary 1:<br/>external caller to backend"]
    TB2["Trust boundary 2:<br/>backend to PostgreSQL"]
    TB3["Trust boundary 3:<br/>configuration to application"]
    TB4["Trust boundary 4:<br/>repository to local runtime"]

    TB1 -.-> Backend
    TB2 -.-> Database
    TB3 -.-> RuntimeConfig
    TB4 -.-> Repo
```

## Architectural style

The backend is a modular monolith organized using a lightweight hexagonal architecture.

| Layer | Current responsibility | Security relevance |
|---|---|---|
| Domain | Events, risk rules, scores, decisions, explanations, and decision policies | Keeps decision logic deterministic and independent from HTTP, persistence, Docker, and benchmark formats |
| Application | Input ports, output ports, commands, orchestration, evaluation services, and audit use cases | Coordinates evaluation and persistence without exposing infrastructure details to the domain |
| Infrastructure | REST controllers, request/response models, configuration, PostgreSQL adapters, migrations, and exception handling | Handles untrusted input, transport mapping, persistence, and runtime integration |
| Benchmark | Synthetic dataset, REST runner, deterministic results, timing output, validation, and report generation | Provides reproducible evidence without duplicating domain risk logic |

## Implemented endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/v1/evaluations/authentication` | Evaluate a synthetic authentication event |
| `POST` | `/api/v1/evaluations/transactions` | Evaluate a synthetic transaction event |
| `GET` | `/api/v1/audits/{evaluationId}` | Retrieve a persisted audit record |
| `GET` | `/actuator/health` | Report application health |

These endpoints are reachable without an implemented authentication or authorization control in version 1. They must therefore be treated as public and untrusted interfaces in the threat model.

## Authentication evaluation flow

```mermaid
sequenceDiagram
    autonumber
    actor Caller as Untrusted API caller
    participant Controller as Authentication REST controller
    participant Service as Authentication evaluation service
    participant Domain as Domain evaluator and rules
    participant Audit as Audit output port
    participant DB as PostgreSQL

    Caller->>Controller: POST /api/v1/evaluations/authentication
    Controller->>Controller: Validate and map request
    Controller->>Service: EvaluateAuthenticationRiskCommand
    Service->>Domain: Evaluate synthetic event
    Domain->>Domain: Apply deterministic rules
    Domain-->>Service: Score, decision, rule results
    Service->>Audit: Persist audit record
    Audit->>DB: Insert evaluation and rule details
    DB-->>Audit: Persistence result
    Service-->>Controller: AuthenticationRiskEvaluation
    Controller-->>Caller: Score, decision, explanations
```

### Security-relevant behavior

1. The REST boundary receives untrusted JSON.
2. Jakarta Bean Validation is applied before command creation.
3. The controller maps transport data into an application command.
4. The application service delegates risk calculation to the domain.
5. Domain rules produce deterministic score impacts and explanations.
6. The resulting evaluation is converted into an audit record.
7. The audit output port isolates application logic from PostgreSQL.
8. The response exposes the decision and triggered-rule information.

## Transaction evaluation flow

The transaction flow follows the same architectural boundaries:

1. `POST /api/v1/evaluations/transactions` receives an untrusted synthetic request.
2. Request validation occurs at the REST boundary.
3. The controller creates an application command.
4. The application service invokes the transaction domain evaluator.
5. Deterministic transaction rules calculate score impacts.
6. The decision policy maps the total score to a decision.
7. Explainable rule results are returned.
8. An audit record is persisted when audit persistence is enabled.

Version 1 transaction inputs include synthetic event identifiers, actor references, transaction type, amount, currency, destination reference, new-beneficiary status, and recent transaction count.

## Audit persistence and retrieval flow

```mermaid
flowchart LR
    Evaluation["Completed risk evaluation"]
    Factory["Audit factory"]
    OutputPort["Audit output port"]
    Adapter["PostgreSQL audit adapter"]
    Migration["Flyway-managed schema"]
    DB[("PostgreSQL")]
    Retrieval["GET /api/v1/audits/{evaluationId}"]
    FindUseCase["Audit lookup use case"]

    Evaluation --> Factory
    Factory --> OutputPort
    OutputPort --> Adapter
    Migration --> DB
    Adapter --> DB
    Retrieval --> FindUseCase
    FindUseCase --> OutputPort
    OutputPort --> Adapter
```

### Auditability

Auditability means that a completed evaluation can be traced through a persisted record containing evaluation and rule-result information.

Current auditability controls include:

- persisted evaluation records;
- persisted triggered-rule details;
- Flyway database migration;
- lookup by evaluation identifier;
- unit and integration tests;
- PostgreSQL integration tests using Testcontainers.

Current limitations include:

- no authenticated caller identity;
- no cryptographic signing of audit records;
- no append-only or immutable storage guarantee;
- no retention policy;
- no backup or recovery control;
- no centralized monitoring or alerting.

## Explainability

Explainability is separate from auditability.

Explainability is produced by the domain evaluation result and includes:

- total risk score;
- resulting decision;
- rule code;
- rule name;
- triggered status;
- score impact;
- human-readable explanation;
- rule version.

This allows a reviewer to understand why a deterministic decision was produced. It does not prove that the rules are statistically accurate or effective against real fraud.

## Benchmark execution flow

```mermaid
sequenceDiagram
    autonumber
    participant Dataset as Versioned synthetic dataset
    participant Runner as Python benchmark runner
    participant API as Public REST endpoints
    participant Engine as Existing application and domain logic
    participant Results as Benchmark outputs

    Runner->>Dataset: Read 8 synthetic scenarios
    Runner->>API: Check application health
    loop Each scenario
        Runner->>API: Submit authentication or transaction request
        API->>Engine: Execute normal evaluation flow
        Engine-->>API: Actual score, decision, rules
        API-->>Runner: REST response
        Runner->>Runner: Compare actual and expected behavior
    end
    Runner->>Results: Write deterministic functional JSON
    Runner->>Results: Write environment-dependent timing JSON
    Runner->>Results: Generate and validate Markdown report
```

The benchmark does not calculate risk scores or bypass domain logic. Its deterministic output is separated from environment-dependent timing output.

## Trust boundaries

### Boundary 1: External caller to backend

Data crossing this boundary is untrusted.

Current controls:

- typed request models;
- Jakarta Bean Validation;
- controller-to-command mapping;
- deterministic domain rules;
- structured responses and error handling;
- automated controller and integration tests.

Current gaps:

- no authentication;
- no authorization;
- no rate limiting;
- no request-size policy documented at the application level;
- no WAF;
- no caller identity for non-repudiation;
- no abuse detection.

### Boundary 2: Backend to PostgreSQL

The backend sends audit data over JDBC to PostgreSQL inside the local Compose network.

Current controls:

- database access through an output port and adapter;
- Flyway-managed schema;
- environment-based datasource configuration;
- PostgreSQL health check;
- backend startup dependency on database health;
- PostgreSQL integration tests;
- named volume for local persistence.

Current gaps:

- local default credentials are available for development convenience;
- no production secrets manager;
- no documented TLS configuration between backend and database;
- no database role-separation model;
- no backup, recovery, or retention policy;
- no tamper-evident audit storage.

### Boundary 3: Runtime configuration to application code

Configuration enters the backend through environment variables and Spring configuration.

Current controls:

- configuration is separated from domain code;
- datasource values can be overridden through environment variables;
- audit persistence is explicitly enabled in Compose;
- local corporate certificate material, where needed, is kept outside the repository.

Current gaps:

- no secrets manager;
- no credential rotation;
- no centralized configuration governance;
- no automated secret scanning documented as a repository control;
- no production key or certificate lifecycle.

### Boundary 4: Repository to local runtime

Source code, migrations, Docker build instructions, benchmark data, and documentation move from the repository into the local runtime.

Current controls:

- synthetic-data-only policy;
- version-controlled migrations;
- reproducible Docker Compose instructions;
- automated tests;
- deterministic benchmark validation;
- explicit non-production disclaimer;
- local-only files excluded from version control where applicable.

Current gaps:

- no signed release or artifact-attestation process documented;
- no software bill of materials;
- no container-image signature verification;
- no dependency vulnerability gate;
- no protected production delivery environment.

## Protected assets

| Asset | Required security properties |
|---|---|
| Incoming synthetic event data | Integrity, validity, bounded structure |
| Risk score and decision | Integrity, deterministic calculation, traceability |
| Rule explanations | Integrity, consistency with the decision, version traceability |
| Audit records | Integrity, availability, retrievability |
| Rule and threshold definitions | Integrity, controlled change, reviewability |
| Database credentials and runtime configuration | Confidentiality, integrity |
| Evaluation and audit endpoints | Availability, predictable failure behavior |
| Database schema and migrations | Integrity, ordered evolution |
| Benchmark dataset and deterministic results | Integrity, reproducibility, version traceability |
| Repository contents | Confidentiality of excluded information and integrity of committed evidence |

## Current verified controls

The following controls are implemented in version 1:

- separation of domain, application, and infrastructure concerns;
- request validation at REST evaluation endpoints;
- deterministic authentication and transaction decision policies;
- explainable rule results;
- persisted audit records;
- audit retrieval by evaluation identifier;
- Flyway database migrations;
- automated unit, controller, application, and integration tests;
- PostgreSQL integration testing with Testcontainers;
- Docker health checks and dependency ordering;
- synthetic-data-only repository policy;
- reproducible benchmark dataset and outputs;
- explicit limitations and non-production disclaimers.

## Controls not implemented in version 1

The repository does not currently demonstrate:

- API authentication;
- API authorization;
- transport-encryption enforcement;
- database TLS enforcement;
- rate limiting;
- WAF protection;
- centralized secrets management;
- centralized logging or SIEM integration;
- production monitoring and alerting;
- backup and disaster recovery;
- formal audit-retention controls;
- cryptographically immutable audit records;
- dependency or container-signing enforcement;
- regulatory certification or compliance controls.

These omissions are documented as security gaps and are not presented as implemented features.

## External and runtime dependencies

The local implementation depends on:

- Java 17;
- Spring Boot;
- Maven;
- PostgreSQL 16;
- Flyway;
- Docker and Docker Compose;
- Python 3 for benchmark scripts;
- Testcontainers for PostgreSQL integration tests.

These dependencies create software-supply-chain and availability considerations that are analyzed in the threat model.

## Privacy and data policy

The repository and benchmark use exclusively fictional and synthetic data created for this project.

They must not contain:

- real customer, employee, or user information;
- real account, card, transaction, device, or session identifiers;
- employer, client, or vendor information;
- production transactions;
- credentials, private endpoints, keys, or certificates;
- proprietary source code;
- proprietary fraud-detection rules;
- confidential operational details.

A production implementation would require additional privacy, access-control, encryption, retention, monitoring, legal, compliance, and governance measures.

## Relationship to the threat model

The companion threat model maps relevant STRIDE threats to:

- affected assets and components;
- likely impact;
- current mitigations;
- residual risk;
- recommended future mitigation;
- implementation status.

See [`threat-model.md`](threat-model.md) once that document is added.

## Limitations

This architecture document:

- describes a local portfolio implementation;
- does not certify security;
- does not prove production readiness;
- does not claim regulatory compliance;
- does not evaluate real customer data;
- does not prove real-world fraud-prevention accuracy;
- does not estimate prevented losses or business impact;
- does not replace penetration testing or professional security review.
