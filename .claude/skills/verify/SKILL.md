---
name: verify
description: Check a change before calling it done, committing or opening a PR. Runs the style check and unit tests with short output, and covers Gradle setup failures.
---
# Verify a change

```bash
bash scripts/verify.sh                        # style check, unit tests for both flavors
bash scripts/verify.sh --quick                # github flavor only, while iterating
bash scripts/verify.sh --tests '*GuideMerge*' # matching tests only
```

The first build takes several minutes. Use a long timeout or run it in the background. Output is
short by design; the full log is `build/verify.log`. Search that log rather than reading it whole.

The script does not run Android lint, R8 or anything on a device. For a change to `proguard-rules.pro`,
serialization or reflection, also run `./gradlew :app:assembleGithubRelease`.

## What not to run by habit
CI runs the unit tests, coverage, timing comparison and lint on every pull request into EnhancedMain,
and the emulator smoke test after a merge. The Device benchmarks workflow is optional: it holds the
emulator runner for over two hours, so start it only when a person asks. See the performance skill.

## Setup failures
- Gradle runs on JDK 21. Set `JAVA_HOME` to one.
- SDK location not found: set `ANDROID_HOME`, or add `sdk.dir` to `local.properties`. New git
  worktrees do not have that file.
- "Unable to establish loopback connection" on Windows: set
  `JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=<a short folder path that exists>`.
- Kotlin daemon fails to start: set
  `VERIFY_GRADLE_ARGS=-Pkotlin.compiler.execution.strategy=in-process`.
