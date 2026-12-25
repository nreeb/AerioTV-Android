"""How long the picture stood still, from the app's own log: feeds.py <file from "adb logcat -d -v epoch">...
Counts stalls and the pauses the app adds on purpose (the resume hold), and overlapping ones once."""
import re, sys

def stood_still(log):
    still = []; stall = hold = last = None
    for l in log:
        m = re.match(r'\s*([\d.]+)', l)
        if not m: continue
        last = float(m[1])
        if '[STALL] at' in l: stall = stall or last
        elif '[STALL] recovered' in l and stall: still.append((stall, last)); stall = None
        elif 'resume gate armed' in l: hold = hold or last
        elif 'resume gate released' in l and hold: still.append((hold, last)); hold = None
    still += [(x, last) for x in (stall, hold) if x]
    frozen = end = 0
    for a, b in sorted(still): frozen += max(0, b - max(a, end)); end = max(end, b)
    return frozen

if __name__ == '__main__':
    for f in sys.argv[1:]:
        log = open(f, errors='replace').read().splitlines(); n = lambda q: sum(q in l for l in log)
        print(f'{f}: stalls {n("[STALL] at")}, picture standing still {stood_still(log):.0f} s in all, holds {n("resume gate armed")}, '
              f'holds skipped as too slow {n("resume gate skipped")}, stalls ignored as too slow {n("feed below real time")}, first frames {n("press->firstFrame")}')
