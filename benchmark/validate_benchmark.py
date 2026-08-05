#!/usr/bin/env python3

from __future__ import annotations

import json
from collections import Counter
from pathlib import Path
from typing import Any


class ValidationError(RuntimeError):
    """Raised when a benchmark artifact is inconsistent."""


def read_json(path: Path) -> dict[str, Any]:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError as error:
        raise ValidationError(
            f"Required file was not found: {path}"
        ) from error
    except json.JSONDecodeError as error:
        raise ValidationError(
            f"Invalid JSON in {path}: {error}"
        ) from error


def require(condition: bool, message: str) -> None:
    if not condition:
        raise ValidationError(message)


def normalized_expected(
    scenario: dict[str, Any],
) -> dict[str, Any]:
    expected = scenario["expected"]

    return {
        "scenarioId": scenario["scenarioId"],
        "evaluationType": scenario["evaluationType"],
        "eventId": scenario["request"]["eventId"],
        "riskScore": expected["riskScore"],
        "decision": expected["decision"],
        "triggeredRuleCodes": sorted(
            expected["triggeredRuleCodes"]
        ),
    }


def main() -> int:
    benchmark_directory = Path(__file__).resolve().parent

    dataset = read_json(
        benchmark_directory
        / "data"
        / "scenarios-v1.json"
    )
    results_document = read_json(
        benchmark_directory
        / "results"
        / "benchmark-results-v1.json"
    )
    timing_document = read_json(
        benchmark_directory
        / "results"
        / "benchmark-timing-v1.json"
    )
    report = (
        benchmark_directory
        / "report.md"
    ).read_text(encoding="utf-8")

    scenarios = dataset.get("scenarios")
    results = results_document.get("results")
    timings = timing_document.get("scenarioTimings")

    require(
        isinstance(scenarios, list),
        "Dataset scenarios must be a list",
    )
    require(
        isinstance(results, list),
        "Benchmark results must be a list",
    )
    require(
        isinstance(timings, list),
        "Benchmark timings must be a list",
    )

    require(
        len(scenarios) == 8,
        "Dataset must contain exactly 8 scenarios",
    )
    require(
        len(results) == 8,
        "Results must contain exactly 8 scenarios",
    )
    require(
        len(timings) == 8,
        "Timings must contain exactly 8 scenarios",
    )

    require(
        dataset["benchmarkVersion"]
        == results_document["benchmarkVersion"]
        == timing_document["benchmarkVersion"]
        == "1.0",
        "Benchmark versions do not match",
    )

    scenario_ids = [
        scenario["scenarioId"]
        for scenario in scenarios
    ]
    event_ids = [
        scenario["request"]["eventId"]
        for scenario in scenarios
    ]

    require(
        len(set(scenario_ids)) == len(scenario_ids),
        "Scenario IDs must be unique",
    )
    require(
        len(set(event_ids)) == len(event_ids),
        "Event IDs must be unique",
    )

    expected_results = [
        normalized_expected(scenario)
        for scenario in scenarios
    ]

    require(
        results == expected_results,
        "Deterministic results do not match "
        "the dataset expectations",
    )

    evaluation_type_counts = Counter(
        result["evaluationType"]
        for result in results
    )
    decision_counts = Counter(
        result["decision"]
        for result in results
    )

    require(
        evaluation_type_counts
        == {
            "AUTHENTICATION": 4,
            "TRANSACTION": 4,
        },
        "Evaluation type distribution is incorrect",
    )
    require(
        decision_counts
        == {
            "ALLOW": 6,
            "REVIEW": 2,
        },
        "Decision distribution is incorrect",
    )

    require(
        [
            result["riskScore"]
            for result in results
        ]
        == [0, 25, 35, 60, 0, 30, 35, 65],
        "Risk-score sequence is incorrect",
    )

    authentication_combinations = {
        tuple(result["triggeredRuleCodes"])
        for result in results
        if result["evaluationType"] == "AUTHENTICATION"
    }
    transaction_combinations = {
        tuple(result["triggeredRuleCodes"])
        for result in results
        if result["evaluationType"] == "TRANSACTION"
    }

    require(
        authentication_combinations
        == {
            (),
            ("AUTH_NEW_DEVICE",),
            ("AUTH_REPEATED_FAILURES",),
            (
                "AUTH_NEW_DEVICE",
                "AUTH_REPEATED_FAILURES",
            ),
        },
        "Authentication rule-combination coverage "
        "is incomplete",
    )
    require(
        transaction_combinations
        == {
            (),
            ("NEW_BENEFICIARY",),
            ("TRANSACTION_VELOCITY",),
            (
                "NEW_BENEFICIARY",
                "TRANSACTION_VELOCITY",
            ),
        },
        "Transaction rule-combination coverage "
        "is incomplete",
    )

    timing_ids = [
        timing["scenarioId"]
        for timing in timings
    ]

    require(
        timing_ids == scenario_ids,
        "Timing scenarios do not match dataset order",
    )
    require(
        all(
            isinstance(timing["durationMs"], (int, float))
            and timing["durationMs"] >= 0
            for timing in timings
        ),
        "Timing durations must be non-negative numbers",
    )
    require(
        "not a production performance guarantee"
        in timing_document["notice"],
        "Timing limitation notice is missing",
    )

    required_report_text = [
        "Total scenarios: **8**",
        "| `ALLOW` | 6 |",
        "| `REVIEW` | 2 |",
        "| `DENY` | 0 |",
        "Current rule-combination coverage: **100%**",
        "`DENY` is not reachable",
        "does not represent predictive accuracy",
        "not a production performance guarantee",
    ]

    for required_text in required_report_text:
        require(
            required_text in report,
            f"Report is missing: {required_text}",
        )

    print(
        "Benchmark validation passed: "
        "8 deterministic scenarios, "
        "100% version 1 rule-combination coverage"
    )

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
