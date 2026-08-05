# Synthetic Risk Evaluation Benchmark

## Purpose

This benchmark provides a reproducible demonstration of how the fictional version 1 fraud-risk decision engine behaves across every currently reachable authentication and transaction rule combination.

It uses only independently created synthetic data and calls the application's existing public REST endpoints. It does not duplicate, replace, or bypass the domain rules.

## What the benchmark demonstrates

The benchmark verifies that:

- authentication and transaction evaluations remain operational;
- all eight version 1 rule combinations can be executed;
- risk scores and decisions remain deterministic;
- triggered rules are visible and explainable;
- another person can rerun the same scenarios and obtain the same functional results.

The benchmark measures scenario coverage. It does not measure real-world fraud-detection accuracy.

## Structure

```text
benchmark/
├── data/
│   └── scenarios-v1.json
├── results/
│   ├── benchmark-results-v1.json
│   └── benchmark-timing-v1.json
├── generate_report.py
├── report.md
├── run_benchmark.py
└── README.md
```

### Dataset

`data/scenarios-v1.json` contains eight fictional scenarios:

- four authentication scenarios;
- four transaction scenarios;
- every currently possible triggered and non-triggered rule combination;
- six expected `ALLOW` decisions;
- two expected `REVIEW` decisions.

Each scenario declares:

- a synthetic request;
- the expected risk score;
- the expected decision;
- the expected triggered rule codes.

### Runner

`run_benchmark.py`:

1. checks that the backend health status is `UP`;
2. reads the synthetic dataset;
3. submits every scenario to the public REST endpoints;
4. compares each actual response with the expected result;
5. stops with an error if any result differs;
6. writes deterministic functional results;
7. writes environment-dependent timing results.

The runner does not calculate risk scores itself.

### Report generator

`generate_report.py` converts the benchmark outputs into the human-readable `report.md` file.

The report includes:

- scenario counts;
- decision distribution;
- score statistics;
- triggered-rule counts;
- scenario coverage;
- outcome reachability;
- local timing information;
- limitations.

## Prerequisites

- Docker with Docker Compose support
- Python 3.10 or newer
- an available local port `8080`

No third-party Python packages are required.

## Run from a clean checkout

Run all commands from the repository root.

### 1. Validate the Compose configuration

```bash
docker compose config --quiet
```

### 2. Start PostgreSQL and the backend

```bash
docker compose up \
  --build \
  --detach \
  --wait \
  --wait-timeout 180
```

### 3. Verify application health

```bash
curl \
  --fail \
  --silent \
  --show-error \
  http://localhost:8080/actuator/health
```

Expected status:

```json
{
  "status": "UP"
}
```

### 4. Execute the benchmark

```bash
python3 benchmark/run_benchmark.py
```

Expected functional summary:

```text
PASS AUTH-ALLOW-NO-SIGNALS: ALLOW (score=0)
PASS AUTH-ALLOW-NEW-DEVICE: ALLOW (score=25)
PASS AUTH-ALLOW-REPEATED-FAILURES: ALLOW (score=35)
PASS AUTH-REVIEW-COMBINED-SIGNALS: REVIEW (score=60)
PASS TX-ALLOW-NO-SIGNALS: ALLOW (score=0)
PASS TX-ALLOW-NEW-BENEFICIARY: ALLOW (score=30)
PASS TX-ALLOW-VELOCITY: ALLOW (score=35)
PASS TX-REVIEW-COMBINED-SIGNALS: REVIEW (score=65)
```

### 5. Generate the Markdown report

```bash
python3 benchmark/generate_report.py
```

The generated report is available at:

```text
benchmark/report.md
```

### 6. Run the backend test suite

```bash
(
  cd backend
  ./mvnw clean test
)
```

### 7. Stop the local environment

Preserve the PostgreSQL volume:

```bash
docker compose down
```

Remove the local PostgreSQL volume and start again with an empty database:

```bash
docker compose down --volumes --remove-orphans
```

## Outputs

### Deterministic functional results

```text
benchmark/results/benchmark-results-v1.json
```

This file contains:

- scenario identifiers;
- evaluation types;
- event identifiers;
- risk scores;
- decisions;
- triggered rule codes.

These values should remain identical while the version 1 rules, thresholds, and dataset remain unchanged.

### Environment-dependent timing results

```text
benchmark/results/benchmark-timing-v1.json
```

This file contains local execution durations. Timing can change between runs because it depends on:

- computer hardware;
- operating system;
- Docker state;
- Java runtime state;
- database state;
- background processes.

Timing is included for transparency and is not part of deterministic result equality.

## Version 1 outcome reachability

The current synthetic rules can produce maximum scores of:

- authentication: `60`;
- transaction: `65`.

The decision thresholds are:

- `ALLOW`: below `40`;
- `REVIEW`: from `40` through `69`;
- `DENY`: `70` or higher.

Consequently, `ALLOW` and `REVIEW` are reachable in version 1, while `DENY` is not currently reachable.

The benchmark does not modify thresholds, duplicate rules, introduce benchmark-only rules, or bypass the public evaluation flow to manufacture a `DENY` result.

## Interpretation

The reported `100%` coverage means that all currently possible version 1 rule combinations are represented.

It does not mean:

- 100% fraud-detection accuracy;
- 100% fraud prevention;
- zero false positives;
- zero false negatives;
- production readiness;
- guaranteed financial impact.

## Data and confidentiality policy

All dataset values are fictional and synthetic.

The benchmark must not include:

- real customers or accounts;
- employer or client information;
- vendor information;
- production transactions;
- private endpoints;
- real credentials;
- proprietary fraud rules;
- confidential operational data.

## Limitations

This benchmark is not:

- a machine-learning evaluation;
- a real-world fraud dataset study;
- a production load test;
- a stress or capacity test;
- a comparison with commercial fraud platforms;
- proof of prevented financial losses;
- proof of national-scale adoption or impact.

Its purpose is to provide transparent and reproducible technical evidence of deterministic system behavior.
