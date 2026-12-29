"""compile-check.py <label> <dir> <out>: an update through the app's own updater, from the check to the first start after it, on an emulator.
<dir> has old.apk (0.5.15), new.apk (0.5.16) and its install profiles 0.dm and 1.dm. A made-up GitHub release on this computer offers all of them.
Then: is the app compiled, and how long does it take to start?"""
import json, os, re, subprocess, sys, threading, time
from html import unescape
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
LABEL, DIR, OUT = sys.argv[1:4]; PKG = 'com.aeriotv.android'; os.makedirs(OUT, exist_ok=True); asked = []; lines = []
FILES = {'AerioTV-0.5.16.apk': 'new.apk', 'AerioTV-0.5.16.dm': '0.dm', 'AerioTV-0.5.16.dm-android9': '1.dm'}

class Server(BaseHTTPRequestHandler):
    protocol_version = 'HTTP/1.1'
    def do_GET(s):
        name = s.path.split('/')[-1]; asked.append(name)
        if name == 'latest':
            b = json.dumps({'tag_name': 'v0.5.16', 'body': 'Test', 'prerelease': False, 'assets': [{'name': n, 'size': os.path.getsize(f'{DIR}/{f}'),
                'state': 'uploaded', 'browser_download_url': f'http://10.0.2.2:8099/{n}'} for n, f in FILES.items()]}).encode(); t = 'application/json'
        elif name in FILES: b = open(f'{DIR}/{FILES[name]}', 'rb').read(); t = 'application/octet-stream'
        else: s.send_error(404); return
        s.send_response(200); s.send_header('Content-Type', t); s.send_header('Content-Length', str(len(b))); s.end_headers(); s.wfile.write(b)
    def log_message(s, *a): pass

def adb(*a, text=True, timeout=300):
    r = subprocess.run(['adb', *a], capture_output=True, timeout=timeout); return r.stdout.decode(errors='replace').replace('\r', '') if text else r.stdout
def sh(c): return adb('shell', c)
def say(*a): s = ' '.join(map(str, a)); lines.append(s); print(s, flush=True); open(f'{OUT}/{LABEL}.txt', 'w').write('\n'.join(lines) + '\n')
def shot(n): open(f'{OUT}/{LABEL}-{n}.png', 'wb').write(adb('exec-out', 'screencap', '-p', text=False))
def nodes():
    sh('rm -f /sdcard/u.xml; uiautomator dump /sdcard/u.xml'); out = []
    for m in re.finditer(r'<node ([^>]*)>', adb('exec-out', 'cat', '/sdcard/u.xml')):
        a = dict(re.findall(r'([\w-]+)="([^"]*)"', m[1])); b = [int(v) for v in re.findall(r'\d+', a.get('bounds', ''))]
        if len(b) == 4: out.append((unescape(a.get('text') or a.get('content-desc') or ''), (b[0] + b[2]) // 2, (b[1] + b[3]) // 2, a.get('package', '')))
    return out
def stop(why):
    say('STOPPED:', why); shot('stopped'); say(*[n[0] for n in nodes() if n[0]]); say('asked the server for', asked); open(f'{OUT}/{LABEL}.log', 'w').write(adb('logcat', '-d')); sys.exit(1)
def tap(names, wait, own=True, passing=()):
    """Taps the first of [names]. Anything in [passing] is in the way and is tapped too."""
    end = time.time() + wait
    while time.time() < end:
        ns = nodes()
        for q in (*names, *passing):
            hit = [n for n in ns if n[0] == q and (n[3] == PKG) == (own or q in passing)]
            if hit:
                sh(f'input tap {hit[-1][1]} {hit[-1][2]}'); time.sleep(2)
                if q in names: return
                break
        else: time.sleep(1)
    stop(f'{names} not on screen')
def version(): return (re.findall(r'versionName=(\S+)', sh(f'dumpsys package {PKG}')) or [''])[0]
def compiled():
    size = sum(int(l.split()[4]) for l in sh(f"find /data/app -path '*{PKG}*' -name '*.odex' -exec ls -l {{}} \\;").splitlines() if len(l.split()) > 4)
    d = sh('dumpsys package dexopt'); open(f'{OUT}/{LABEL}-dexopt.txt', 'w').write(d); i = d.find(f'[{PKG}]'); st = re.findall(r'\[(?:status|reason)=[^]]*\]', d[i:i + 600]) if i >= 0 else []
    return f'compiled code {size / 1e6:.2f} MB, Android says {" ".join(st[:2])}'
def starts():
    ms = []
    for _ in range(11):
        sh(f'am force-stop {PKG}'); time.sleep(3); m = re.search(r'TotalTime: (\d+)', sh(f'am start -W -n {PKG}/.MainActivity')); ms.append(int(m[1]) if m else 0); time.sleep(4)
    ms = ms[1:]; return f'ten cold starts {ms}, middle {sorted(ms)[5]} ms'   # the first one after an install does work of its own

# The files go over the emulator's own network: adb's forwarding cuts a large answer short on Android 9.
threading.Thread(target=ThreadingHTTPServer(('0.0.0.0', 8099), Server).serve_forever, daemon=True).start()
adb('root'); time.sleep(4); adb('wait-for-device'); adb('reverse', 'tcp:8099', 'tcp:8099')
say(f'{LABEL}: Android {sh("getprop ro.build.version.release").strip()} (API {sh("getprop ro.build.version.sdk").strip()}), root: {"uid=0" in sh("id")}')
if 'Success' not in adb('install', '-g', f'{DIR}/old.apk'): stop('the old version did not install')
sh(f'appops set {PKG} REQUEST_INSTALL_PACKAGES allow'); adb('logcat', '-G', '16M'); adb('logcat', '-c'); sh(f'am start -W -n {PKG}/.MainActivity')
tap(['Download'], 150, passing=('Skip for now', 'Got it', 'Done')); tap(['Install'], 120); shot('android-asks'); t0 = time.time()
tap(['Update', 'UPDATE', 'Install', 'INSTALL'], 60, own=False)
while version() != '0.5.16':
    if time.time() - t0 > 240: stop('still on ' + version())
    time.sleep(.5)
say(f'updated from inside the app, {time.time() - t0:.0f} s after Android asked; files the app downloaded: {", ".join(a for a in dict.fromkeys(asked) if a != "latest")}')
quiet = time.time()
while time.time() - quiet < 10 and time.time() - t0 < 400:   # Android can report the new version before it has compiled it
    if sh('pidof dex2oat dex2oat32 dex2oat64').strip(): quiet = time.time()
    time.sleep(.5)
say(f'Android was done {quiet - t0:.0f} s after it asked'); shot('updated'); say('after the update:', compiled()); say('after the update:', starts())
open(f'{OUT}/{LABEL}.log', 'w').write(adb('logcat', '-d'))
