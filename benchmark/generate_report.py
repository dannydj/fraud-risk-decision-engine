#!/usr/bin/env python3

from __future__ import annotations

import json
from collections import Counter
from pathlib import Path
from statistics import mean
from typing import Any


class ReportError(RuntimeError):
    """Raised when benchmark report generation fails."""


def read_json(path: Path) -> dict[str, Any]:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError as error:
        raise ReportError(
            f"Required benchmark file was not found: {path}"
        ) from error
    except json.JSONDecodeError as error:
        raise ReportError(
            f"Invalid JSON in benchmark file {path}: {error}"
        ) from error


def format_rule_codes(rule_codes: list[str]) -> str:
    if not rule_codes:
        return "None"

    return ", ".join(
        f"`{rule_code}`"
        for rule_code in rule_codes
    )


def main() -> int:
    benchmark_directory = Path(__file__).resolve().parent

    dataset_path = (
        benchmark_directory
        / "data"
        / "scenarios-v1.json"
    )
    results_path = (
        benchmark_directory
        / "results"
        / "benchmark-results-v1.json"
    )
    timing_path = (
        benchmark_directory
        / "results"
        / "benchmark-timing-v1.json"
    )
    report_path = benchmark_directory / "report.md"

    dataset = read_json(dataset_path)
    results_document = read_json(results_path)
    timing_document = read_json(timing_path)

    scenarios = dataset.get("scenarios")
    results = results_document.get("results")

    if not isinstance(scenarios, list) or not scenarios:
        raise ReportError(
            "Dataset must contain a non-empty scenarios list"
        )

    if not isinstance(results, list) or not results:
        raise ReportError(
            "Results must contain a non-empty results list"
        )

    if len(scenarios) != len(results):
        raise ReportError(
            "Dataset and results scenario counts do not match"
        )

    decisions = Counter(
        result["decision"]
        for result in results
    )
    evaluation_types = Counter(
        result["evaluationType"]
        for result in results
    )
    triggered_rules = Counter(
        rule_code
        for result in results
        for rule_code in result["triggeredRuleCodes"]
    )
    scores = [
        result["riskScore"]
        for result in results
    ]

    scenario_rows = []

    for result in results:
        scenario_rows.append(
            "| {scenario} | {evaluation_type} | {score} | "
            "{decision} | {rules} |".format(
                scenario=result["scenarioId"],
                evaluation_type=result["evaluationType"],
                score=result["riskScore"],
                decision=result["decision"],
                rules=format_rule_codes(
                    result["triggeredRuleCodes"]
                ),
            )
        )

    rule_rows = []

    for rule_code in sorted(triggered_rules):
        rule_rows.append(
            f"| `{rule_code}` | "
            f"{triggered_rules[rule_code]} |"
        )

    if not rule_rows:
        rule_rows.append("| None | 0 |")

    total_duration_ms = timing_document["totalDurationMs"]
    average_duration_ms = timing_document["averageDurationMs"]

    report = f"""# Synthetic Risk Evaluation Benchmark Report

## Purpose

This report documents the deterministic behavior of the fictional version 1 fraud-risk decision engine across a complete set of synthetic authentication and transaction rule combinations.

The benchmark uses the existing public REST evaluation endpoints. It does not duplicate, replace, or bypass the application's domain rules.

## Dataset

- Benchmark version: `{dataset["benchmarkVersion"]}`
- Dataset: `data/scenarios-v1.json`
- Total scenarios: **{len(results)}**
- Authentication scenarios: **{evaluation_types.get("AUTHENTICATION", 0)}**
- Transaction scenarios: **{evaluation_types.get("TRANSACTION", 0)}**
- Synthetic and fictional data only: **Yes**

## Decision distribution

| Decision | Count |
|---|---:|
| `ALLOW` | {decisions.get("ALLOW", 0)} |
| `REVIEW` | {decisions.get("REVIEW", 0)} |
| `DENY` | {decisions.get("DENY", 0)} |

## Risk-score summary

| Metric | Value |
|---|---:|
| Minimum score | {min(scores)} |
| Maximum score | {max(scores)} |
| Average score | {mean(scores):.2f} |

## Scenario results

| Scenario | Evaluation type | Risk score | Decision | Triggered rules |
|---|---|---:|---|---|
{chr(10).join(scenario_rows)}

## Triggered-rule counts

| Rule code | Trigger count |
|---|---:|
{chr(10).join(rule_rows)}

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
| Total duration | {total_duration_ms:.3f} ms |
| Average duration | {average_duration_ms:.3f} ms |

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
"""

    report_path.write_text(
        report,
        encoding="utf-8",
    )

    print(f"Benchmark report generated: {report_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
