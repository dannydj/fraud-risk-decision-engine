# Version 1.0.0 Reproduction Guide

## Purpose

This guide provides an end-to-end verification sequence for version `1.0.0` of the Fraud Risk Decision Engine from a clean local checkout.

It verifies:

- Docker Compose configuration;
- PostgreSQL and backend startup;
- application health;
- one synthetic authentication evaluation;
- one synthetic transaction evaluation;
- one persisted audit retrieval;
- all eight synthetic benchmark scenarios;
- deterministic benchmark results;
- benchmark report generation and validation;
- the complete backend test suite;
- clean runtime shutdown.

All examples use fictional and synthetic data only.

## Scope and limitations

This guide verifies deterministic software behavior within the local portfolio environment.

It does not verify:

- production readiness;
- regulatory compliance;
- predictive fraud-detection accuracy;
- real-world fraud-prevention effectiveness;
- production performance;
- cloud deployment;
- authentication or authorization;
- backup, recovery, monitoring, or other production controls.

## Prerequisites

Install:

- Git;
- Docker Desktop or another Docker environment with Docker Compose;
- Python 3.10 or newer;
- Java 17;
- curl.

The benchmark scripts use only the Python standard library.

The examples assume that local port `8080` is available.

## 1. Obtain a clean checkout

```bash
git clone \
  https://github.com/dannydj/fraud-risk-decision-engine.git

cd fraud-risk-decision-engine

git checkout v1.0.0
```

Verify the checked-out version:

```bash
git describe --tags --exact-match
git status --short --branch
```

Expected high-level result:

```text
v1.0.0
```

The working tree should be clean.

## 2. Validate Docker Compose configuration

```bash
docker compose config --quiet
```

Expected result:

- command exits successfully;
- no configuration error is printed.

## 3. Start PostgreSQL and the backend

```bash
docker compose up \
  --build \
  --detach \
  --wait \
  --wait-timeout 180
```

Inspect container state:

```bash
docker compose ps
```

Expected high-level result:

- PostgreSQL is healthy;
- the backend is healthy;
- the backend is available on local port `8080`.

## 4. Verify application health

```bash
curl \
  --fail \
  --silent \
  --show-error \
  http://localhost:8080/actuator/health

echo
```

Expected response:

```json
{
  "status": "UP"
}
```

Formatting may differ while the status remains `UP`.

## 5. Submit a synthetic authentication evaluation

Create a fictional request:

```bash
cat > /tmp/fraud-risk-auth-v1.json <<'EOF'
{
  "eventId": "EVIDENCE-V1-AUTH-001",
  "occurredAt": "2026-01-15T10:00:00Z",
  "actorReference": "SYNTHETIC-ACTOR-001",
  "channel": "WEB",
  "newDevice": true,
  "failedAttempts": 3
}
EOF
```

Submit it through the public REST endpoint:

```bash
curl \
  --fail \
  --silent \
  --show-error \
  --request POST \
  --header "Content-Type: application/json" \
  --data @/tmp/fraud-risk-auth-v1.json \
  http://localhost:8080/api/v1/evaluations/authentication \
  | tee /tmp/fraud-risk-auth-v1-response.json

echo
```

Pretty-print and validate the response:

```bash
python3 - <<'PY'
import json
from pathlib import Path

path = Path("/tmp/fraud-risk-auth-v1-response.json")
response = json.loads(path.read_text(encoding="utf-8"))

assert response["eventId"] == "EVIDENCE-V1-AUTH-001"
assert response["riskScore"] == 60
assert response["decision"] == "REVIEW"

triggered = sorted(
    result["ruleCode"]
    for result in response["ruleResults"]
    if result["triggered"]
)

assert triggered == [
    "AUTH_NEW_DEVICE",
    "AUTH_REPEATED_FAILURES",
]

print(json.dumps(response, indent=2, sort_keys=True))
print()
print("Authentication evaluation validated")
PY
```

Expected high-level result:

- risk score: `60`;
- decision: `REVIEW`;
- triggered rules:
  - `AUTH_NEW_DEVICE`;
  - `AUTH_REPEATED_FAILURES`.

## 6. Retrieve the persisted authentication audit

### Current version 1 identifier limitation

The evaluation response exposes the event identifier, score, decision, and rule results, but it does not expose the generated audit `evaluationId`.

For version `1.0.0`, retrieve the generated identifier from the local PostgreSQL audit table using the synthetic `eventId`, then use the public audit REST endpoint.

This is a documented version 1 limitation, not a production pattern.

Retrieve the audit identifier:

```bash
AUTH_EVALUATION_ID="$(
  docker compose exec -T postgres \
    psql \
      --username "${FRAUD_RISK_POSTGRES_USER:-fraud_risk}" \
      --dbname "${FRAUD_RISK_POSTGRES_DB:-fraud_risk}" \
      --tuples-only \
      --no-align \
      --command "
        SELECT evaluation_id
        FROM risk_evaluation_audit
        WHERE event_id = 'EVIDENCE-V1-AUTH-001'
        ORDER BY evaluated_at DESC
        LIMIT 1;
      "
)"

test -n "$AUTH_EVALUATION_ID"

echo "Synthetic audit evaluation ID resolved"
```

Do not treat this local generated identifier as a credential or a stable external business identifier.

Retrieve the audit through the public REST endpoint:

```bash
curl \
  --fail \
  --silent \
  --show-error \
  "http://localhost:8080/api/v1/audits/${AUTH_EVALUATION_ID}" \
  | tee /tmp/fraud-risk-auth-v1-audit.json

echo
```

Validate the audit response:

```bash
python3 - <<'PY'
import json
from pathlib import Path

path = Path("/tmp/fraud-risk-auth-v1-audit.json")
audit = json.loads(path.read_text(encoding="utf-8"))

assert audit["eventId"] == "EVIDENCE-V1-AUTH-001"
assert audit["evaluationType"] == "AUTHENTICATION"
assert audit["riskScore"] == 60
assert audit["decision"] == "REVIEW"
assert audit["evaluationId"]

triggered = sorted(
    result["ruleCode"]
    for result in audit["ruleResults"]
    if result["triggered"]
)

assert triggered == [
    "AUTH_NEW_DEVICE",
    "AUTH_REPEATED_FAILURES",
]

print(json.dumps(audit, indent=2, sort_keys=True))
print()
print("Authentication audit retrieval validated")
PY
```

## 7. Submit a synthetic transaction evaluation

Create a fictional transaction request:

```bash
cat > /tmp/fraud-risk-transaction-v1.json <<'EOF'
{
  "eventId": "EVIDENCE-V1-TX-001",
  "occurredAt": "2026-01-15T10:05:00Z",
  "actorReference": "SYNTHETIC-ACTOR-002",
  "transactionType": "TRANSFER",
  "amount": 1250.00,
  "currency": "USD",
  "destinationReference": "SYNTHETIC-DESTINATION-001",
  "newBeneficiary": true,
  "recentTransactionCount": 6
}
EOF
```

Submit it through the public REST endpoint:

```bash
curl \
  --fail \
  --silent \
  --show-error \
  --request POST \
  --header "Content-Type: application/json" \
  --data @/tmp/fraud-risk-transaction-v1.json \
  http://localhost:8080/api/v1/evaluations/transactions \
  | tee /tmp/fraud-risk-transaction-v1-response.json

echo
```

Validate the response:

```bash
python3 - <<'PY'
import json
from pathlib import Path

path = Path("/tmp/fraud-risk-transaction-v1-response.json")
response = json.loads(path.read_text(encoding="utf-8"))

assert response["eventId"] == "EVIDENCE-V1-TX-001"
assert response["riskScore"] == 65
assert response["decision"] == "REVIEW"

triggered = sorted(
    result["ruleCode"]
    for result in response["ruleResults"]
    if result["triggered"]
)

assert triggered == [
    "NEW_BENEFICIARY",
    "TRANSACTION_VELOCITY",
]

print(json.dumps(response, indent=2, sort_keys=True))
print()
print("Transaction evaluation validated")
PY
```

Expected high-level result:

- risk score: `65`;
- decision: `REVIEW`;
- triggered rules:
  - `NEW_BENEFICIARY`;
  - `TRANSACTION_VELOCITY`.

## 8. Execute the complete synthetic benchmark

```bash
python3 benchmark/run_benchmark.py
```

Expected high-level result:

- all 8 scenarios report `PASS`;
- 4 authentication scenarios are evaluated;
- 4 transaction scenarios are evaluated;
- 6 decisions are `ALLOW`;
- 2 decisions are `REVIEW`;
- no `DENY` result is manufactured.

Generated files:

```text
benchmark/results/benchmark-results-v1.json
benchmark/results/benchmark-timing-v1.json
```

## 9. Verify deterministic benchmark reproducibility

Record the deterministic result hash:

```bash
FIRST_HASH="$(
  shasum -a 256 \
    benchmark/results/benchmark-results-v1.json \
  | awk '{print $1}'
)"

python3 benchmark/run_benchmark.py

SECOND_HASH="$(
  shasum -a 256 \
    benchmark/results/benchmark-results-v1.json \
  | awk '{print $1}'
)"

test "$FIRST_HASH" = "$SECOND_HASH"

echo "Deterministic benchmark results are identical"
```

Only the functional result file is compared.

The timing file is intentionally excluded because local timing depends on hardware, operating system, Docker state, Java runtime state, database state, and background processes.

## 10. Regenerate and validate the benchmark report

```bash
python3 benchmark/generate_report.py
python3 benchmark/validate_benchmark.py
```

Expected validation result:

```text
Benchmark validation passed: 8 deterministic scenarios, 100% version 1 rule-combination coverage
```

The `100%` value refers to the eight possible version 1 rule combinations. It is not a claim of predictive accuracy.

## 11. Run the complete backend test suite

On macOS, select Java 17:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
```

Run all tests:

```bash
(
  cd backend
  ./mvnw clean test
)
```

Expected version 1 summary:

```text
Tests run: 186, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Exact durations and log ordering may vary.

## 12. Review architecture and security evidence

Open:

- [`../../security/architecture.md`](../../security/architecture.md)
- [`../../security/threat-model.md`](../../security/threat-model.md)
- [`../../../benchmark/report.md`](../../../benchmark/report.md)
- [`executive-summary.md`](executive-summary.md)

The architecture document contains repository-native Mermaid diagrams that GitHub renders directly from the Markdown source.

## 13. Stop the local runtime

Preserve the local PostgreSQL volume:

```bash
docker compose down
```

Remove the containers and local database volume for a fully clean state:

```bash
docker compose down --volumes --remove-orphans
```

Use the second command only when the local audit data is no longer needed.

## Verification checklist

A successful reproduction should confirm:

- [ ] exact tag `v1.0.0` is checked out;
- [ ] Compose configuration is valid;
- [ ] PostgreSQL and backend are healthy;
- [ ] health endpoint reports `UP`;
- [ ] authentication evaluation returns score `60` and `REVIEW`;
- [ ] persisted authentication audit is retrievable;
- [ ] transaction evaluation returns score `65` and `REVIEW`;
- [ ] all 8 benchmark scenarios pass;
- [ ] deterministic benchmark hashes match;
- [ ] benchmark report validation passes;
- [ ] all 186 backend tests pass;
- [ ] runtime stops cleanly.

## Data and confidentiality statement

Every identifier and event in this guide is fictional and synthetic.

Do not replace the examples with:

- real customer or employee information;
- real account, card, transaction, device, or session identifiers;
- employer, client, vendor, or financial-institution information;
- credentials, tokens, certificates, keys, or private endpoints;
- production transactions;
- proprietary source code or fraud rules.

## Related documentation

- [Version 1.0.0 executive summary](executive-summary.md)
- [Root project README](../../../README.md)
- [Version 1.0.0 changelog](../../../CHANGELOG.md)
- [Benchmark guide](../../../benchmark/README.md)
- [Benchmark report](../../../benchmark/report.md)
- [Security Architecture](../../security/architecture.md)
- [STRIDE Threat Model](../../security/threat-model.md)
