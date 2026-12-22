#!/bin/bash
# Times a branch and this one on the same machine and fails when this one is slower.
# See docs/Performance.md, section 4.
#
#   perf/bench-compare.sh <branch or commit> [extra Gradle arguments]
#
# The other branch is checked out under build/bench-base and removed at the end (BENCH_KEEP=1 keeps
# it, so the next comparison need not build it again). Only committed work of the other branch is
# timed; this one is timed as it is on disk.
#
# Noise only ever adds time, so each side is judged by its best: this branch repeats a slow case,
# and the other is timed twice a round, keeping the lower. Timed once, a slow moment there would
# hide a slowdown here.
set -u
[ $# -ge 1 ] || { echo "usage: $0 <branch or commit> [gradle arguments]"; exit 2; }
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root" || exit 2
base=$(git rev-parse --verify --quiet "$1^{commit}") || { echo "No such branch or commit: $1"; exit 2; }
shift
other="$root/build/bench-base"
cleanup() {
    git -c core.longpaths=true worktree remove --force "$other" 2>/dev/null
    git worktree prune
}
[ -n "${BENCH_KEEP:-}" ] || trap cleanup EXIT
# Without its own .git, "git -C" there would act on this checkout: never run it then.
if [ ! -f "$other/.git" ] || ! git -C "$other" checkout --quiet --force --detach "$base" 2>/dev/null; then
    cleanup
    git worktree add --quiet --detach "$other" "$base" || exit 2
fi
# Its stored numbers go, so a recording that fails cannot pass for a fresh one.
rm -f "$other"/perf/baselines/jvm/*.json
[ -f local.properties ] && grep '^sdk.dir' local.properties > "$other/local.properties"

time_other() {
    # -PbenchRecord keeps the lower of what is there and what it measures.
    for _ in 1 2; do
        (cd "$other" && ./gradlew --console=plain :app:testGithubDebugUnitTest --tests '*BenchmarkTest' \
            -PbenchRecord "$@")
        if ! ls "$other"/perf/baselines/jvm/*.json >/dev/null 2>&1; then
            echo "The other branch has no benchmarks: only memory and the drift limit are checked."
            return
        fi
    done
}
time_this() {
    ./gradlew --console=plain :app:testGithubDebugUnitTest --tests '*BenchmarkTest' \
        -Pbench "-PbenchBase=$bench_base" "$@"
}
bench_base="$other/perf/baselines/jvm"
command -v cygpath >/dev/null && bench_base=$(cygpath -m "$bench_base")

for round in 1 2; do
    echo "== Round $round: $(git rev-parse --short "$base"), then this branch"
    time_other "$@"
    if time_this "$@"; then echo "== Not slower"; exit 0; fi
done
echo "== Slower in both rounds"
exit 1
