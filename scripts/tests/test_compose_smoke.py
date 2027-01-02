"""Check that a green Gradle exit cannot hide an incomplete Compose run."""

from contextlib import redirect_stderr
from io import StringIO
from pathlib import Path
import sys
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch
from xml.etree import ElementTree

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from qa import compose_smoke


class ComposeSmokeTests(unittest.TestCase):
    def setUp(self):
        directory = TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.directory = Path(directory.name)
        self.names = sorted(compose_smoke.EXPECTED)
        self.serial = "emulator-5554"

    def check(self):
        compose_smoke.check_results(self.directory, self.serial, 0)

    def report(self, names, filename="TEST-emulator.xml", status=None):
        suite = ElementTree.Element("testsuite", tests=str(len(names)))
        properties = ElementTree.SubElement(suite, "properties")
        ElementTree.SubElement(properties, "property", name="device", value=self.serial)
        for test in names:
            cls, method = test.split("#")
            case = ElementTree.SubElement(suite, "testcase", classname=cls, name=method)
            if status:
                ElementTree.SubElement(case, status)
        ElementTree.ElementTree(suite).write(self.directory / filename)

    def test_accepts_all_fifteen_methods_across_reports(self):
        self.assertEqual(15, len(self.names))
        self.report(self.names[:4])
        self.report(self.names[4:], "TEST-other.xml")
        self.check()

    def test_missing_report_or_zero_tests_fails(self):
        with self.assertRaises(ValueError):
            self.check()
        self.report([])
        with self.assertRaises(ValueError):
            self.check()

    def test_rejects_a_stale_report_or_a_different_device(self):
        self.report(self.names)
        modified = (self.directory / "TEST-emulator.xml").stat().st_mtime_ns
        with self.assertRaisesRegex(ValueError, "이전 실행"):
            compose_smoke.check_results(self.directory, self.serial, modified + 1)
        with self.assertRaisesRegex(ValueError, "기기 불일치"):
            compose_smoke.check_results(self.directory, "emulator-5560", 0)

    def test_rejects_a_suite_error_even_if_all_cases_pass(self):
        self.report(self.names)
        path = self.directory / "TEST-emulator.xml"
        tree = ElementTree.parse(path)
        tree.getroot().set("errors", "1")
        tree.write(path)
        with self.assertRaisesRegex(ValueError, "errors"):
            self.check()

    def test_rejects_replacement_or_duplicate_even_with_fifteen_results(self):
        for replacement in (self.names[1], "Other#unrelated"):
            with self.subTest(replacement=replacement):
                self.report([replacement] + self.names[1:])
                with self.assertRaises(ValueError):
                    self.check()

    def test_skipped_failure_and_error_are_not_passes(self):
        self.report(self.names[1:])
        for status in ("skipped", "failure", "error"):
            with self.subTest(status=status):
                self.report(self.names[:1], "TEST-problem.xml", status)
                with self.assertRaisesRegex(ValueError, status):
                    self.check()

    def test_does_not_run_against_a_phone_or_multiple_devices(self):
        for serial in ("phone", "emulator-5554,other"):
            with self.subTest(serial=serial), patch.object(sys, "argv", ["qa", "--serial", serial]):
                with patch("subprocess.run") as run, redirect_stderr(StringIO()):
                    with self.assertRaises(SystemExit):
                        compose_smoke.main()
                    run.assert_not_called()

    def run_cli(self, gradle_exit):
        errors = StringIO()
        with patch.object(sys, "argv", ["qa", "--serial", self.serial]), redirect_stderr(errors):
            with patch.object(compose_smoke, "RESULTS", self.directory), patch("subprocess.run") as run:
                run.return_value.returncode = gradle_exit
                result = compose_smoke.main()
        return result, errors.getvalue(), run.call_args

    def test_reports_failing_methods_and_preserves_gradle_exit(self):
        self.report(self.names[2:])
        self.report(self.names[:2], "TEST-problem.xml", "failure")
        with patch("time.time_ns", return_value=0):
            result, errors, _ = self.run_cli(7)
        self.assertEqual(7, result)
        for name in self.names[:2]:
            self.assertIn(name, errors)

    def test_rejects_invalid_xml_even_if_gradle_succeeded(self):
        (self.directory / "TEST-broken.xml").write_text("<testsuite>")
        with patch("time.time_ns", return_value=0):
            result, _, _ = self.run_cli(0)
        self.assertEqual(1, result)

    def test_gradle_failure_takes_precedence_over_previous_success(self):
        self.report(self.names)
        result, _, call = self.run_cli(3)
        self.assertEqual(3, result)
        args = call.args[0]
        self.assertEqual(self.serial, call.kwargs["env"]["ANDROID_SERIAL"])
        self.assertNotIn("--serial", args)
        self.assertIn(
            "-Pandroid.testInstrumentationRunnerArguments.annotation=com.yapp.plus.navigation.ComposeSmoke",
            args,
        )


if __name__ == "__main__":
    unittest.main()
