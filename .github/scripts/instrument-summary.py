#!/usr/bin/env python3
"""Reads `am instrument -r` output: prints a Markdown table (for the job summary),
writes a JUnit XML file, and exits 1 unless every test passed.

Usage: instrument-summary.py <instrument.txt> <device-name> <junit.xml>
"""
import os
import re
import sys
from xml.sax.saxutils import escape, quoteattr

src, device, junit = sys.argv[1], sys.argv[2], sys.argv[3]
text = open(src, encoding="utf-8", errors="replace").read()

tests = []          # dicts: cls, name, status, stack
current = {}
for line in text.splitlines():
    m = re.match(r"INSTRUMENTATION_STATUS: (\w+)=(.*)", line)
    if m:
        key, value = m.groups()
        current[key] = value
        continue
    m = re.match(r"INSTRUMENTATION_STATUS_CODE: (-?\d+)", line)
    if m:
        code = int(m.group(1))
        if code != 1 and "test" in current:
            status = {0: "passed", -1: "error", -2: "failed", -3: "skipped", -4: "skipped"}.get(code, "error")
            tests.append({"cls": current.get("class", "?"), "name": current["test"], "status": status,
                          "stack": current.get("stack", "")})
        current = {}
        continue
    # Stack traces run over several lines after "stack=".
    if current.get("stack") is not None and not line.startswith("INSTRUMENTATION_"):
        current["stack"] += "\n" + line

crashed = "INSTRUMENTATION_FAILED" in text or "Process crashed" in text or not re.search(r"^(OK|FAILURES!!!)", text, re.M)
passed = sum(t["status"] == "passed" for t in tests)
failed = [t for t in tests if t["status"] in ("failed", "error")]
skipped = sum(t["status"] == "skipped" for t in tests)

out = [f"### Media server end-to-end: {device}", "",
       f"{passed} passed, {len(failed)} failed, {skipped} skipped" + (" — **the run did not finish**" if crashed else ""), "",
       "| Test | Result |", "|---|---|"]
icon = {"passed": "✅ passed", "failed": "❌ failed", "error": "❌ error", "skipped": "⏭️ skipped"}
for t in tests:
    out.append(f"| `{t['name']}` | {icon[t['status']]} |")
for t in failed:
    first = "\n".join(t["stack"].strip().splitlines()[:12])
    out += ["", f"<details><summary>{t['name']}</summary>", "", "```", first, "```", "</details>"]
summary = "\n".join(out) + "\n"
print(summary)
path = os.environ.get("GITHUB_STEP_SUMMARY")
if path:
    with open(path, "a", encoding="utf-8") as f:
        f.write(summary)

with open(junit, "w", encoding="utf-8") as f:
    f.write('<?xml version="1.0" encoding="UTF-8"?>\n')
    f.write(f'<testsuite name={quoteattr("media-e2e-" + device)} tests="{len(tests)}" '
            f'failures="{len(failed)}" skipped="{skipped}">\n')
    for t in tests:
        f.write(f'  <testcase classname={quoteattr(t["cls"])} name={quoteattr(t["name"])}>')
        if t["status"] in ("failed", "error"):
            f.write(f'<failure>{escape(t["stack"])}</failure>')
        elif t["status"] == "skipped":
            f.write("<skipped/>")
        f.write("</testcase>\n")
    f.write("</testsuite>\n")

sys.exit(0 if tests and not failed and not crashed else 1)
