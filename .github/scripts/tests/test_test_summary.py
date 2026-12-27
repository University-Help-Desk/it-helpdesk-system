"""CI job summary of the test reports (BL-46, #45)."""
import os
import subprocess
import sys
import tempfile
import unittest

SCRIPT = os.path.join(os.path.dirname(__file__), "..", "test_summary.py")
SUITE = '<testsuite name="a.b.SomeTest" tests="2" failures="1" errors="0" skipped="0">' \
        '<testcase name="ok"/><testcase name="broken"><failure message="expected 1"/></testcase></testsuite>'


def run(*directories):
    return subprocess.run([sys.executable, SCRIPT, *directories], capture_output=True, text=True, check=True).stdout


class TestSummaryTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.unit = os.path.join(temp.name, "surefire-reports")
        self.integration = os.path.join(temp.name, "failsafe-reports")
        os.mkdir(self.unit)
        with open(os.path.join(self.unit, "TEST-a.b.SomeTest.xml"), "w", encoding="utf-8") as report:
            report.write(SUITE)

    def test_failed_test_is_listed(self):
        self.assertIn("`SomeTest.broken`: expected 1", run(self.unit))

    def test_directory_without_reports_is_named(self):
        output = run(self.unit, self.integration)

        self.assertIn("No reports in `failsafe-reports`", output)
        self.assertNotIn("No reports in `surefire-reports`", output)


if __name__ == "__main__":
    unittest.main()
