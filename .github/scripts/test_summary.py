"""Write a Markdown summary of Maven Surefire and Failsafe XML reports (used by the CI job summary)."""
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dirs = sys.argv[1:] or ["target/surefire-reports", "target/failsafe-reports"]
files = sorted(path for d in report_dirs for path in glob.glob(os.path.join(d, "TEST-*.xml")))

print("## Test results\n")
if not files:
    print("No test reports found. The build probably failed before tests ran; see the build log.")
    sys.exit(0)

totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
rows, failed = [], []
for path in files:
    suite = ET.parse(path).getroot()
    counts = {k: int(suite.get(k, 0)) for k in totals}
    for k in totals:
        totals[k] += counts[k]
    name = suite.get("name", os.path.basename(path)).rsplit(".", 1)[-1]
    ok = counts["failures"] == 0 and counts["errors"] == 0
    rows.append(f"| {'✅' if ok else '❌'} | `{name}` | {counts['tests']} | {counts['failures']} | {counts['errors']} | {counts['skipped']} |")
    for case in suite.iter("testcase"):
        problem = case.find("failure")
        if problem is None:
            problem = case.find("error")
        if problem is not None:
            text = problem.get("message") or problem.get("type") or "no message"
            message = (text.splitlines() or ["no message"])[0][:200]
            failed.append(f"- `{name}.{case.get('name')}`: {message}")

passed = totals["tests"] - totals["failures"] - totals["errors"] - totals["skipped"]
print(f"**{passed} passed**, {totals['failures']} failed, {totals['errors']} errors, "
      f"{totals['skipped']} skipped ({totals['tests']} total)\n")
print("| | Test class | Tests | Failures | Errors | Skipped |")
print("|---|---|---|---|---|---|")
print("\n".join(rows))
for d in report_dirs:
    if not glob.glob(os.path.join(d, "TEST-*.xml")):
        print(f"\n⚠️ No reports in `{os.path.basename(os.path.normpath(d))}`: these tests did not run.")
if failed:
    print("\n### Failing tests\n")
    print("\n".join(failed))
