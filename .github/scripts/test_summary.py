"""Write a Markdown summary of Maven Surefire XML reports (used by the CI job summary)."""
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dir = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports"
files = sorted(glob.glob(os.path.join(report_dir, "TEST-*.xml")))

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
if failed:
    print("\n### Failing tests\n")
    print("\n".join(failed))
