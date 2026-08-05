#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import os
import sys
import time
from pathlib import Path
from typing import Any
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen


AUTHENTICATION_ENDPOINT = "/api/v1/evaluations/authentication"
TRANSACTION_ENDPOINT = "/api/v1/evaluations/transactions"
HEALTH_ENDPOINT = "/actuator/health"


class BenchmarkError(RuntimeError):
    """Raised when benchmark execution or validation fails."""


def parse_arguments() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description=(
            "Run the fictional and synthetic risk benchmark through "
            "the public REST evaluation endpoints."
        )
    )
    parser.add_argument(
        "--base-url",
        default=os.environ.get(
            "FRAUD_RISK_BASE_URL",
            "http://localhost:8080",
        ),
        help=(
            "Backend base URL. Defaults to FRAUD_RISK_BASE_URL "
            "or http://localhost:8080."
        ),
    )
    return parser.parse_args()


def read_json(path: Path) -> dict[str, Any]:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError as error:
        raise BenchmarkError(
            f"Required benchmark file was not found: {path}"
        ) from error
    except json.JSONDecodeError as error:
        raise BenchmarkError(
            f"Benchmark file contains invalid JSON: {path}: {error}"
        ) from error


def write_json(path: Path, value: dict[str, Any]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(
        json.dumps(
            value,
            indent=2,
            sort_keys=True,
        )
        + "\n",
        encoding="utf-8",
    )


def request_json(
    method: str,
    url: str,
    payload: dict[str, Any] | None = None,
) -> dict[str, Any]:
    body = None

    if payload is not None:
        body = json.dumps(payload).encode("utf-8")

    request = Request(
        url=url,
        data=body,
        method=method,
        headers={
            "Accept": "application/json",
            "Content-Type": "application/json",
        },
    )

    try:
        with urlopen(request, timeout=30) as response:
            response_body = response.read().decode("utf-8")
            return json.loads(response_body)
    except HTTPError as error:
        error_body = error.read().decode(
            "utf-8",
            errors="replace",
        )
        raise BenchmarkError(
            f"HTTP {error.code} returned by {url}: {error_body}"
        ) from error
    except URLError as error:
        raise BenchmarkError(
            f"Could not connect to {url}: {error.reason}"
        ) from error
    except json.JSONDecodeError as error:
        raise BenchmarkError(
            f"Endpoint returned invalid JSON: {url}"
        ) from error


def verify_backend_health(base_url: str) -> None:
    health = request_json(
        "GET",
        f"{base_url}{HEALTH_ENDPOINT}",
    )

    if health.get("status") != "UP":
        raise BenchmarkError(
            "Backend health endpoint did not return status UP"
        )


def endpoint_for(evaluation_type: str) -> str:
    if evaluation_type == "AUTHENTICATION":
        return AUTHENTICATION_ENDPOINT

    if evaluation_type == "TRANSACTION":
        return TRANSACTION_ENDPOINT

    raise BenchmarkError(
        f"Unsupported evaluation type: {evaluation_type}"
    )


def normalize_actual_result(
    scenario: dict[str, Any],
    response: dict[str, Any],
) -> dict[str, Any]:
    rule_results = response.get("ruleResults")

    if not isinstance(rule_results, list):
        raise BenchmarkError(
            f"{scenario['scenarioId']}: response ruleResults "
            "must be a list"
        )

    triggered_rule_codes = sorted(
        rule_result["ruleCode"]
        for rule_result in rule_results
        if rule_result.get("triggered") is True
    )

    return {
        "scenarioId": scenario["scenarioId"],
        "evaluationType": scenario["evaluationType"],
        "eventId": response.get("eventId"),
        "riskScore": response.get("riskScore"),
        "decision": response.get("decision"),
        "triggeredRuleCodes": triggered_rule_codes,
    }


def expected_result(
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


def validate_result(
    scenario: dict[str, Any],
    actual: dict[str, Any],
) -> None:
    expected = expected_result(scenario)

    if actual != expected:
        raise BenchmarkError(
            f"{scenario['scenarioId']}: result mismatch\n"
            f"Expected: {json.dumps(expected, sort_keys=True)}\n"
            f"Actual:   {json.dumps(actual, sort_keys=True)}"
        )


def run_scenario(
    base_url: str,
    scenario: dict[str, Any],
) -> tuple[dict[str, Any], float]:
    endpoint = endpoint_for(
        scenario["evaluationType"]
    )
    url = f"{base_url}{endpoint}"

    started_at = time.perf_counter_ns()

    response = request_json(
        "POST",
        url,
        scenario["request"],
    )

    finished_at = time.perf_counter_ns()
    duration_ms = (
        finished_at - started_at
    ) / 1_000_000

    actual = normalize_actual_result(
        scenario,
        response,
    )
    validate_result(
        scenario,
        actual,
    )

    return actual, duration_ms


def main() -> int:
    arguments = parse_arguments()

    benchmark_directory = Path(__file__).resolve().parent
    dataset_path = (
        benchmark_directory
        / "data"
        / "scenarios-v1.json"
    )
    results_directory = (
        benchmark_directory
        / "results"
    )

    deterministic_results_path = (
        results_directory
        / "benchmark-results-v1.json"
    )
    timing_results_path = (
        results_directory
        / "benchmark-timing-v1.json"
    )

    base_url = arguments.base_url.rstrip("/")
    dataset = read_json(dataset_path)
    scenarios = dataset.get("scenarios")

    if not isinstance(scenarios, list) or not scenarios:
        raise BenchmarkError(
            "Benchmark dataset must contain a non-empty "
            "scenarios list"
        )

    verify_backend_health(base_url)

    deterministic_results: list[dict[str, Any]] = []
    timing_results: list[dict[str, Any]] = []

    benchmark_started_at = time.perf_counter_ns()

    for scenario in scenarios:
        actual, duration_ms = run_scenario(
            base_url,
            scenario,
        )
        deterministic_results.append(actual)
        timing_results.append(
            {
                "scenarioId": scenario["scenarioId"],
                "durationMs": round(duration_ms, 3),
            }
        )

        print(
            f"PASS {scenario['scenarioId']}: "
            f"{actual['decision']} "
            f"(score={actual['riskScore']})"
        )

    benchmark_finished_at = time.perf_counter_ns()
    total_duration_ms = (
        benchmark_finished_at - benchmark_started_at
    ) / 1_000_000

    deterministic_output = {
        "benchmarkVersion": dataset["benchmarkVersion"],
        "dataset": "data/scenarios-v1.json",
        "scenarioCount": len(deterministic_results),
        "results": deterministic_results,
    }

    timing_output = {
        "benchmarkVersion": dataset["benchmarkVersion"],
        "scenarioCount": len(timing_results),
        "totalDurationMs": round(
            total_duration_ms,
            3,
        ),
        "averageDurationMs": round(
            total_duration_ms / len(timing_results),
            3,
        ),
        "scenarioTimings": timing_results,
        "notice": (
            "Timing values are environment-dependent and are "
            "not a production performance guarantee."
        ),
    }

    write_json(
        deterministic_results_path,
        deterministic_output,
    )
    write_json(
        timing_results_path,
        timing_output,
    )

    print()
    print(
        "Benchmark completed successfully: "
        f"{len(deterministic_results)} scenarios"
    )
    print(
        "Deterministic results: "
        f"{deterministic_results_path}"
    )
    print(
        "Environment-dependent timing: "
        f"{timing_results_path}"
    )

    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except BenchmarkError as error:
        print(
            f"Benchmark failed: {error}",
            file=sys.stderr,
        )
        sys.exit(1)
