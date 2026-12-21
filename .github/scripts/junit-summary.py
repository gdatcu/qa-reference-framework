"""Writes a short table of JUnit XML results to the GitHub job summary."""
import glob
import os
import sys
import xml.etree.ElementTree as ET

title, target = sys.argv[1], sys.argv[2]
files = glob.glob(os.path.join(target, "*.xml")) if os.path.isdir(target) else glob.glob(target)
totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
failed = []
for path in files:
    root = ET.parse(path).getroot()
    suites = [root] if root.tag == "testsuite" else root.findall("testsuite")
    for suite in suites:
        for case in suite.iter("testcase"):
            totals["tests"] += 1
            if case.find("skipped") is not None:
                totals["skipped"] += 1
            elif case.find("failure") is not None or case.find("error") is not None:
                totals["failures"] += 1
                failed.append(f"{case.get('classname', '')} › {case.get('name', '')}")

passed = totals["tests"] - totals["failures"] - totals["skipped"]
lines = [f"### {title}", "", "| Passed | Failed | Skipped |", "|---:|---:|---:|",
         f"| {passed} | {totals['failures']} | {totals['skipped']} |", ""]
if failed:
    lines += ["Failed:", ""] + [f"- {name}" for name in failed[:50]] + [""]
if not files:
    lines += ["No results found (the run stopped before the tests)."]
summary = os.environ.get("GITHUB_STEP_SUMMARY")
text = "\n".join(lines) + "\n"
if summary:
    with open(summary, "a", encoding="utf-8") as out:
        out.write(text)
print(text)
