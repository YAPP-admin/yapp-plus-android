#!/usr/bin/env python3
"""Run the account-free Compose checks on one explicitly selected emulator."""

import argparse
from collections import Counter
import os
from pathlib import Path
import re
import subprocess
import sys
import time
from xml.etree import ElementTree


ROOT = Path(__file__).resolve().parents[2]
RESULTS = ROOT / "app/build/outputs/androidTest-results/connected/debug"
PACKAGE = "com.yapp.plus.navigation"
SUITE = {
    "ConnectedApisUiTest": (
        "boardOpensServerDetailAndRequiresReadConfirmation",
        "failedNoticeQueryForwardsRetryClick",
        "failedNoticeDetailShowsSharedErrorAndRetries",
        "failedScheduleQueryShowsSharedErrorAndRetries",
        "failedHomeQueriesKeepSeparateErrorMessages",
        "loginFailureCanBeReportedAndClosed",
        "reportTypeMatchesFigmaOptions",
        "reportReasonShowsServerLengthLimit",
        "submittedReportShowsTheServerTypeAndOriginalReason",
        "submittedReportWithLegacyMissingReasonShowsDash",
        "myDisplaysSavedNameWithoutInventingMembership",
    ),
    "InitialLoadingUiTest": (
        "homeShowsOneIndicatorWhileBothSectionsAreLoading",
        "myKeepsSavedNameBesideSkeleton",
        "historyShowsOneIndicatorUntilTheInitialRequestsHaveFinished",
    ),
    "HomeStaffPolicyUiTest": ("staffSeesScheduleButNotAttendanceOrReportActions",),
}
EXPECTED = {
    f"{PACKAGE}.{cls}#{method}" for cls, methods in SUITE.items() for method in methods
}


def check_results(directory: Path, serial: str, started_ns: int) -> None:
    reports = sorted(directory.glob("TEST-*.xml"))
    if not reports:
        raise ValueError(f"기기 테스트 XML 결과가 없습니다. {directory}")

    actual = Counter()
    problems = []
    for report in reports:
        if report.stat().st_mtime_ns < started_ns:
            raise ValueError(f"이전 실행의 XML이 남아 있습니다. {report.name}")
        tree = ElementTree.parse(report)
        devices = {
            entry.get("value")
            for entry in tree.iter("property")
            if entry.get("name") == "device"
        }
        if devices != {serial}:
            raise ValueError(f"테스트 기기 불일치 · {serial} · {report.name}")
        report_problems = []
        for case in tree.iter("testcase"):
            name = f"{case.get('classname')}#{case.get('name')}"
            for status in ("failure", "error", "skipped"):
                if case.find(status) is not None:
                    report_problems.append(f"{status} · {name}")
            actual[name] += 1
        if not report_problems:
            suites = [node for node in tree.iter() if node.tag in ("testsuites", "testsuite")]
            for status in ("failures", "errors", "skipped"):
                if any(int(suite.get(status, "0")) for suite in suites):
                    report_problems.append(f"{status} · {report.name}")
        problems.extend(report_problems)

    missing = EXPECTED - actual.keys()
    unexpected = actual.keys() - EXPECTED
    repeated = {name for name, count in actual.items() if count > 1}
    if missing or unexpected or repeated:
        problems.append(
            f"기기 테스트 결과 불일치 · 누락 {sorted(missing)} · "
            f"예상 외 {sorted(unexpected)} · 중복 {sorted(repeated)}"
        )
    if problems:
        raise ValueError("\n".join(problems))


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    serial = parser.parse_args().serial
    if not re.fullmatch(r"emulator-[0-9]+", serial):
        parser.error("테스트 전용 에뮬레이터를 지정하세요.")

    started_ns = time.time_ns()
    # AGP 9.4.0 forwards only the first class of a comma-separated class filter.
    result = subprocess.run(
        [
            "./gradlew",
            ":app:connectedDebugAndroidTest",
            f"-Pandroid.testInstrumentationRunnerArguments.annotation={PACKAGE}.ComposeSmoke",
        ],
        # AGP 9.4.0 mutates an immutable list when its --serial option matches a device.
        env={**os.environ, "ANDROID_SERIAL": serial},
        cwd=ROOT,
    )
    # Gradle can point only to a runner-local HTML file on test failure.
    try:
        check_results(RESULTS, serial, started_ns)
    except (OSError, ElementTree.ParseError, ValueError) as error:
        print(f"Android QA 실패 · {error}", file=sys.stderr)
        return result.returncode or 1
    if result.returncode:
        return result.returncode
    print(f"Android QA · {serial} · Compose 테스트 {len(EXPECTED)}개 통과")
    return 0


if __name__ == "__main__":
    sys.exit(main())
