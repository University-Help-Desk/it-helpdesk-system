"""Write a Markdown summary of the JaCoCo XML report (used by the CI job summary, BL-39 / CC-33)."""
import os
import sys
import xml.etree.ElementTree as ET

report = sys.argv[1] if len(sys.argv) > 1 else "target/site/jacoco/jacoco.xml"

print("## Coverage (domain and application packages)\n")
if not os.path.exists(report):
    print("No JaCoCo report found. The build probably failed before the verify phase; see the build log.")
    sys.exit(0)


def pct(counter):
    missed, covered = int(counter.get("missed")), int(counter.get("covered"))
    total = missed + covered
    return f"{covered / total * 100:.1f} %" if total else "n/a", covered, total


def row(label, element):
    cells = [label]
    for kind in ("LINE", "BRANCH", "METHOD"):
        counter = next((c for c in element.findall("counter") if c.get("type") == kind), None)
        if counter is None:
            cells.append("n/a")
        else:
            value, covered, total = pct(counter)
            cells.append(f"{value} ({covered}/{total})")
    return "| " + " | ".join(cells) + " |"


root = ET.parse(report).getroot()
print("| | Lines | Branches | Methods |")
print("|---|---|---|---|")
print(row("**Total (scope)**", root))
for package in root.iter("package"):
    for cls in package.findall("class"):
        print(row("`" + cls.get("name").rsplit("/", 1)[-1] + "`", cls))
print("\nRequired minimum: 80 % line coverage on the scope (`jacoco:check`). "
      "Scope and exclusions: `docs/testing/coverage.md`. HTML report: artifact `coverage-report-*`.")
