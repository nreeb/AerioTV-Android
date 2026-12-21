# Device benchmark baselines

One file per device, `<device>.json`, written by `perf/device-bench.py record` and read by
`compare` (docs/Performance.md, "Device benchmarks").

The committed files come only from the fork's emulator runner (`tv_api34.json`,
`phone_api34.json`): run its Device benchmarks workflow by hand with "record" on, then commit the
files it uploads. Record from two or more runs of the same build, so the file also holds how far
identical runs differ (`spread`). Never record them from your own device, and never raise a number to make a
change pass. Until a device has a file here, `compare` fails for it and says to record one.
