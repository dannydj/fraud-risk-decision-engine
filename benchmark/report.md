# Synthetic Risk Evaluation Benchmark Report

## Purpose

This report documents the deterministic behavior of the fictional version 1 fraud-risk decision engine across a complete set of synthetic authentication and transaction rule combinations.

The benchmark uses the existing public REST evaluation endpoints. It does not duplicate, replace, or bypass the application's domain rules.

## Dataset

- Benchmark version: `1.0`
- Dataset: `data/scenarios-v1.json`
- Total scenarios: **8**
- Authentication scenarios: **4**
- Transaction scenarios: **4**
- Synthetic and fictional data only: **Yes**

## Decision distribution

| Decision | Count |
|---|---:|
| `ALLOW` | 6 |
| `REVIEW` | 2 |
| `DENY` | 0 |

## Risk-score summary

| Metric | Value |
|---|---:|
| Minimum score | 0 |
| Maximum score | 65 |
| Average score | 31.25 |

## Scenario results

| Scenario | Evaluation type | Risk score | Decision | Triggered rules |
|---|---|---:|---|---|
| AUTH-ALLOW-NO-SIGNALS | AUTHENTICATION | 0 | ALLOW | None |
| AUTH-ALLOW-NEW-DEVICE | AUTHENTICATION | 25 | ALLOW | `AUTH_NEW_DEVICE` |
| AUTH-ALLOW-REPEATED-FAILURES | AUTHENTICATION | 35 | ALLOW | `AUTH_REPEATED_FAILURES` |
| AUTH-REVIEW-COMBINED-SIGNALS | AUTHENTICATION | 60 | REVIEW | `AUTH_NEW_DEVICE`, `AUTH_REPEATED_FAILURES` |
| TX-ALLOW-NO-SIGNALS | TRANSACTION | 0 | ALLOW | None |
| TX-ALLOW-NEW-BENEFICIARY | TRANSACTION | 30 | ALLOW | `NEW_BENEFICIARY` |
| TX-ALLOW-VELOCITY | TRANSACTION | 35 | ALLOW | `TRANSACTION_VELOCITY` |
| TX-REVIEW-COMBINED-SIGNALS | TRANSACTION | 65 | REVIEW | `NEW_BENEFICIARY`, `TRANSACTION_VELOCITY` |

## Triggered-rule counts

| Rule code | Trigger count |
|---|---:|
| `AUTH_NEW_DEVICE` | 2 |
| `AUTH_REPEATED_FAILURES` | 2 |
| `NEW_BENEFICIARY` | 2 |
| `TRANSACTION_VELOCITY` | 2 |

## Scenario coverage

The benchmark covers all currently possible triggered and non-triggered combinations for the version 1 rules:

- Authentication combinations: **4 of 4**
- Transaction combinations: **4 of 4**
- Total rule-combination scenarios: **8 of 8**
- Current rule-combination coverage: **100%**

This percentage represents scenario coverage only. It does not represent predictive accuracy or real-world fraud-detection effectiveness.

## Outcome reachability

The fictional version 1 decision thresholds are:

- `ALLOW`: risk score below `40`
- `REVIEW`: risk score from `40` through `69`
- `DENY`: risk score of `70` or higher

The maximum authentication score is `60`, and the maximum transaction score is `65`. Therefore:

- `ALLOW` is reachable;
- `REVIEW` is reachable;
- `DENY` is not reachable under the current version 1 rules.

The benchmark does not change thresholds or introduce artificial rules to manufacture a `DENY` result.

## Local execution timing

| Metric | Value |
|---|---:|
| Total duration | 49.151 ms |
| Average duration | 6.144 ms |

Timing values depend on the local computer, container state, operating system, and runtime conditions. They are included for transparency and are not a production performance guarantee.

## Limitations

This benchmark:

- uses only fictional and synthetic scenarios;
- evaluates deterministic rule behavior, not predictive accuracy;
- does not measure precision, recall, false-positive rate, or false-negative rate;
- does not demonstrate real-world fraud-prevention effectiveness;
- does not estimate prevented financial losses or business impact;
- is not a production load, stress, scalability, or capacity test;
- does not compare this project with commercial fraud-prevention products.

## Reproducibility

The benchmark can be rerun from a clean checkout using Docker Compose and the documented runner. Deterministic functional results are stored separately from environment-dependent timing measurements.
