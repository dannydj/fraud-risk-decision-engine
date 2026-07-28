# Fraud Risk Decision Engine Backend

Spring Boot backend for the Fraud Risk Decision Engine.

This module will expose APIs for evaluating synthetic authentication and transaction events using deterministic and explainable risk rules.

The current implementation contains only the initial Spring Boot application foundation.

## Requirements

- Java 17
- No system-wide Maven installation is required because the project includes the Maven Wrapper.

## Verify the Java Version

From the repository root or the `backend` directory:

    java -version

The active Java version must be Java 17.

On macOS, Java 17 can be activated temporarily in the current terminal with:

    export JAVA_HOME=$(/usr/libexec/java_home -v 17)
    export PATH="$JAVA_HOME/bin:$PATH"

## Run the Tests

From the `backend` directory:

    ./mvnw test

## Run the Application

From the `backend` directory:

    ./mvnw spring-boot:run

The application starts on:

    http://localhost:8080

## Health Check

While the application is running:

    curl -i http://localhost:8080/actuator/health

Expected response:

    {
      "status": "UP"
    }

## Current Scope

This backend currently includes:

- Spring Boot application bootstrap.
- Spring Web.
- Spring Boot Actuator.
- Bean Validation.
- Synthetic authentication and transaction event models.
- Explainable authentication and transaction risk rules.
- Risk-score calculation.
- Threshold-based decisions: `ALLOW`, `REVIEW`, and `DENY`.
- Authentication and transaction risk evaluation use cases.
- Versioned REST endpoints for authentication and transaction evaluations.
- Structured validation and malformed-request error responses.
- Unit, application, and Spring MVC integration tests.
- Flyway-managed PostgreSQL audit schema.
- JDBC audit persistence adapter.
- PostgreSQL integration tests with Testcontainers.
- Automatic audit recording for completed authentication and transaction evaluations.
- Versioned REST lookup for persisted audits by evaluation ID.
- Structured `AUDIT_NOT_FOUND` responses for unknown audit IDs.

The following capabilities are **not** implemented yet:

- Audit listing, search, filtering, sorting, and pagination.
- Idempotency storage.
- Configurable rules or decision thresholds.
- Fail-open and fail-closed behavior.
- Endpoint authentication or authorization.
- External fraud-provider integrations.
- Frontend integration.

## Data Policy

Only synthetic and fictional data may be used.

Do not add:

- real customer information;
- financial data;
- proprietary fraud rules;
- employer or client source code;
- confidential implementation details;
- private endpoints;
- credentials;
- secrets.

All examples in this repository must be independently created and safe for publication.

## Authentication risk evaluation endpoint

The backend exposes an HTTP endpoint for evaluating synthetic authentication
events through the configured risk rules.

### Start the backend

```bash
./mvnw spring-boot:run
```

### Evaluate an authentication event

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/evaluations/authentication \
  --header 'Content-Type: application/json' \
  --data '{
    "eventId": "synthetic-auth-event-006",
    "occurredAt": "2026-07-15T15:00:00Z",
    "actorReference": "synthetic-user-006",
    "channel": "MOBILE",
    "newDevice": true,
    "failedAttempts": 3
  }'
```

Example response:

```json
{
  "eventId": "synthetic-auth-event-006",
  "riskScore": 60,
  "decision": "REVIEW",
  "ruleResults": [
    {
      "ruleCode": "AUTH_NEW_DEVICE",
      "ruleName": "Authentication from a new device",
      "triggered": true,
      "scoreImpact": 25,
      "explanation": "The synthetic event indicates authentication from a new device",
      "ruleVersion": "1.0"
    },
    {
      "ruleCode": "AUTH_REPEATED_FAILURES",
      "ruleName": "Repeated failed authentication attempts",
      "triggered": true,
      "scoreImpact": 35,
      "explanation": "The synthetic event contains repeated failed authentication attempts",
      "ruleVersion": "1.0"
    }
  ]
}
```

All examples use fictional and synthetic data.

### Validation error response

Invalid requests return HTTP `400 Bad Request` with a structured error body.

Example request with an invalid event ID:

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/evaluations/authentication \
  --header 'Content-Type: application/json' \
  --data '{
    "eventId": "",
    "occurredAt": "2026-07-15T15:00:00Z",
    "actorReference": "synthetic-user-007",
    "channel": "WEB",
    "newDevice": false,
    "failedAttempts": 0
  }'
```

Example response:

```json
{
  "timestamp": "2026-07-15T21:30:00Z",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "path": "/api/v1/evaluations/authentication",
  "fieldErrors": [
    {
      "field": "eventId",
      "message": "Event ID must not be blank"
    }
  ]
}
```

The timestamp is generated when the error response is created. When multiple
fields are invalid, all field-level validation errors are returned in
alphabetical order by field name.

### Malformed request response

Requests that cannot be converted into an authentication risk request return
HTTP `400 Bad Request` with a structured error body.

This includes malformed JSON, invalid date formats, unsupported authentication
channels, incorrect value types, and missing request bodies.

Example request with an unsupported authentication channel:

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/evaluations/authentication \
  --header 'Content-Type: application/json' \
  --data '{
    "eventId": "synthetic-auth-event-012",
    "occurredAt": "2026-07-22T20:00:00Z",
    "actorReference": "synthetic-user-012",
    "channel": "DESKTOP",
    "newDevice": false,
    "failedAttempts": 0
  }'
```

Example response:

```json
{
  "timestamp": "2026-07-22T20:00:00Z",
  "status": 400,
  "error": "MALFORMED_REQUEST",
  "message": "Request body is missing or malformed",
  "path": "/api/v1/evaluations/authentication",
  "fieldErrors": []
}
```

Malformed request responses do not expose internal parser or conversion details.
The `fieldErrors` array is empty because field-level validation is not reached
when the request body cannot be converted into a Java object.

## Transaction risk evaluation endpoint

The backend exposes an HTTP endpoint for evaluating synthetic transaction
events through the configured transaction risk rules.

### Evaluate a transaction event

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/evaluations/transactions \
  --header 'Content-Type: application/json' \
  --data '{
    "eventId": "synthetic-transaction-007",
    "occurredAt": "2026-07-24T03:30:00Z",
    "actorReference": "synthetic-actor-007",
    "transactionType": "TRANSFER",
    "amount": 1500.00,
    "currency": "USD",
    "destinationReference": "synthetic-destination-007",
    "newBeneficiary": true,
    "recentTransactionCount": 5
  }'
```

Example response:

```json
{
  "eventId": "synthetic-transaction-007",
  "riskScore": 65,
  "decision": "REVIEW",
  "ruleResults": [
    {
      "ruleCode": "NEW_BENEFICIARY",
      "ruleName": "Transaction to a new beneficiary",
      "triggered": true,
      "scoreImpact": 30,
      "explanation": "The synthetic transaction targets a newly added beneficiary",
      "ruleVersion": "1.0"
    },
    {
      "ruleCode": "TRANSACTION_VELOCITY",
      "ruleName": "Elevated recent transaction activity",
      "triggered": true,
      "scoreImpact": 35,
      "explanation": "The synthetic transaction count meets or exceeds the velocity threshold",
      "ruleVersion": "1.0"
    }
  ]
}
```

The example activates both configured transaction rules:

- a transaction to a newly added beneficiary contributes `30` points;
- five or more recent transactions contribute `35` points;
- the combined score of `65` produces a `REVIEW` decision.

All examples use fictional and synthetic data.

### Transaction request validation

Transaction requests are validated before reaching the application use case.

The endpoint requires:

- a non-blank event ID;
- a valid occurrence timestamp;
- a non-blank actor reference;
- a supported transaction type;
- an amount greater than zero;
- a three-letter uppercase currency code;
- a non-blank destination reference;
- a recent transaction count greater than or equal to zero.

Invalid fields return HTTP `400 Bad Request` using the existing structured
validation-error format.

Example request with an invalid currency:

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/evaluations/transactions \
  --header 'Content-Type: application/json' \
  --data '{
    "eventId": "synthetic-transaction-010",
    "occurredAt": "2026-07-24T03:30:00Z",
    "actorReference": "synthetic-actor-010",
    "transactionType": "PAYMENT",
    "amount": 125.50,
    "currency": "usd",
    "destinationReference": "synthetic-destination-010",
    "newBeneficiary": false,
    "recentTransactionCount": 0
  }'
```

Example response:

```json
{
  "timestamp": "2026-07-24T03:31:00Z",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "path": "/api/v1/evaluations/transactions",
  "fieldErrors": [
    {
      "field": "currency",
      "message": "Currency must be a three-letter uppercase code"
    }
  ]
}
```

### Malformed transaction requests

Requests that cannot be converted into a transaction risk request return
HTTP `400 Bad Request` with the existing `MALFORMED_REQUEST` response.

This includes:

- malformed JSON;
- invalid date formats;
- unsupported transaction types;
- incorrect value types;
- missing request bodies.

Parser and conversion details are not exposed in the response.

## PostgreSQL audit persistence

The backend includes a PostgreSQL adapter for storing and retrieving complete
risk evaluation audit records through the application output ports.

The adapter persists:

- the evaluation ID;
- the evaluated event ID;
- the evaluation type;
- the evaluation timestamp;
- the risk score;
- the decision;
- the ordered and explainable rule results.

The domain and application layers remain independent of JDBC, Flyway, SQL, and
PostgreSQL.

### Start a local PostgreSQL instance

Docker can be used to start a local development database:

```bash
docker run --name fraud-risk-postgres \
  --detach \
  --publish 5432:5432 \
  --env POSTGRES_DB=fraud_risk \
  --env POSTGRES_USER=fraud_risk \
  --env POSTGRES_PASSWORD=fraud_risk \
  postgres:16-alpine
```

The example credentials are intended only for local development.

### Configure the backend

Set the datasource configuration before starting the application:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/fraud_risk
export SPRING_DATASOURCE_USERNAME=fraud_risk
export SPRING_DATASOURCE_PASSWORD=fraud_risk
export FRAUD_RISK_AUDIT_PERSISTENCE_ENABLED=true
```

Then start the backend:

```bash
./mvnw spring-boot:run
```

Do not commit production database credentials, connection strings, or secrets
to the repository.

### Flyway migrations

Flyway executes database migrations automatically during application startup.

The initial migration is:

```text
db/migration/V1__create_risk_evaluation_audit_tables.sql
```

It creates:

```text
risk_evaluation_audit
risk_evaluation_audit_rule_result
```

The rule-result table stores `rule_position`, allowing the adapter to restore
the rule results in their original evaluation order.

Flyway also maintains its own schema-history table. Existing migrations must not
be edited after release; future database changes should be introduced through
new versioned migration files.

### Transaction behavior

Saving an audit and its rule results occurs inside one database transaction.

```text
Insert audit header
        ↓
Insert ordered rule results
        ↓
Commit
```

When any child insertion fails, the complete operation is rolled back, so an
incomplete audit is not retained.

Duplicate evaluation IDs are rejected by the database primary key and do not
replace the original audit.

### PostgreSQL integration tests

The PostgreSQL adapter is tested with Testcontainers:

```bash
./mvnw clean test
```

Docker must be running when these tests execute.

The integration test:

- starts a temporary PostgreSQL container;
- applies the Flyway migration;
- saves and retrieves authentication and transaction audits;
- verifies rule-result ordering;
- verifies missing-record behavior;
- verifies duplicate-ID behavior;
- verifies transactional rollback.

The temporary container and its data are removed after the test execution.

### Automatic audit recording

Completed authentication and transaction evaluations are now converted into
durable audit records by their respective application services.

The application flow is:

```text
Authentication or transaction request
        ↓
Application service
        ↓
Domain risk evaluator
        ↓
Completed risk evaluation
        ↓
RiskEvaluationAuditFactory
        ↓
SaveRiskEvaluationAuditPort
        ↓
PostgreSQL audit adapter
```

For every successful evaluation, the audit record preserves:

- a unique evaluation ID;
- the original event ID;
- the evaluation type;
- the UTC evaluation timestamp;
- the final risk score;
- the decision;
- the complete ordered rule results.

Evaluation IDs are generated through `RiskEvaluationIdGenerator`. The default
Spring implementation uses UUID values.

Audit timestamps are obtained from an injectable `Clock`. The default Spring
configuration uses `Clock.systemUTC()`, while tests can provide a fixed clock
for deterministic assertions.

The authentication and transaction services return the original domain
evaluation unchanged after the audit has been saved.

### Failure behavior

Audit recording follows explicit failure semantics:

- domain validation or evaluation failures occur before audit creation, so no
  audit is saved;
- a successful domain evaluation invokes the save port exactly once;
- audit persistence failures are propagated to the caller;
- the service does not report an unaudited successful evaluation when the
  database write fails.

The current implementation performs the evaluation first and then saves the
audit. Coordinating both operations through messaging, an outbox pattern, or a
larger distributed transaction remains outside the current scope.

### Audit configuration

Audit persistence is enabled by default:

```properties
fraud-risk.audit.persistence.enabled=true
```

When persistence is enabled, Spring injects the PostgreSQL adapter through:

```text
SaveRiskEvaluationAuditPort
FindRiskEvaluationAuditPort
```

Tests or environments that intentionally do not require a database can disable
persistence:

```properties
fraud-risk.audit.persistence.enabled=false
```

When explicitly disabled, Spring provides a no-operation save port and a lookup
port that returns no records. This keeps web and application tests independent
of PostgreSQL while preserving the same application-service dependency
structure.

Disabling audit persistence should be an explicit testing or development
decision. Production environments should keep persistence enabled and provide
a valid PostgreSQL datasource.

### End-to-end audit integration tests

The application-level audit integration test uses Spring Boot, Flyway,
PostgreSQL, and Testcontainers together.

It verifies that:

- authentication evaluations are persisted through the complete application
  service flow;
- transaction evaluations are persisted through the complete application
  service flow;
- the correct evaluation type is stored;
- scores, decisions, event IDs, and ordered rule results are preserved;
- generated evaluation IDs are non-blank and unique;
- persisted audits can be retrieved through
  `FindRiskEvaluationAuditPort`;
- persisted audits can be retrieved through
  `GET /api/v1/audits/{evaluationId}`;
- missing evaluation IDs return structured HTTP `404` responses using
  `AUDIT_NOT_FOUND`;
- each completed evaluation creates exactly one audit record.

Run the complete test suite with Docker available:

```bash
./mvnw clean test
```

All integration-test identifiers, events, actors, destinations, and audit
records are fictional and synthetic.

## Risk evaluation audit lookup endpoint

The backend exposes a versioned endpoint for retrieving one persisted
authentication or transaction audit by its evaluation ID.

The endpoint depends on the application input port rather than directly on
JDBC, SQL, Flyway, or the PostgreSQL adapter.

### Retrieve a persisted audit

```bash
curl --request GET \
  --url http://localhost:8080/api/v1/audits/synthetic-evaluation-lookup-001
```

Example response:

```json
{
  "evaluationId": "synthetic-evaluation-lookup-001",
  "eventId": "synthetic-transaction-event-lookup-001",
  "evaluationType": "TRANSACTION",
  "evaluatedAt": "2026-07-27T06:15:00Z",
  "riskScore": 65,
  "decision": "REVIEW",
  "ruleResults": [
    {
      "ruleCode": "NEW_BENEFICIARY",
      "ruleName": "Transaction to a new beneficiary",
      "triggered": true,
      "scoreImpact": 30,
      "explanation": "The synthetic transaction targets a newly added beneficiary",
      "ruleVersion": "1.0"
    },
    {
      "ruleCode": "TRANSACTION_VELOCITY",
      "ruleName": "Elevated recent transaction activity",
      "triggered": true,
      "scoreImpact": 35,
      "explanation": "The synthetic transaction count meets or exceeds the velocity threshold",
      "ruleVersion": "1.0"
    }
  ]
}
```

The same response model is used for `AUTHENTICATION` and `TRANSACTION`
audits. Rule results remain in the order in which they were evaluated and
persisted.

The identifier above is illustrative and synthetic. The default application
configuration generates UUID evaluation IDs.

### Audit lookup flow

```text
GET /api/v1/audits/{evaluationId}
        ↓
RiskEvaluationAuditController
        ↓
FindRiskEvaluationAuditUseCase
        ↓
FindRiskEvaluationAuditService
        ↓
FindRiskEvaluationAuditPort
        ↓
PostgreSQL audit adapter
        ↓
RiskEvaluationAuditResponse
```

The application service validates the evaluation ID before invoking the
persistence port.

### Unknown evaluation IDs

When no persisted audit matches the requested evaluation ID, the endpoint
returns HTTP `404 Not Found` with the stable error code
`AUDIT_NOT_FOUND`.

```bash
curl --request GET \
  --url http://localhost:8080/api/v1/audits/synthetic-missing-evaluation-001
```

Example response:

```json
{
  "timestamp": "2026-07-2,
  "status": 404,
  "error": "AUDIT_NOT_FOUND",
  "message": "Risk evaluation audit not found for evaluation ID: synthetic-missing-evaluation-001",
  "path": "/api/v1/audits/synthetic-missing-evaluation-001",
  "fieldErrors": []
}
```

The response does not expose SQL statements, database details, stack traces, or
other infrastructure-specific information.

### Audit lookup tests

The audit lookup functionality is covered at multiple levels:

- application-service unit tests verify delegation, validation, and missing
  records;
- response and controller unit tests verify complete field mapping;
- Spring MVC tests verify authentication and transaction responses, rule-result
  ordering, and structured `404` errors;
- PostgreSQL end-to-end tests persist completed evaluations and retrieve them
  through the REST endpoint using the complete Spring application context.

Lookup by event ID, audit listing, search, filtering, sorting, and pagination
remain outside the current scope.

All request examples, evaluation IDs, event IDs, rule results, and audit records
are fictional and synthetic.
