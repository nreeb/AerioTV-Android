"""Before/after check of a ledger item on the emulator, on the app as built: nothing is added to it.

drive.py refresh <label> <apk> <out>   background refresh, with the made-up channels of live.py (port 8092)
drive.py startup both <apk-dir> <out>    cold starts counted, before-startup.apk and after-startup.apk in turn (port 8092)
drive.py cold both <apk-dir> <out>       time and main thread work of cold starts, both builds in turn (port 8094)
drive.py learn both <apk-dir> <out>       is a start buffer learned from silences that did not stop the picture (port 8092)
drive.py logos <label> <apk> <out>      channel logos whose server was down for a moment, on the TV emulator (port 8092)
drive.py backsearch <label> <apk> <out> a movie search, a title, and Back, on a TV (port 8094)
drive.py moved <label> <apk> <out>      reminders whose shows move in the next guide, on a TV (port 8092)
drive.py guidesave <label> <apk> <out>  how long the guide of 7894 channels takes to store, on a TV (port 8092)
drive.py relearn <label> <apk> <out>    a learned start buffer that has expired, and then a short stall (port 8092)
drive.py gone <label> <apk> <out>       a group whose channels are gone for a while, in Manual order (port 8092)
drive.py similar <label> <apk> <out>    a new group in Manual order, with the option off and on (port 8092)
drive.py remap <label> <apk> <out>      moving through the guide after the server renumbered its programs, on the TV emulator (port 8094)
drive.py timezone <label> <apk> <out>   times in a place whose clock rules changed, on a device with the old ones (port 8092)
drive.py late <label> <apk> <out>       a channel whose server sends nothing for its first 20 s (port 8092)
drive.py tiles <label> <apk> <out>      Multiview with a server that sends nothing for its first 20 s (port 8092)
drive.py bursty both <apk-dir> <out>      live channels that go silent and catch up, and one too slow (port 8092)
drive.py rows <label> <apk> <out>       Up and Down between the rows of a TV show page, on the TV emulator (port 8094)
drive.py digits <label> <apk> <out>     a five digit channel number typed on the TV remote (port 8092)
drive.py scan all <apk-dir> <out>       changing group in a movie library of 130,000 titles (port 8094)
drive.py art <label> <apk> <out>        one page of the background artwork search, 133,000 movies (port 8094)
drive.py library <label> <apk> <out>   movie library refresh, with the made-up Dispatcharr of disp.py (port 8094)

The app is driven through its own screens (uiautomator) and read through its own log. The emulator's clock
is moved forward to reach the 6 hour refresh. Results go to <out>/<label>-*.{txt,json,log,png}.

LEDGER_PACKAGE names the app to drive, com.aeriotv.android unless set. That is also the name of the app people use, so
on anything but an emulator the script stops unless another name is set, installs only an APK of that name, and leaves
the clock and Wi-Fi alone."""
import contextlib, json, os, re, sqlite3, subprocess, sys, tempfile, time, urllib.request, zipfile
from html import unescape

from feeds import stood_still

ITEM, LABEL, APK, OUT = sys.argv[1:5]
OWN = 'com.aeriotv.android'   # the app people use; its classes keep this name in a build with another package
PKG = os.environ.get('LEDGER_PACKAGE') or OWN
lines = []

def of_package(apk):
    """Whether the APK's manifest holds PKG as a whole string. Every build holds OWN, in its class names."""
    try: m = zipfile.ZipFile(apk).read('AndroidManifest.xml')
    except (OSError, KeyError, zipfile.BadZipFile): return False
    return PKG.encode() + b'\0' in m or PKG.encode('utf-16-le') + b'\0\0' in m

def adb(*a, timeout=120, text=True):
    if REAL and a[0] == 'install' and not of_package(a[-1]): sys.exit(f'{a[-1]} is not {PKG}. Not installed on a real device.')
    try: r = subprocess.run(['adb', *a], capture_output=True, timeout=timeout)
    except subprocess.TimeoutExpired: return '' if text else b''
    return r.stdout.decode(errors='replace').replace('\r', '') if text else r.stdout

def sh(cmd, **k): return adb('shell', cmd, **k)

REAL = False
REAL = not (sh('getprop ro.boot.qemu').strip() == '1' or sh('getprop ro.kernel.qemu').strip() == '1' or sh('getprop ro.hardware').strip() in ('ranchu', 'goldfish'))
if REAL and PKG == OWN: sys.exit(f'Not an emulator, and {OWN} is the app people use. Set LEDGER_PACKAGE to a test build.')

def say(*a):
    s = ' '.join(str(x) for x in a); lines.append(s); print(s, flush=True)
    open(f'{OUT}/{LABEL}-{ITEM}.txt', 'w').write('\n'.join(lines) + '\n')

# The laptop's own ports, so that another run of these scripts on it is not in the way. The device keeps 8092 and 8094.
# Windows lets two servers listen on one port, so there a taken port is an error in disp.py, live.py and vod.py.
SHIFT = int(os.environ.get('LEDGER_PORT_SHIFT', '0'))
def ctl(port, path):
    with urllib.request.urlopen(f'http://127.0.0.1:{port + SHIFT}/ctl/{path}', timeout=10) as r: return r.read().decode()

def in_front():
    """Whether the test app is the one on screen. Someone's own TV can show anything else: their pictures, names, messages."""
    return any(PKG + '/' in l for l in sh('dumpsys activity activities').splitlines() if 'ResumedActivity' in l)

def shot(name):
    """The picture is taken first, so that asking what is in front does not delay it, and is dropped if it is not the test app."""
    b = adb('exec-out', 'screencap', '-p', text=False)
    if b and REAL and not in_front(): return say(f'  {name}: the test app is not in front, so no picture is kept')
    if b: open(f'{OUT}/{LABEL}-{name}.png', 'wb').write(b)

NOW = os.environ.get('LEDGER_READER', ''); now_works = None
def screen():
    """The screen as the reader sees it at once, or, without the reader, once nothing moves any more."""
    global now_works
    if NOW and now_works is None: adb('push', NOW, '/data/local/tmp/now.jar')
    if NOW and now_works is not False:
        x = sh('CLASSPATH=/data/local/tmp/now.jar:/system/framework/android.test.runner.jar:/system/framework/uiautomator.jar app_process /system/bin ScreenNow 2>&1')
        if '<node' in x: now_works = True; return x
        if now_works is None: now_works = False; say('  the quick screen reader does not work here:', x[-300:])
    sh('rm -f /sdcard/u.xml; uiautomator dump /sdcard/u.xml'); return adb('exec-out', 'cat', '/sdcard/u.xml')

setups = 0   # how many times the emulator's own setup window came over the app
def nodes():
    global setups
    for k in range(4):
        x = screen()
        # A TV emulator's own setup window, which can come over the app at any time. Back closes it. When the home screen
        # itself came to the front it opens it again, so then the app is brought back, as it was.
        if '"Set up Google TV"' in x and '"Cancel"' in x:
            setups += 1; say('  the emulator put its own setup window on top,', 'brought the app back' if k else 'closed it')
            if k: launch()
            else: key('BACK')
            time.sleep(2); continue
        if '<node' in x: break
        time.sleep(1)
    out = []
    for m in re.finditer(r'<node ([^>]*)>', x):
        a = dict(re.findall(r'([\w-]+)="([^"]*)"', m[1])); b = [int(v) for v in re.findall(r'-?\d+', a.get('bounds', ''))]
        if len(b) == 4: out.append({'text': unescape(a.get('text', '')), 'desc': unescape(a.get('content-desc', '')), 'cls': a.get('class', ''), 'focused': a.get('focused') == 'true', 'x': (b[0]+b[2])//2, 'y': (b[1]+b[3])//2})
    return out

def own_log():
    """The log for a file: on a real device the test app's lines only, because the rest is about what its owner does."""
    p = pid() if REAL else ''
    return adb('logcat', '-d', '--pid', p.split()[0]) if p else '' if REAL else adb('logcat', '-d')

def stop(why):
    say('STOPPED:', why)
    if REAL and not in_front(): say('  the test app is not in front, so nothing of the screen or the log is kept'); sys.exit(1)
    shot(f'{ITEM}-stopped')
    for n in nodes() if not REAL or in_front() else []:
        if n['text'] or n['desc'] or 'EditText' in n['cls']: say('  ', n['x'], n['y'], n['cls'].split('.')[-1], repr(n['text'][:90]), repr(n['desc'][:60]))
    open(f'{OUT}/{LABEL}-{ITEM}-stopped.log', 'w').write(own_log()); sys.exit(1)

def find(*names, wait=20, last=False):
    end = time.time() + wait
    while True:
        ns = nodes()
        for q in names:
            hit = [n for n in ns if q in (n['text'], n['desc'])]
            if hit: return hit[-1 if last else 0]
        if time.time() > end: return None
        time.sleep(1)

def tap(*names, wait=20, need=True, last=False):
    n = find(*names, wait=wait, last=last)
    if not n:
        if need: stop(f'{names} not on screen')
        return False
    sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(1.5); return True

TV = 'leanback' in sh('pm list features')
W, H = (int(v) for v in re.findall(r'(\d+)x(\d+)', sh('wm size'))[-1])

def field(label, value):
    """Types into the text field under [label], scrolling the form until it is on screen."""
    for _ in range(6):
        ns = nodes(); lab = [n for n in ns if n['text'] == label]
        ed = [n for n in ns if 'EditText' in n['cls'] and lab and n['y'] > lab[0]['y']]
        if ed:
            e = min(ed, key=lambda n: n['y']); sh(f'input tap {e["x"]} {e["y"]}'); time.sleep(2)
            for _ in range(5):   # a busy emulator drops typed characters, so read the field back
                for i in range(0, len(value), 4): sh(f"input text '{value[i:i+4]}'"); time.sleep(.4)
                time.sleep(1.5); got = next((n['text'] for n in nodes() if 'EditText' in n['cls'] and n['focused']), None)
                if got == value or (got and len(got) == len(value) and not got.strip('\u2022*')):
                    # Back hides the keyboard, but where none is up (the TV) it leaves the form.
                    if 'mInputShown=true' in sh('dumpsys input_method'): sh('input keyevent 4')
                    time.sleep(1.5); return
                say(f'  {label}: typed {value!r}, the field has {got!r}; again')
                sh('input keyevent 123 ' + '67 ' * 60); time.sleep(1.5)
            stop(f'could not type into {label}')
        sh(f'input swipe {W//2} {H*7//10} {W//2} {H*45//100} 400'); time.sleep(1)
    stop(f'no field under {label}')

def pid(): return sh(f'pidof {PKG}').strip()
def launch(): sh(f'am start -W -n {PKG}/{OWN}.MainActivity')
crashes = 0

def open_app(tab, port=8092):
    """Cold start until [tab] is on screen; returns when it was opened. The parent's main sometimes crashes while
    starting (its pull request 217): that is saved and counted, and the app is opened again."""
    global crashes
    for _ in range(8):
        sh(f'am force-stop {PKG}'); ctl(port, 'reset'); adb('logcat', '-c'); t0 = time.time(); launch(); again = REAL
        while time.time() - t0 < 120:
            # A real TV's home screen can come in front just after the app opened. The app is then opened once more, and that is said.
            if again and time.time() - t0 > 8:
                again = False
                if not in_front(): say('  the home screen came in front, so the app was opened once more'); t0 = time.time(); launch()
            c = adb('logcat', '-b', 'crash', '-d')
            if 'FATAL' in c and PKG in c: break
            if find(tab, wait=0) and (not REAL or in_front()): return t0   # the home screen of a Google TV has a Movies tab too
            time.sleep(1)
        else: stop(f'{tab} did not come up')
        crashes += 1; say(f'  crashed while starting (crash {crashes} so far), opened again'); open(f'{OUT}/{LABEL}-{ITEM}-startup-crash-{crashes}.txt', 'w').write(c)
    stop('crashed on every start')

def now(): return int(sh('date +%s').strip())

def forward(seconds):
    """Moves the clock. Root where the image allows it, else the system's own time service."""
    if REAL: stop('the clock is not moved on a real device')
    t = now() + seconds
    sh(f'date @{t}')
    if abs(now() - t) > 60: sh(f'cmd alarm set-time {t}000')
    if abs(now() - t) > 60:
        up = int(float(sh('cat /proc/uptime').split()[0]) * 1000)
        sh(f'cmd time_detector set_time_state_for_tests --elapsed_realtime {up} --unix_epoch_time {t}000 --user_should_confirm_time false')
    if abs(now() - t) > 60: stop('the clock could not be moved: ' + sh(f'cmd alarm set-time {t}000 2>&1')[:300])

def install():
    if not REAL: sh('settings put global auto_time 0'); adb('root'); time.sleep(3); adb('wait-for-device')
    for p in (8092, 8094): adb('reverse', f'tcp:{p}', f'tcp:{p + SHIFT}')
    adb('uninstall', PKG)
    for _ in range(3):
        if 'Success' in adb('install', '-g', APK, timeout=900): break
        time.sleep(10)
    else: stop('the APK did not install')
    sh(f'cmd package compile -m speed -f {PKG}', timeout=400)
    for _ in range(18):
        m = re.search(r'([\d.]+)% TOTAL', sh('dumpsys cpuinfo'))
        if m and float(m[1]) < 50: break
        time.sleep(10)
    adb('logcat', '-G', '16M'); adb('logcat', '-c'); launch()
    say(f'{LABEL}: {sh("getprop ro.product.model").strip()}, Android {sh("getprop ro.build.version.release").strip()} (API {sh("getprop ro.build.version.sdk").strip()}), {W}x{H}, root: {"yes" if "uid=0" in sh("id") else "no"}')
    if REAL:   # as in open_app: the home screen can come in front just after the app was opened, or somebody took the remote
        time.sleep(8)
        if not in_front(): say('  something else came in front, so the app was opened once more'); launch(); time.sleep(8)
        if not in_front(): stop('something else is in front again, so somebody may be using the TV')
    # The TV's tab bar does not answer to touch, so there the server is added from the welcome screen.
    if TV: tap('Connect a Server', wait=60); time.sleep(2); shot('tv-server-types')
    else: tap('Skip for now', wait=60); tap('Settings', last=True); tap('Add Playlist')

def asked_for(port, path):
    """Waits until the app has asked the made-up server for [path], which says the form was sent."""
    for _ in range(30):
        if any(e['path'] == path for e in json.loads(ctl(port, 'log'))): return
        time.sleep(2)
    stop(f'the app never asked for {path}')

def app_log(tag, since=''): return [l for l in adb('logcat', '-d', '-s', tag).splitlines() if tag in l and since in l]
def short(l): return re.sub(r'^(\S+ \S+)\s+\d+\s+\d+ (\w) ', r'\1 \2 ', l)[:230]

# ---------------------------------------------------------------- background refresh

def job():
    """WorkManager's current job for this app, and the namespace flag where the system has one."""
    d = sh('dumpsys jobscheduler'); ids = [int(m[1]) for m in re.finditer(r'JobStatus\{[^}]*?u0a\d+/(\d+)[^}]*' + re.escape(PKG) + r'/androidx', d)]
    if not ids: ids = [int(m) for m in re.findall(r'JOB (?:@?[\w.]+:)?#?(?:@?[\w.]+:)?u0a\d+/(\d+):[^\n]*' + re.escape(PKG) + r'/androidx', d)]
    return max(ids) if ids else None

def play_channel(n):
    tap('Live TV', last=True); time.sleep(3)
    if not tap(f'Channel {n}', need=False): tap(f'Channel {n} v2', f'Channel {n} v3', f'Channel {n} v4')
    time.sleep(12)

def four_refreshes(how):
    open_app('Live TV'); tap('Live TV', last=True); time.sleep(3)
    if how in ('watched', 'playing'):
        c = next((n for n in nodes() if re.match(r'Channel 2( v\d+)?$', n['text'])), None)
        if not c: stop('no Channel 2 to play')
        sh(f'input tap {c["x"]} {c["y"]}'); time.sleep(12); shot(f'{how}-1-playing')
    if how == 'watched':
        # The controls hide before a screen dump finds Close, so its place at the top left is tapped blind.
        for i in range(8):
            if 'state=PLAYING' not in sh('dumpsys media_session'): break
            if i < 5: sh(f'input tap {W//2} {H*62//100}; sleep 0.5; input tap {W//12} {H*95//1000}'); time.sleep(3 + i)
            else: sh('input keyevent 4'); time.sleep(3); tap('Close', wait=4, need=False)
        time.sleep(2); shot(f'{how}-2-stopped')
        if 'state=PLAYING' in sh('dumpsys media_session'): stop('playback did not stop')
    if how != 'playing': sh('input keyevent 3')
    time.sleep(3); ctl(8092, 'reset'); ctl(8092, 'change'); adb('logcat', '-c'); p0 = pid(); ran = 0
    for _ in range(4):
        forward(6*3600 + 300)
        if how == 'killed': sh(f'am kill {PKG}'); time.sleep(1.5)
        j = job()
        if j is None: say('  no refresh job is scheduled'); continue
        r = sh(f'cmd jobscheduler run -f -n androidx.work.systemjobscheduler {PKG} {j} 2>&1')
        if 'unning job' not in r: r = sh(f'cmd jobscheduler run -f {PKG} {j} 2>&1')
        ran += 'unning job' in r
        if 'unning job' not in r: say('  job run said:', r.strip()[:160])
        time.sleep(8)
    log = json.loads(ctl(8092, 'log')); got = [l for l in app_log('PlaylistRefreshWorker')]
    open(f'{OUT}/{LABEL}-{how}.json', 'w').write(json.dumps(log, indent=1))
    open(f'{OUT}/{LABEL}-{how}.log', 'w').write('\n'.join(got) + '\n')
    ok = sum('Background refresh OK' in l or 'EPG cache is fresh' in l for l in got); held = sum('deferring background refresh' in l for l in got)
    say(f'{LABEL} / {how}: refresh times {ran}, refreshed {ok}, put off {held}, playlist downloads {sum(e["path"] == "/list.m3u" for e in log)}, same process {"yes" if p0 == pid() else "no"}')
    for l in got: say('   ', short(l))
    if how == 'playing': shot('playing-2-after'); say('    still playing:', 'state=PLAYING' in sh('dumpsys media_session'))

def reopen():
    ctl(8092, 'reset'); ctl(8092, 'delay?s=8'); adb('logcat', '-c'); launch(); time.sleep(3); shot('reopened-1-at-once'); time.sleep(15); shot('reopened-2-later'); ctl(8092, 'delay?s=0')
    for l in adb('logcat', '-d').splitlines():
        if '[REFRESH] resume' in l: say('   ', short(l))

def add_playlist(guide=False):
    """With [guide] the made-up guide too: the app does not read its address from the playlist."""
    for name in ('Other source types', 'M3U Playlist'):   # on Android 16 the page can still scroll when the tap lands
        was = None
        for _ in range(10):
            n = find(name)
            if n and was == (n['x'], n['y']): break
            was = n and (n['x'], n['y']); time.sleep(1)
        tap(name)
    field('Name', 'Test'); field('M3U URL', 'http://127.0.0.1:8092/list.m3u')
    if guide: field('EPG URL (Optional)', 'http://127.0.0.1:8092/guide.xml')
    for _ in range(4):
        if tap('Test Connection', wait=1, need=False): break
        sh(f'input swipe {W//2} {H*7//10} {W//2} {H*3//10} 300'); time.sleep(1)
    asked_for(8092, '/list.m3u'); time.sleep(20); shot('playlist-added')
    if guide: asked_for(8092, '/guide.xml'); time.sleep(20)

def refresh():
    install(); add_playlist()
    four_refreshes('opened'); four_refreshes('watched'); reopen(); four_refreshes('killed')
    if LABEL != 'before': four_refreshes('playing')

# ---------------------------------------------------------------- crash while starting

def cold_starts(build, n, tally):
    """Puts [build] over the installed one, keeping the playlist, and opens the app cold n times."""
    if 'Success' not in adb('install', '-r', '-g', f'{APKS}/{build}-startup.apk', timeout=400): stop(f'{build} did not install over the other build')
    sh(f'cmd package compile -m speed -f {PKG}', timeout=400); launch(); time.sleep(40)
    for i in range(n):
        sh(f'am force-stop {PKG}'); time.sleep(1); adb('logcat', '-c'); t0 = time.time(); launch(); end = None
        while time.time() - t0 < 90 and not end:
            c = adb('logcat', '-b', 'crash', '-d')
            if 'FATAL' in c and PKG in c: end = 'crashed'
            elif find('Live TV', wait=0): end = 'opened'
            else: time.sleep(1)
        end = end or 'neither'; t = tally.setdefault(build, {}); t[end] = t.get(end, 0) + 1
        if end != 'opened': shot(f'{build}-{end}-{t[end]}'); open(f'{OUT}/{build}-{end}-{t[end]}.txt', 'w').write(c)
        say(f'{build} start {sum(t.values())}: {end} after {time.time() - t0:.0f} s')

def startup():
    global APK, APKS
    APKS = APK; APK = f'{APKS}/before-startup.apk'; tally = {}
    # With a Dispatcharr playlist the crash is far more common than with an M3U one, so fewer starts tell more.
    add_dispatcharr()
    for build, n in (('before', 10), ('after', 10), ('before', 10), ('after', 10)): cold_starts(build, n, tally); say('so far:', json.dumps(tally))

# ---------------------------------------------------------------- work on the main thread at start

def cold():
    """Cold starts of both builds in turn, ten at a time, on one saved playlist of 7800 channels. Nothing reads the
    screen while a start is timed. [main] is the processor time of the app's main thread 25 s after the start."""
    global APK
    apks = APK; APK = f'{apks}/before-cold.apk'; got = {'before': [], 'after': []}; crashed = {'before': 0, 'after': 0}
    add_dispatcharr('sweep: generation'); time.sleep(120)
    for build in ('before', 'after', 'before', 'after'):
        if 'Success' not in adb('install', '-r', '-g', f'{apks}/{build}-cold.apk', timeout=400): stop(f'{build} did not install over the other build')
        sh(f'cmd package compile -m speed -f {PKG}', timeout=400); launch(); time.sleep(60); shot(f'cold-{build}')
        for _ in range(10):
            sh(f'am force-stop {PKG}'); time.sleep(5); adb('logcat', '-c')
            total = re.search(r'TotalTime: (\d+)', sh(f'am start -W -n {PKG}/{OWN}.MainActivity')); time.sleep(25)
            p = pid(); cpu = sh(f'run-as {PKG} cat /proc/{p}/task/{p}/schedstat').split() if p else []; time.sleep(10)
            log = adb('logcat', '-d'); c = adb('logcat', '-b', 'crash', '-d')
            if 'FATAL' in c and PKG in c: crashed[build] += 1; say(f'{build}: crashed while starting'); continue
            launched = next((short(l) for l in log.splitlines() if '[LAUNCH]' in l), 'no [LAUNCH] line')
            # Only the app's own lines: other processes report skipped frames too.
            skipped = [int(m[1]) for l in log.splitlines() for m in [re.search(r'Skipped (\d+) frames', l)] if m and f' {p} ' in l]
            chan = re.search(r'channels \+(\d+)ms', launched); one = {'TotalTime': int(total[1]) if total else None, 'main': int(cpu[0]) // 10**6 if cpu and cpu[0].isdigit() else None, 'channels': int(chan[1]) if chan else None, 'skipped': sum(skipped)}
            got[build].append(one); say(f'{build} start {len(got[build])}: {one} skipped {skipped}; {launched}')
    for build, runs in got.items():
        for k in ('TotalTime', 'main', 'channels', 'skipped'):
            v = sorted(x[k] for x in runs if x[k] is not None)
            say(f'{build} / {k}: middle {v[len(v) // 2] if v else None}, {v[0] if v else None} to {v[-1] if v else None}, {len(v)} starts, {crashed[build]} crashed')

# ---------------------------------------------------------------- movie library

def slow_requests():
    return [e for e in json.loads(ctl(8094, 'log')) if e.get('slow')]

def watch(name, t0, limit):
    """Follows the movie library refresh from t0 until it ends, and writes down what it cost."""
    end = first = None; shots = [30, 120]
    while time.time() - t0 < limit:
        time.sleep(3); log = app_log('OnDemandViewModel'); t = time.time() - t0
        if not first and any('page written kind=movies' in l for l in log): first = t
        if shots and t > shots[0]: shot(f'{name}-{shots.pop(0)}s')
        if any('movies sweep: generation' in l and (' complete' in l or 'left open' in l) for l in log): end = t; break
        if t > 60 and any('gate=skipped' in l for l in log): break
    time.sleep(3); shot(f'{name}-end'); log = app_log('OnDemandViewModel'); sl = slow_requests()
    open(f'{OUT}/{LABEL}-{name}.log', 'w').write('\n'.join(l for l in log if '[VOD' in l or 'page' in l) + '\n'); open(f'{OUT}/{LABEL}-{name}.json', 'w').write(ctl(8094, 'log'))
    begun = any('movies sweep: generation' in l and 'to walk' in l for l in log)
    say(f'{LABEL} / {name}: ' + (f'library refresh ended after {end:.0f} s' if end else f'refresh still running after {limit} s' if begun else 'no library refresh needed') + (f', first movies stored after {first:.0f} s' if first else ', no new movies stored') + f'; requests to the {SLOW} silent groups: {len(sl)}, waited {sum(e.get("gone", e["t"]) - e["t"] for e in sl):.0f} s in all')
    for l in log:
        if re.search(r'movies sweep:|sweep (in)?complete|launch cadence|background sweep:|timed out;|page failed', l): say('   ', short(l))

def one_launch(k, limit):
    t0 = open_app('Movies', 8094); tap('Movies', last=True); watch(f'launch{k}', t0, limit)

SLOW = 2
def add_dispatcharr(until='movies sweep: generation'):
    """Signs in to the made-up Dispatcharr and returns when the movie library has begun to load."""
    install(); ctl(8094, 'reset')   # so what the build before asked for does not count
    tap('Enter details', 'Continue with Dispatcharr')
    field('Name', 'Test'); field('Server URL', 'http://127.0.0.1:8094'); tap('API Key', wait=5, need=False)
    field('Admin API Key', 'testkey')
    if TV:   # the form scrolls back to whatever has the focus, so go there with the remote
        for _ in range(12):
            if 'Test Connection' in focused()[0]: key('DPAD_CENTER'); break
            key('DPAD_DOWN')
        else: stop(f'the focus never reached Test Connection, it is on {focused()}')
    else:
      for _ in range(12):
        n = find('Test Connection', wait=1)
        # Half off the bottom of the screen it does not take the tap, so scroll until it is well inside.
        if n and n['y'] < H * 9 // 10:
            sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(5)   # a busy emulator can miss a tap, so look again
            if not find('Test Connection', wait=0) or any(e['path'].startswith('/api/accounts/users/me') for e in json.loads(ctl(8094, 'log'))): break
        else: sh(f'input swipe {W//2} {H*7//10} {W//2} {H*3//10} 300'); time.sleep(2)
    asked_for(8094, '/api/accounts/users/me/'); time.sleep(5); shot('signed-in')
    t0 = time.time()
    for _ in range(20):   # the questions after a first Dispatcharr sign-in, all declined, until the library loads
        if any(until in l for l in app_log('OnDemandViewModel')): break
        tap('Not Now', 'Skip', 'Not now', 'Skip for now', 'Continue', wait=0, need=False); time.sleep(3)
    else: stop('the library never started to load')
    return time.time() - t0

def library():
    took = add_dispatcharr()
    say(f'{LABEL}: signed in; the library began to load within {took:.0f} s'); watch('first-load', time.time(), 540)
    for k in range(1, 4): one_launch(k, 540)

# ---------------------------------------------------------------- scans nobody waits for

copied = [None, 0.0]   # the last good copy of the app's database, and when it was taken

COPY = r'''cd databases; look() { stat -c "%n %s %y" aerio.db aerio.db-wal 2>/dev/null; }; a=$(look); rm -f ../cache/l.db-wal; mkdir -p ../cache
cp aerio.db ../cache/l.db; cp aerio.db-wal ../cache/l.db-wal 2>/dev/null; b=$(look); [ -n "$a" ] && [ "$a" = "$b" ] && echo STILL || echo "$b"'''

def take_copy(limit=300):
    """Copies the app's database: first on the device, which takes a second or two, then here. Kept only when neither file
    changed meanwhile, since the app may be saving. Over Wi-Fi a big one takes much longer than the pauses between saves."""
    d = copied[0] or tempfile.mkdtemp(); end = time.time() + limit; r = 'no copy'
    while time.time() < end:
        got = sh(f"run-as {PKG} sh -c '{COPY}'", timeout=120)
        if 'STILL' not in got: r = 'the app kept writing: ' + got.strip()[:150]; time.sleep(2); continue
        for f in os.listdir(d): os.remove(f'{d}/{f}')
        for f in ('l.db', 'l.db-wal'):
            b = adb('exec-out', 'run-as', PKG, 'cat', f'cache/{f}', timeout=600, text=False)
            if b.startswith((b'SQLite format 3', b'\x37\x7f\x06')): open(f'{d}/{f}', 'wb').write(b)
        sh(f'run-as {PKG} rm -f cache/l.db cache/l.db-wal')
        try:
            with contextlib.closing(sqlite3.connect(f'{d}/l.db')) as c: ok = c.execute('PRAGMA quick_check').fetchone()[0]
        except sqlite3.DatabaseError as e: ok = str(e)
        if ok == 'ok': copied[:] = [d, time.time()]; return ''
        r = f'the copy could not be read: {ok}'; time.sleep(2)
    return r

def sql(q, same=0):
    """One query on the app's database, in the form of the sqlite3 command. A TV has no such command, so there the
    files are copied here and read. [same]: a copy of at most so many seconds old will do."""
    r = adb('shell', f'run-as {PKG} sqlite3 databases/aerio.db "{q}" 2>&1', timeout=600).strip()
    if 'sqlite3: ' not in r: return r
    if not (copied[0] and time.time() - copied[1] < same):
        bad = take_copy()
        if bad: return bad
    with contextlib.closing(sqlite3.connect(f'{copied[0]}/l.db')) as c: return '\n'.join('|'.join('' if v is None else str(v) for v in row) for row in c.execute(q))

def published(n, since, limit=120):
    """Device time at which the app says it shows a library of n titles, after [since]."""
    end = time.time() + limit
    while time.time() < end:
        for l in adb('logcat', '-d', '-v', 'epoch', '-s', 'OnDemandViewModel').splitlines():
            m = re.match(r'\s*([\d.]+) .*library published kind=movies n=(\d+)', l)
            if m and int(m[2]) == n and float(m[1]) > since: return float(m[1])
        time.sleep(.5)
    stop(f'a library of {n} titles never showed')

def scan():
    global APK
    apks = APK; APK = f'{apks}/before-scan.apk'
    add_dispatcharr(); watch('first-load', time.time(), 300)
    sh('input keyevent 3'); time.sleep(3); sh(f'am force-stop {PKG}'); time.sleep(2)
    cols = 'playlistKey,kind,itemKey,title,sortKey,bucket,year,rating,ratingValue,posterUrl,category,tmdbId,normTitle,cleanTitle,artKey,payload,generation'
    pick = cols.replace('itemKey', "itemKey||'-'||n", 1).replace('sortKey', "lower(hex(randomblob(6)))||sortKey", 1)
    say('  copying titles:', sql(f"WITH RECURSIVE c(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM c WHERE n<36) INSERT INTO vod_title({cols}) SELECT {pick} FROM vod_title, c WHERE kind='m'") or 'done')
    total, group = (int(sql(f"SELECT count(*) FROM vod_title WHERE kind='m'{w}")) for w in ('', " AND category='Group 03'"))
    say(f'{total} movies in the library, {group} in Group 03')
    if total < 100000: stop('the library was not filled')
    alone, behind = 'Group 03 alone', 'Group 03 one second after All'; got = {}
    for build in ('before', 'between', 'after', 'before', 'between', 'after'):
        if 'Success' not in adb('install', '-r', '-g', f'{apks}/{build}-scan.apk', timeout=400): stop(f'{build} did not install')
        sh(f'cmd package compile -m speed -f {PKG}', timeout=400)
        open_app('Movies', 8094); tap('Movies', last=True); time.sleep(25)
        ns = nodes(); at = {q: next((n for n in ns if n['text'] == q), None) for q in ('All', 'Group 01', 'Group 02', 'Group 03')}
        if not all(at.values()): stop('the group row is not on screen')
        t = lambda q: f'input tap {at[q]["x"]} {at[q]["y"]}'
        for r in range(5):
            for name in (alone, behind):
                sh(t('Group 02')); time.sleep(10); adb('logcat', '-c')
                out = sh((t('All') + '; sleep 1; ' if name == behind else '') + t('Group 03') + '; date +%s.%N')
                if name == behind and build == 'before' and r == 0: time.sleep(1.5); shot(f'{build}-waiting')
                t0 = float(out.split()[-1]); got.setdefault((build, name), []).append(published(group, t0 - .5) - t0); time.sleep(3)
    for (build, name), v in got.items(): say(f'{build} / {name}: shown after (ms, from the tap on Group 03) ' + ', '.join(f'{x * 1000:.0f}' for x in v) + f'; middle {sorted(v)[len(v) // 2] * 1000:.0f}')

def art():
    """The background search for missing artwork in a library of 133,000 movies. Android's own database timing says how long each page took
    (SQLiteTime), so nothing is added to the app. The emulator has no network: the TMDB key is made up and must reach nobody."""
    adb('shell', 'svc wifi disable; svc data disable'); add_dispatcharr(); watch('first-load', time.time(), 300)
    sh('input keyevent 3'); time.sleep(3); sh(f'am force-stop {PKG}'); time.sleep(2)
    cols = 'playlistKey,kind,itemKey,title,sortKey,bucket,year,rating,ratingValue,posterUrl,category,tmdbId,normTitle,cleanTitle,artKey,payload,generation'
    pick = cols.replace('itemKey', "itemKey||'-'||n", 1).replace('sortKey', "lower(hex(randomblob(6)))||sortKey", 1)
    say('  copying titles:', sql(f"WITH RECURSIVE c(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM c WHERE n<36) INSERT INTO vod_title({cols}) SELECT {pick} FROM vod_title, c WHERE kind='m'") or 'done')
    total = int(sql("SELECT count(*) FROM vod_title WHERE kind='m'"))
    if total < 100000: stop(f'only {total} movies')
    # Program Posters on and a key, added to the end of the settings file, which is valid for its format.
    def entry(k, v): e = b'\x0a' + bytes([len(k)]) + k + b'\x12' + bytes([len(v)]) + v; return b'\x0a' + bytes([len(e)]) + e
    with tempfile.TemporaryDirectory() as d:
        open(f'{d}/p', 'wb').write(entry(b'app_behaviors_program_posters_tmdb_enabled', b'\x08\x01') + entry(b'tmdb_api_key', b'\x2a\x04none')); adb('push', f'{d}/p', '/data/local/tmp/p')
    sh(f"chmod 644 /data/local/tmp/p; run-as {PKG} sh -c 'cat /data/local/tmp/p >> files/datastore/aerio_prefs.preferences_pb'")
    sh('setprop log.tag.SQLiteTime VERBOSE'); ms = []
    def pages(): return [round(float(m[1])) for l in adb('logcat', '-d', '-s', 'SQLiteTime').splitlines() if 'id, artKey' in l and (m := re.search(r'took ([\d.]+) ?ms', l))]
    for k in range(5):
        adb('logcat', '-c'); open_app('Movies', 8094); end = time.time() + 120
        while not pages() and time.time() < end: time.sleep(3)
        time.sleep(12); got = pages()   # movies and shows are searched side by side, and there are no shows
        if not got or got == [0]: open(f'{OUT}/{LABEL}-art.log', 'w').write(adb('logcat', '-d')); shot('art-none'); stop(f'the artwork search was not seen: {got}')
        ms.append(max(got)); sh(f'am force-stop {PKG}'); time.sleep(3)
    say(f'{LABEL}: {total} movies; first page of 1,000 titles, five starts of the app: {", ".join(map(str, ms))} ms, middle {sorted(ms)[2]} ms')

# ---------------------------------------------------------------- bursty live channels

def uneven(name, channel, seconds, feeds='feeds'):
    """Plays a channel of live.py for [seconds] and adds up, from the app's own log, how often and how long the picture stood still."""
    open_app('Live TV')
    if TV:   # by its number on the remote
        time.sleep(10); ctl(8092, feeds); key('DPAD_DOWN'); typed(str(channel)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); adb('logcat', '-c'); key('DPAD_CENTER')
    else:
        tap('Live TV', last=True); time.sleep(3); ctl(8092, feeds); adb('logcat', '-c')
        if not tap(f'Channel {channel}', need=False): stop(f'no Channel {channel}')
    t0 = time.time(); shots = [40, seconds - 20]
    while time.time() - t0 < seconds:
        time.sleep(5)
        if shots and time.time() - t0 > shots[0]: shot(f'{name}-{shots.pop(0)}s')
    raw = adb('logcat', '-d', '-v', 'epoch', *(['--pid', pid().split()[0]] if REAL else [])).splitlines()   # on a real device nothing of other apps
    log = [l for l in raw if re.search(r'\[(STALL|HOLDBACK|FEED|TUNE|RECOVER|FAILOVER|PERF)\]|econnect', l)]
    open(f'{OUT}/{LABEL}-{name}.log', 'w').write('\n'.join(log) + '\n'); open(f'{OUT}/{LABEL}-{name}.json', 'w').write(ctl(8092, 'log'))
    frozen = stood_still(log)
    n = lambda q: sum(q in l for l in log)
    first = re.search(r'press->firstFrame (\d+)ms', '\n'.join(log))
    asks = sum(e['path'] == f'/live/{channel}.ts' for e in json.loads(ctl(8092, 'log')))
    if not n('press->firstFrame') and not n('[PERF]'): stop(f'{name}: no picture in the log')
    say(f'{LABEL} / {name}: {seconds} s watched, stalls {n("[STALL] at")}, picture standing still {frozen:.0f} s in all, holds {n("resume gate armed")}, holds skipped as too slow {n("resume gate skipped")}, stalls ignored as too slow {n("feed below real time")}, stream requests {asks}, first picture after {first[1] if first else "?"} ms')
    for l in log:
        if re.search(r'\[STALL\] (at|recovered)|\[HOLDBACK\]', l): say('   ', re.sub(r'^\s*([\d.]+)\s+\d+\s+\d+ (\w) ', lambda m: f'{float(m[1]) - float(log[0].split()[0]):6.1f} {m[2]} ', l)[:260])

def bursty():
    """The app keeps what it learned about a feed per channel, so every pair of plays has a channel of its own. Each
    channel is played twice: first with nothing learned, then again with whatever that build learned from the first."""
    global APK, LABEL
    apks = APK; APK = f'{apks}/before-bursty.apk'; install(); add_playlist()
    for run, (build, channel) in enumerate((('before', 2), ('after', 3), ('after', 5), ('before', 6), ('before', 7), ('after', 8))):
        if 'Success' not in adb('install', '-r', '-g', f'{apks}/{build}-bursty.apk', timeout=400): stop(f'{build} did not install')
        sh(f'cmd package compile -m speed -f {PKG}', timeout=400)
        for play in ('first', 'second'): uneven(f'run{run // 2 + 1}-{build}-{play}', channel, 310)

def learn():
    """Does the app learn a start buffer from silences that did not stop the picture? A channel is opened with 12 s of video in
    hand, which its silences of 9 s do not use up, and then again with 4 s, which they do. A channel of its own for every pair."""
    global APK, LABEL
    apks = APK; APK = f'{apks}/before-learn.apk'; install(); add_playlist()
    for run, (build, channel) in enumerate((('before', 2), ('after', 3), ('after', 4), ('before', 5), ('before', 6), ('after', 7))):
        if 'Success' not in adb('install', '-r', '-g', f'{apks}/{build}-learn.apk', timeout=400): stop(f'{build} did not install')
        sh(f'cmd package compile -m speed -f {PKG}', timeout=400)
        uneven(f'run{run // 2 + 1}-{build}-12s-in-hand', channel, 65, 'feeds?ahead=12'); uneven(f'run{run // 2 + 1}-{build}-then-4s', channel, 130, 'feeds?ahead=4')

# ---------------------------------------------------------------- rows of a TV show page

def focused():
    """The words on the thing that has the remote's focus, and where it is."""
    for _ in range(4):
        x = screen()
        if '<node' in x: break
        time.sleep(1)
    ns = []
    for m in re.finditer(r'<node ([^>]*)>', x):
        a = dict(re.findall(r'([\w-]+)="([^"]*)"', m[1])); b = [int(v) for v in re.findall(r'-?\d+', a.get('bounds', ''))]
        if len(b) == 4: ns.append((a, b))
    hit = [n for n in ns if n[0].get('focused') == 'true']
    if not hit: return 'nothing', None
    f = min(hit, key=lambda n: (n[1][2] - n[1][0]) * (n[1][3] - n[1][1]))[1]
    words = [unescape(a.get('text') or a.get('content-desc') or '') for a, b in ns if b[0] >= f[0] - 2 and b[1] >= f[1] - 2 and b[2] <= f[2] + 2 and b[3] <= f[3] + 2]
    return ' '.join(dict.fromkeys(w for w in words if w))[:60] or 'no words', f

def tab(name):
    """Opens a tab with the remote: up to the tab bar, then sideways until the name has the focus."""
    for _ in range(8):
        w, b = focused()
        if b and b[3] < 200: break
        key('DPAD_UP')
    for _ in range(12):
        w, b = focused(); n = find(name, wait=3)
        if not n: stop(f'no {name} tab')
        if b and b[3] < 200 and b[0] <= n['x'] <= b[2]: key('DPAD_CENTER'); time.sleep(3); return
        key('DPAD_LEFT' if b and n['x'] < (b[0] + b[2]) / 2 else 'DPAD_RIGHT')
    stop(f'the focus never reached the {name} tab, it is on {focused()}')

def key(name, n=1):
    for _ in range(n): sh(f'input keyevent {name}'); time.sleep(.8)

def rows():
    add_dispatcharr('sweep: generation'); time.sleep(20)
    t0 = open_app('TV Shows', 8094); time.sleep(5); tab('TV Shows'); time.sleep(8); shot('rows-shows')
    def page():
        """Opens the show afresh, with the focus on Play as the app puts it there."""
        if not find('Show 1', wait=2): key('BACK'); time.sleep(2)
        tap('Show 1'); time.sleep(7)
        for _ in range(3):
            w, _b = focused()
            if w.startswith('Play'): return
            if w.startswith('Details') or 'Show 1' in w: key('DPAD_CENTER'); time.sleep(5)
            else: key('DPAD_UP')
        shot('rows-page'); say('  page opened with focus on', repr(focused()[0]))
    page(); shot('rows-page'); say(f'{LABEL}: buttons, seasons and episodes on the page:', ', '.join(n['text'] for n in nodes() if n['text'])[:400])
    down = []; up = []
    for rnd in (1, 2, 3):
        for i in range(3):
            page(); key('DPAD_RIGHT', i); a, ab = focused(); key('DPAD_DOWN'); b, bb = focused(); down.append((a, b))
            if rnd == 1: shot(f'rows-down-from-{i + 1}')
            say(f'{LABEL} / round {rnd}: Down from {a!r} at {ab} goes to {b!r} at {bb}')
        for i in range(5):
            page(); key('DPAD_DOWN', 2); key('DPAD_RIGHT', i); a, ab = focused(); key('DPAD_UP'); b, bb = focused(); up.append((a, b))
            if rnd == 1: shot(f'rows-up-from-{i + 1}')
            say(f'{LABEL} / round {rnd}: Up from {a!r} at {ab} goes to {b!r} at {bb}')
    say(f'{LABEL}: the season being shown is Season 1. Down from a button reached it {sum(b == "Season 1" for a, b in down)} of {len(down)} times; Up from an episode reached it {sum(b == "Season 1" for a, b in up)} of {len(up)} times')

# ---------------------------------------------------------------- channel status an account may not read

def status():
    """Plays one channel for 150 s with an account that is not an admin, and counts what the app asks for."""
    add_dispatcharr(); time.sleep(20)
    def play(name):
        open_app('Live TV', 8094); tap('Live TV', last=True); time.sleep(8); ctl(8094, 'reset'); adb('logcat', '-c'); tap('Channel 3'); time.sleep(150); shot(f'status-{name}')
        e = json.loads(ctl(8094, 'log')); n = lambda q: sum(x['path'].startswith(q) for x in e); raw = adb('logcat', '-d').splitlines()
        open(f'{OUT}/{LABEL}-status-{name}.json', 'w').write(json.dumps(e)); open(f'{OUT}/{LABEL}-status-{name}.log', 'w').write('\n'.join(l for l in raw if re.search(r'Dispatcharr|RefusedStatus|AUTH', l)) + '\n')
        say(f'{LABEL} / {name}: 150 s of one channel; status requests {n("/proxy/ts/status")}, refused {sum(bool(x.get("refused")) for x in e)}, key checks {n("/api/core/version")}, warnings to enter a new key {sum("enter a new key" in l for l in raw)}, times the channel was opened {n("/proxy/ts/stream")}')
    play('not-an-admin'); ctl(8094, 'role?admin=1'); play('admin'); ctl(8094, 'role?admin=0')

# ---------------------------------------------------------------- a channel that shows a blackout notice (a feature)

def feedstop():
    """The feed the button picked stops: for half a minute, for good, and without a word from the server."""
    blackout(stops=True)

def blackout(stops=False):
    """The player's menu on a channel whose first streams show a notice, with an account that is not an admin."""
    add_dispatcharr('sweep: generation'); time.sleep(15); BUTTON = 'Blackout detected'
    def play(n):
        open_app('Live TV', 8094); time.sleep(10); ctl(8094, 'reset'); adb('logcat', '-c')
        if TV: key('DPAD_DOWN'); typed(str(n)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER')
        else:
            tap('Live TV', last=True); time.sleep(3)
            for _ in range(6):
                f = find(f'Channel {n}', wait=1)
                if f and f['y'] < H * 8 // 10: break
                sh(f'input swipe {W//2} {H*6//10} {W//2} {H*4//10} 400'); time.sleep(1)
            tap(f'Channel {n}')
        time.sleep(15)
        if not feeds(): stop(f'channel {n} is not playing')
    def feeds(): return [e['path'].rstrip('/')[-3:] for e in json.loads(ctl(8094, 'log')) if e['path'].startswith('/proxy/ts/stream/')]
    place = []
    def menu():
        """Opens the player's menu. Its button is looked up once; from then on the controls are brought up and the button
        pressed in one command, because they hide again while the screen is being read. Subtitles is always in the menu."""
        # A tap puts a TV in touch mode, and the next key of a remote is then lost; a letter ends that and does nothing else.
        wake = 'input keyevent KEYCODE_A; sleep 0.3; input keyevent KEYCODE_DPAD_CENTER' if TV else f'input tap {W//2} {H//2}'
        for _ in range(8):
            if not place:
                sh(wake); n = find('Options' if TV else 'More', wait=1)
                if n: place[:] = [n['x'], n['y']]; say(f'   the menu button is at {place}')
                time.sleep(8); continue   # until the controls are hidden again, or the next press would hide them
            sh(f'{wake}; sleep 0.8; input tap {place[0]} {place[1]}'); time.sleep(1); w = words()
            if 'Subtitles' in w: return w
            time.sleep(8)
        say('   on screen:', words()); stop('the player menu did not open')
    def press(name, n):
        """One press of the button; the message at the top is read until the check is over."""
        w = menu(); shot(f'blackout-{name}-menu')
        if BUTTON not in w: say(f'{LABEL} / {name}: no {BUTTON!r} in the menu: {w}'); key('BACK'); return False
        before = len(feeds()); tap(BUTTON); return watch(name, before, 90) or ['no message']
    def chosen(): return any(': playing Feed' in l for l in app_log('AerioTrace', '[BLACKOUT]'))
    def watch(name, before, limit):
        """Reads the message at the top until a check is over, or for [limit] seconds."""
        t0 = time.time(); seen = []
        while time.time() - t0 < limit:
            for x in words():
                if re.match(r'Checking|The picture stands|Playing Feed|All streams|No other feed|Can.t read', x) and x not in seen: seen.append(x); shot(f'blackout-{name}-{len(seen)}')
            if seen and not seen[-1].startswith(('Check', 'The')): break
            if chosen(): break   # the message is gone again before every reading of the screen can see it
        took = round(time.time() - t0); time.sleep(6); shot(f'blackout-{name}-end')
        say(f'{LABEL} / {name}: {took} s; messages {seen}; streams opened {feeds()[before:]}; log {[short(l)[-90:] for l in app_log("AerioTrace", "[BLACKOUT]")][-3:]}')
        return seen
    def follow(name, seconds):
        """What the app asks for, second by second, after the feed stopped."""
        t0 = time.time(); had = len(json.loads(ctl(8094, 'log'))); last = None
        adb('logcat', '-c')
        while time.time() - t0 < seconds:
            e = [(f"{x['at'] - t0:.0f} s", x['path'].rstrip('/')[-3:], x.get('answer', 'ok')) for x in json.loads(ctl(8094, 'log'))[had:] if x['path'].startswith('/proxy/ts/stream/')]
            m = [x for x in words() if re.match(r'Checking|This feed|Playing Feed|All streams|No other feed|Channel Unavailable', x)]
            if m and m != last: say(f'   {time.time() - t0:.0f} s: {m}'); last = m
            time.sleep(2)
        shot(f'feedstop-{name}-end-1'); time.sleep(2); shot(f'feedstop-{name}-end-2')
        say(f'{LABEL} / {name}: asked for {e}; log {[short(l)[-110:] for l in app_log("AerioTrace", "[BLACKOUT]")]}')
    def stopped(name, channel, cut, seconds, refuse=0):
        """Picks a feed with the button, stops it and follows the app. The emulator's setup window takes a press or the
        player away, so a round it came into says nothing about the app: it is done again, and never counted."""
        for _ in range(5):
            ctl(8094, 'refuse?n=503&s=0'); ctl(8092, 'cut?n=3&how=closed&silent=0&left=0'); was = setups
            play(channel); press(name, channel); picked = chosen()
            if picked and setups == was:
                if refuse: ctl(8094, f'refuse?n=503&s={refuse}')
                ctl(8092, cut); follow(name, seconds)
                if setups == was: say(f'{LABEL} / {name}: counted'); return
            elif setups == was: stop(f'{name}: the button picked no feed')
            say(f'{LABEL} / {name}: not counted, the setup window came into it; once more')
        stop(f'{name}: the setup window came into every try')
    if stops:
        closed = 'cut?n=3&how=closed&silent=0&left=0'
        for r in (1, 2, 3): stopped(f'away30-round{r}', 5, closed, 60, refuse=30)
        for r in (1, 2): stopped(f'gone-round{r}', 5, closed, 110, refuse=300)
        for r in (1, 2): stopped(f'silent-round{r}', 9, 'cut?n=3&how=quiet&silent=0&left=9', 60)
        return
    play(5)
    if not press('channel5-round1', 5): play(3); press('channel3-one-stream', 3); stop('the button is not in the menu of a channel with three streams')
    for r in (2, 3): play(5); press(f'channel5-round{r}', 5)
    play(6); press('channel6-all-notices', 6)
    play(7); press('channel7-first-press', 7); press('channel7-second-press', 7)
    play(3); press('channel3-one-stream', 3)
    # By itself, with the setting on. A still notice is acted on at the third look, so after about half a minute.
    settings_root(); open_page('Player'); name = 'Auto-Detect Blackouts'
    if TV: reach(name, n=60); shot('blackout-setting-off'); key('DPAD_CENTER')
    else:
        for _ in range(12):
            if find(name, wait=1): break
            sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 400'); time.sleep(1)
        shot('blackout-setting-off'); tap(name)
    time.sleep(2); shot('blackout-setting-on')
    for r in (1, 2, 3): play(5); watch(f'auto-channel5-round{r}', len(feeds()), 120)
    play(6); watch('auto-channel6-all-notices', len(feeds()), 120)
    play(8); watch('auto-channel8-program-on-both-left-alone', len(feeds()), 120)

# ---------------------------------------------------------------- guide filler for channels without a guide

def filler():
    """Loads the guide of 3000 channels, 2000 of them without one, on each build, and counts what is stored."""
    global APK, LABEL
    apks = APK
    def stored():
        total, made = (int(sql(f'SELECT count(*) FROM epg_programme{w}') or 0) for w in ('', " WHERE dispatcharrProgramId IS NULL AND endMillis - startMillis = 14400000"))
        size = sum(int(x) for x in re.findall(r'^(\d+)$', sh(f'run-as {PKG} stat -c %s databases/aerio.db databases/aerio.db-wal'), re.M)); return total, made, size
    def settle(name, limit=900):
        """Waits until the number of stored rows has stood still for a minute and a half."""
        t0 = time.time(); last = None; since = t0
        while time.time() - t0 < limit:
            time.sleep(15); now = stored()
            if now[:2] != last: last = now[:2]; since = time.time()
            elif now[0] and time.time() - since > 90: break
        total, made, size = stored(); say(f'{LABEL} / {name}: {total} programs stored, {made} of them filler; database {size / 1048576:.0f} MB; no more changes after {since - t0:.0f} s')
    LABEL = 'before'; APK = f'{apks}/before-filler.apk'; add_dispatcharr(); settle('new install'); open_app('Live TV', 8094); time.sleep(20); shot('filler-guide'); settle('second start')
    LABEL = 'after'
    if 'Success' not in adb('install', '-r', '-g', f'{apks}/after-filler.apk', timeout=400): stop('the fix did not install over it')
    adb('logcat', '-c'); launch(); time.sleep(120); settle('put over the old one')
    for l in app_log('PlaylistRepo'):
        if 'filler' in l: say('   ', short(l))
    open_app('Live TV', 8094); time.sleep(20); shot('filler-guide')
    APK = f'{apks}/after-filler.apk'; add_dispatcharr(); settle('new install')

def history():
    """Catch-up History and the sizes beside Guide Days. The server has 14 days of guide back and ahead for 200 channels
    of 24 programs a day; the odd channels have 14 days of catch-up, the even ones none."""
    def stored():
        t = int(time.time()) * 1000; day = 86400000   # the emulator's clock is the machine's
        def n(w, same=600): v = sql(f'SELECT count(*) FROM epg_programme WHERE {w}', same); return int(v) if v.isdigit() else stop('the database said: ' + v[:200])
        past = n(f'endMillis < {t}', 0)   # a new copy, which the others share
        # How far back each channel goes, in whole days, and how many channels go that far.
        deep = sql(f'SELECT CAST(({t} - m) / {day} AS INTEGER) AS d, count(*) FROM (SELECT min(endMillis) AS m FROM epg_programme GROUP BY channelId) GROUP BY d', 600).split()
        deep = ', '.join('{1} channels {0} days'.format(*v.split('|')) for v in deep if '|' in v)
        size = sum(int(x) for x in re.findall(r'^(\d+)$', sh(f'run-as {PKG} stat -c %s databases/aerio.db databases/aerio.db-wal'), re.M))
        return past, n(f'endMillis >= {t}'), deep, n(f'endMillis >= {t} AND startMillis > {t} + 4 * {day}'), size
    def settle(name, limit=600):
        t0 = time.time(); last = None; since = t0
        while time.time() - t0 < limit:
            time.sleep(15); s = stored()
            if s[:2] != last: last = s[:2]; since = time.time()
            elif sum(s[:2]) and time.time() - since > 75: break
        p, a, deep, far, size = stored()
        say(f'{LABEL} / {name}: {p} past programs and {a} to come ({far} more than 4 days ahead); oldest program: {deep}; database {size / 1048576:.0f} MB; no more changes after {since - t0:.0f} s')
        return p, a
    def choose(row, value):
        """Picks [value]: on a TV the choices are in the page, on a phone they are behind the row."""
        if TV: reach(value); time.sleep(1); shot(f'history-{row}-choices'); say('   on screen:', words()); key('DPAD_CENTER'); time.sleep(2); return
        for _ in range(12):
            n = find(row, wait=1, last=True)
            if n and n['y'] < H * 85 // 100: break
            sh(f'input swipe {W//2} {H*7//10} {W//2} {H*45//100} 400'); time.sleep(1)
        shot(f'history-{row}-page'); tap(row, last=True); time.sleep(2); shot(f'history-{row}-choices'); say('   choices:', words())
        w = next((x for x in words() if x.startswith(value)), None) or stop(f'no choice {value}')
        tap(w); time.sleep(2)
    def live_page():
        settings_root()
        if TV: reach('Live TV'); key('DPAD_CENTER'); time.sleep(2); return
        # The tab at the bottom has the same name as the row, so take the higher one.
        ns = [n for n in nodes() if n['text'] == 'Live TV']
        if not ns: stop('no Live TV row')
        n = min(ns, key=lambda n: n['y']); sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(3)
    add_dispatcharr('sweep: generation'); first = settle('1 as it comes, All')
    live_page(); choose('Catch-up History', '3 Days'); shot('history-1-chosen'); three = settle('2 Catch-up History 3 Days')
    open_app('Live TV', 8094); again = settle('3 the app opened again')
    say(f'   past programs went from {first[0]} to {three[0]}, and {again[0]} after a new start; to come {first[1]}, {three[1]}, {again[1]}')
    settings_root()
    if TV: reach('Playlists'); key('DPAD_CENTER'); time.sleep(2); reach('Test'); key('DPAD_CENTER'); time.sleep(3); reach('Edit Playlist'); key('DPAD_CENTER')
    else: tap('Test'); time.sleep(3); tap('Edit')
    time.sleep(5); choose('Guide Days', '3 Days'); shot('history-2-guide-days-chosen')
    if TV: reach('Save Changes', n=40); key('DPAD_CENTER')
    else: tap('Save')
    settle('4 Guide Days 3 Days')
    for l in app_log('PlaylistRepo'):
        if 'guide size' in l or 'past 3 Guide Days' in l or 'reach prune' in l: say('   ', short(l))
    live_page(); choose('Catch-up History', '14 Days'); open_app('Live TV', 8094); settle('5 Catch-up History 14 Days, opened again')
    say(f'finished; crashes while starting: {crashes}')

def nameless():
    """The TV guide with 4 channels that have a guide and 16 that have none."""
    add_dispatcharr(); time.sleep(60); open_app('Live TV', 8094); time.sleep(30); shot('nameless-1-guide'); say(f'{LABEL} / guide: {words()[:60]}')
    for _ in range(4): key('DPAD_DOWN')
    time.sleep(2); shot('nameless-2-on-a-channel-without-a-guide'); say(f'{LABEL} / focus on {focused()}')
    key('DPAD_RIGHT', 2); time.sleep(3); shot('nameless-3-moved-right'); say(f'{LABEL} / moved right twice, focus on {focused()}')

# ---------------------------------------------------------------- buttons on a movie's page on a TV

def buttons():
    """Opens a movie with two versions, a trailer and a TMDB number: not started, partly watched, and with a version picked."""
    add_dispatcharr('sweep: generation'); time.sleep(20); want = ('Play', 'Resume', 'Play from Beginning', 'Version', 'Trailer', 'TMDB')
    def page(name):
        open_app('Movies', 8094); time.sleep(5); tab('Movies'); time.sleep(8); movie(name)
    def movie(name):
        t = next((n['text'] or n['desc'] for n in nodes() if 'Movie 01-0001' in n['text'] + n['desc']), None)
        if not t: stop('the movie is not on screen')
        # A movie that has been started is in the large card, where only Details opens its page.
        tap('Details' if find('Continue Watching', wait=1) else t); time.sleep(7)
        if not find('Trailer', wait=2): key('DPAD_CENTER'); time.sleep(7)
        for _ in range(4):
            if focused()[0].split(' ')[0] in ('Play', 'Resume'): break
            key('DPAD_UP')
        else: stop(f'could not reach Play, on {focused()}')
        look(name)
    def look(name):
        shot(f'buttons-{name}'); seen = [n['text'] for n in nodes() if any(n['text'] == w or (w == 'Version' and n['text'].startswith('Version: ')) for w in want)]
        walk = []
        for _ in range(7):
            w, b = focused()
            if walk and walk[-1][1] == b: break
            walk.append((w, b)); key('DPAD_RIGHT')
        shot(f'buttons-{name}-end')
        say(f'{LABEL} / {name}: buttons with words: {seen}'); say('   moving right with the remote:', '; '.join(f'{w!r} {b[2] - b[0]}x{b[3] - b[1]} px at {b[0]},{b[1]}' for w, b in walk if b))
        for _ in range(8): key('DPAD_LEFT')
    page('not-started')
    key('DPAD_CENTER'); time.sleep(60); shot('buttons-playing'); key('HOME'); time.sleep(4)
    page('partly-watched')
    for _ in range(6):
        if focused()[0].startswith('Version'): break
        key('DPAD_RIGHT')
    else: stop(f'could not reach Version, on {focused()}')
    key('DPAD_CENTER'); time.sleep(3); shot('buttons-versions')
    tap(next((n['text'] for n in nodes() if n['text'].startswith('Provider 1')), 'Provider 1')); time.sleep(2)
    page('version-picked')

# ---------------------------------------------------------------- two new settings pages (features, so on the new build only)

def settings_root():
    open_app('Settings', 8094); time.sleep(4)
    if TV: tab('Settings')
    else: tap('Settings', last=True)
    time.sleep(3)

def words(): return [n['text'] for n in nodes() if n['text']]

def reach(name, way='DPAD_DOWN', n=25, back=False):
    """Moves the remote's focus until [name] has it; with [back] also the other way, for a list opened in its middle."""
    for w in (way, 'DPAD_UP') if back else (way,):
        for _ in range(n if w == way else 2 * n):
            if name in focused()[0]: return
            key(w)
    stop(f'the focus never reached {name}, it is on {focused()}')

def open_page(name):
    """Opens a page from the settings list: with the remote on a TV, by touch elsewhere."""
    if TV: reach(name); key('DPAD_CENTER'); time.sleep(2); return
    for _ in range(8):
        if find(name, wait=1): break
        sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 400'); time.sleep(1)
    tap(name); time.sleep(3)

def playlist_page(card='M3U Playlist'):
    """From the settings list on a TV to the page of the playlist "Test", with the remote on Refresh Playlist. The row "Playlists" says
    Test as well, so the card on its page is told by what kind of playlist it is."""
    open_page('Playlists'); time.sleep(2); reach(card, back=True); key('DPAD_CENTER'); time.sleep(3); reach('Refresh Playlist', back=True)

def search():
    """Types five searches, writes down what is found, and opens the first result of each."""
    add_dispatcharr('sweep: generation'); time.sleep(15); settings_root(); shot('search-1-root'); say(f'{LABEL}: on the settings page: {words()[:12]}')
    for q, want in (('buffer', 'Buffer Size'), ('dolby', 'Surround Sound Passthrough'), ('dark mode', 'Mode'), ('padding', 'Padding Between Tiles'), ('frame', 'Match Frame Rate' if TV else None), ('zzz', None)):
        settings_root(); open_page('Search' if TV else 'Search settings')
        e = next((n for n in nodes() if 'EditText' in n['cls']), None)
        if not e: stop('no search field')
        sh(f'input tap {e["x"]} {e["y"]}'); time.sleep(2); sh("input text '" + q.replace(' ', '%s') + "'"); time.sleep(2)
        if 'mInputShown=true' in sh('dumpsys input_method'): sh('input keyevent 4'); time.sleep(1.5)
        got = words(); shot('search-2-' + q.replace(' ', '-')); say(f'{LABEL}: searched {q!r}, expected {want!r}: {"found" if want in got else "not there"}; on screen {got}')
        if want and want in got:
            if TV: reach(want); key('DPAD_CENTER')
            else: tap(want)
            time.sleep(4); shot('search-3-' + q.replace(' ', '-') + '-opened'); say(f'   opened: {words()[:14]}' + (f'; the remote is on {focused()[0]!r}' if TV else ''))

def recommend():
    """The page as the emulator is, then with mobile data as its only network, then again after Apply."""
    add_dispatcharr('sweep: generation'); time.sleep(15)
    def page(name):
        settings_root(); open_page('Recommended Settings'); time.sleep(3); shot(f'recommend-{name}'); say(f'{LABEL} / {name}: {words()}')
    if REAL: stop('Wi-Fi is not turned off on a real device')
    page('1-as-it-is'); sh('svc wifi disable'); time.sleep(12)
    say('   network now:', ' '.join(re.findall(r'Transports: (\w+)', sh('dumpsys connectivity'))[:3]) or 'none'); page('2-mobile-data')
    hit = next((w for w in words() if re.match(r'Apply \d+ Change', w)), None)
    if hit:
        if TV: reach(hit); key('DPAD_CENTER')
        else:
            sh(f'input swipe {W//2} {H*7//10} {W//2} {H*3//10} 400'); time.sleep(1); tap(hit)
        time.sleep(4); shot('recommend-3-applied'); say(f'{LABEL} / after {hit!r}: {words()}'); page('4-opened-again')
    else: say('   nothing was suggested')
    settings_root(); open_page('General'); shot('recommend-5-general'); say(f'{LABEL} / General: {words()}'); sh('svc wifi enable')

# ---------------------------------------------------------------- times in a place whose clock rules changed
def timezone():
    """The time in the guide's corner against the real time in Winnipeg (UTC-5 all year since 2026-11-01), on a device whose own
    rules are older: set to Winnipeg, then set to Chicago, as a TV is that does not offer Winnipeg. The new build then picks Winnipeg."""
    if REAL: stop('the time zone is not changed on a real device')
    install(); add_playlist(guide=True); sh('settings put global auto_time_zone 0')
    def device(zone):
        sh(f'cmd alarm set-timezone {zone}'); time.sleep(3)
        if sh('getprop persist.sys.timezone').strip() != zone: sh(f'service call alarm 3 s16 {zone}'); time.sleep(3)
        if sh('getprop persist.sys.timezone').strip() != zone: stop(f'the time zone is not {zone}')
        say(f'{LABEL} / device set to {zone}: its own clock says {sh("date +%H:%M").strip()} (UTC{sh("date +%z").strip()})')
    def minutes(t):
        h, m, half = re.match(r'(\d+):(\d+)\s*([AP])M', t).groups(); return (int(h) % 12 + 12 * (half == 'P')) * 60 + int(m)
    def check(name):
        t = now(); right = (t // 60 - 300) % 1440; seen = [w.replace('\u202f', ' ') for w in words()]
        clocks = [w for w in seen if re.fullmatch(r'\d{1,2}:\d\d [AP]M', w)]
        off = [(minutes(c) - right + 720) % 1440 - 720 for c in clocks]
        shot(f'timezone-{name}')
        say(f'{LABEL} / {name}: right in Winnipeg {right // 60 % 12 or 12}:{right % 60:02d}, the app shows {clocks or seen[:25]}, minutes off {off}')
        if not clocks: stop('no clock on screen, so nothing was compared')
    def grid():
        # A phone opens on the channel list, which shows the minutes left and no clock.
        if not TV and find('Show Guide', wait=5): tap('Show Guide'); time.sleep(4)
    def guide(name):
        open_app('Live TV'); time.sleep(12); grid(); check(name)
    for zone in ('America/Winnipeg', 'America/Chicago'):
        device(zone)
        for n in (1, 2, 3): guide(f'{zone.split("/")[1]}-{n}')
    if LABEL == 'before': return
    open_app('Settings'); time.sleep(4); tab('Settings') if TV else tap('Settings', last=True); time.sleep(3); open_page('Appearance'); time.sleep(2)
    if TV: reach('Time Zone', n=40, back=True); shot('timezone-row'); key('DPAD_CENTER'); time.sleep(3); shot('timezone-list'); reach('Winnipeg', n=30, back=True); shot('timezone-list-winnipeg'); say(f'   the remote is on {focused()[0]!r}'); key('DPAD_CENTER')
    else:
        for look in ('Time Zone', 'Winnipeg'):
            for _ in range(20):
                n = find(look, wait=1, last=True)
                if n and n['y'] < H * .85: break
                sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 400'); time.sleep(1)
            shot(f'timezone-{look.replace(" ", "-")}'); tap(look, last=True); time.sleep(2)
    time.sleep(2); shot('timezone-picked'); say(f'   after the pick: {words()[-12:]}')
    if TV: tab('Live TV')
    else:
        # Settings has a Live TV page too; the tab is under it, and Back shows the whole tab bar again.
        key('BACK'); time.sleep(2); sh(f'input swipe {W//2} {H*4//10} {W//2} {H*8//10} 300'); time.sleep(2)
        n = max((n for n in nodes() if 'Live TV' in (n['text'], n['desc'])), key=lambda n: n['y'], default=None) or stop('no Live TV tab')
        sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(3); grid()
    time.sleep(6); check('picked-without-a-restart')
    for n in (1, 2, 3): guide(f'picked-{n}')
    device('America/Winnipeg'); device('America/Chicago'); time.sleep(3); check('picked-after-the-device-changed-zone')

# ---------------------------------------------------------------- a whole season marked (a feature, so on the new build only)

def season():
    """Marks season 1 of a show, opens the app again, takes it back (Cancel first), then a show with one season."""
    add_dispatcharr('sweep: generation'); time.sleep(20)
    def shows():
        open_app('TV Shows', 8094); time.sleep(5)
        if TV: tab('TV Shows')
        else: tap('TV Shows', last=True)
        time.sleep(8)
    def opened(show):
        for _ in range(4):
            if find(show, wait=2): break
            sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 400'); time.sleep(1)
        tap(show); time.sleep(6)
        if find('Continue Watching', wait=1): tap('Details', need=False); time.sleep(6)   # the large card's title opens nothing
        if not play(): key('DPAD_CENTER'); time.sleep(6)
    def play(): return next((w for w in words() if re.match(r'(Play|Resume) S', w)), None)
    def hold(name):
        """A long press on [name]: with the remote on a TV, with a finger elsewhere."""
        if TV:
            for _ in range(6):   # the remote starts at the top of the page or on the row it was left on
                if any(focused()[0].startswith(x) for x in ('Season', 'E1 ', 'E1')) or name in focused()[0]: break
                key('DPAD_DOWN')
            for way in ['DPAD_LEFT'] * 3 + ['DPAD_RIGHT'] * 3:
                if name in focused()[0]: break
                key(way)
            if name not in focused()[0]: stop(f'the focus never reached {name}, it is on {focused()}')
            sh('input keyevent --longpress DPAD_CENTER')
        else:
            for _ in range(5):
                if find(name, wait=1): break
                sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 400'); time.sleep(1)
            n = find(name) or stop(f'no {name}'); sh(f'input swipe {n["x"]} {n["y"]} {n["x"]} {n["y"]} 1200')
        time.sleep(2)
    def choose(name):
        if TV:
            for way in ['DPAD_DOWN'] * 3 + ['DPAD_UP'] * 3:   # the question opens on Cancel, the lower of the two
                if name in focused()[0]: break
                key(way)
            reach(name, n=1); key('DPAD_CENTER')
        else: tap(name)
        time.sleep(3)
    def note(name): shot(f'season-{name}'); say(f'{LABEL} / {name}: the button says {play()!r}; on screen {words()[:30]}')
    shows(); opened('Show 1'); note('1-opened')
    hold('Season 1'); note('2-menu'); choose('Mark Season 1 as Watched'); note('3-marked')
    shows(); opened('Show 1'); note('4-app-opened-again')
    hold('Season 1'); choose('Mark Season 1 as Unwatched'); note('5-asked'); choose('Cancel'); note('6-cancelled')
    hold('Season 1'); choose('Mark Season 1 as Unwatched'); choose('Mark as Unwatched')
    if not TV: tap('Season 1'); time.sleep(2)   # a phone is on season 2 by now
    note('7-unwatched')
    shows(); opened('Show 6'); note('8-one-season'); hold('Story 1-1' if TV else 'E1 · Story 1-1'); note('9-its-episode-menu'); choose('Mark Season 1 as Watched'); note('10-marked')

# ---------------------------------------------------------------- the remote lands on what comes next (a feature, on both builds)

def place():
    """Episode 6 of season 1 marked as watched; then Down from each button and Up again, three times over."""
    add_dispatcharr('sweep: generation'); time.sleep(20)
    def page():
        open_app('TV Shows', 8094); time.sleep(5); tab('TV Shows'); time.sleep(8); tap('Show 1'); time.sleep(7)
        if find('Continue Watching', wait=1): tap('Details', need=False); time.sleep(6)   # the large card's title opens nothing
        for _ in range(4):
            w = focused()[0]
            if re.match(r'(Play|Resume) S', w): return
            if 'Show 1' in w or w.startswith('Details'): key('DPAD_CENTER'); time.sleep(6)
            else: key('DPAD_UP')
        stop(f'the page did not open on Play, on {focused()}')
    page(); shot('place-1-opened')
    for _ in range(4):
        if 'Story' in focused()[0]: break
        key('DPAD_DOWN')
    for _ in range(9):
        if 'Story 1-6' in focused()[0]: break
        m = re.search(r'Story 1-(\d+)', focused()[0]); key('DPAD_LEFT' if m and int(m[1]) > 6 else 'DPAD_RIGHT')
    else: stop(f'could not reach episode 6, on {focused()}')
    sh('input keyevent --longpress DPAD_CENTER'); time.sleep(2); tap('Mark as Watched'); time.sleep(3); shot('place-2-marked')
    down = []; up = []
    for r in range(1, 4):
        for col in range(3):
            page(); play = focused()[0]
            for _ in range(col): key('DPAD_RIGHT')
            start = focused()[0]; path = [start]
            for _ in range(3):
                key('DPAD_DOWN'); path.append(focused()[0])
                if 'Story' in path[-1]: break
            got = path[-1]; down.append('Story 1-7' in got)
            if r == 1: shot(f'place-3-down-from-{col}')
            back = [got]
            for _ in range(3):
                key('DPAD_UP'); back.append(focused()[0])
                if not re.search('Story|Season', back[-1]): break
            up.append(back[-1] == play)
            if r == 1: shot(f'place-4-up-from-{col}')
            say(f'  round {r}, column {col}: down {path}, then up {back[1:]}')
    say(f'{LABEL}: Down reached episode 7, the next to watch, {sum(down)} of {len(down)} times; Up came back to {play!r} {sum(up)} of {len(up)} times')

# ---------------------------------------------------------------- hints on how to record (a feature, on both builds)

def hints():
    """The guide, the help row, the empty DVR tab and the player's controls, on a server account that may record."""
    # The app has a DVR tab only once there is a recording, and keeps it while it runs. So one is there at first.
    ctl(8094, 'recordings?n=1'); add_dispatcharr('sweep: generation'); time.sleep(15); open_app('Live TV', 8094); time.sleep(12)
    def note(name): shot(f'hints-{name}'); w = words(); say(f'{LABEL} / {name}: words about recording: {[x for x in w if "ecord" in x]}; on screen {w[:40]}')
    if tap('Show Guide', wait=2, need=False): time.sleep(5)   # a phone opens on the channel list
    note('1-guide')
    if tap('How to record', wait=2, need=False): time.sleep(2); note('2-how-to-record'); tap('Got it')
    if TV: tab('DVR')
    else: tap('DVR', last=True)
    time.sleep(6); note('3-dvr-one-recording'); ctl(8094, 'recordings?n=0'); time.sleep(75); note('3-dvr-empty')   # the tab looks again every 30 s
    if TV:
        # The controls show by themselves while a channel starts, and OK then hides them; so press until the screen says they are there.
        # They stay for three seconds, which is one look: the words first, and the picture at the next press.
        wake = 'input keyevent KEYCODE_A; sleep 0.3; input keyevent KEYCODE_DPAD_CENTER; sleep 0.4'
        tab('Live TV'); time.sleep(5); key('DPAD_DOWN', 3); key('DPAD_CENTER'); time.sleep(20)
        for n in range(1, 7):
            sh(wake); w = [x for a in nodes() for x in (a['text'], a['desc']) if x]; time.sleep(8)
            if 'Options' not in w: continue
            sh(wake); shot('hints-4-player')
            return say(f'{LABEL} / 4-player, press {n}: about recording: {sorted({x for x in w if "ecord" in x})}; on screen {w[:40]}')
        stop('the player controls did not show')
    else:
        tap('Live TV', last=True); time.sleep(5); tap('Show List', wait=2, need=False); time.sleep(3); n = find('Channel 1', 'CH 1', 'Program 1', wait=5)
        sh(f'input tap {n["x"]} {n["y"]}' if n else f'input tap {W//2} {H//2}'); time.sleep(10); sh(f'input tap {W//2} {H//2}'); time.sleep(1)
    shot('hints-4-player'); note('4-player')

# ---------------------------------------------------------------- remote focus in the player

def focus():
    """Opens and closes the player's controls twenty times. The builds log how long the remote's focus took to move.
    They hide by themselves after a few seconds. Back would open the mini player instead."""
    install(); add_playlist(); open_app('Live TV'); time.sleep(10); key('DPAD_DOWN'); typed('5'); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); time.sleep(20)
    if not played(): stop('no channel is playing')
    ms = lambda: [(m[1], int(m[2])) for l in app_log('LedgerFocus') for m in [re.search(r'(controls|picture) after (\d+) ms', l)] if m]
    say(f'{LABEL}: while the channel started: {ms()}'); got = {'controls': [], 'picture': []}
    adb('logcat', '-c'); key('DPAD_CENTER'); time.sleep(.5); shot('focus-controls'); time.sleep(12); shot('focus-picture'); say(f'{LABEL} / one press, then left alone: {ms()}')
    for r in range(1, 21):
        adb('logcat', '-c'); key('DPAD_CENTER'); time.sleep(11); one = ms(); say(f'{LABEL} / round {r}: {one}')
        if [k for k, v in one] != ['controls', 'picture']: say('  not one opening and one closing, so this round does not count'); shot(f'focus-round{r}'); time.sleep(8); continue
        for k, v in one: got[k].append(v)
    shot('focus-end')
    for k, v in got.items(): say(f'{LABEL} / {k}: {len(v)} of 20 rounds, middle {sorted(v)[len(v) // 2] if v else None} ms, {min(v, default=None)} to {max(v, default=None)} ms')

# ---------------------------------------------------------------- a TV show opened again

def reopen():
    """Marks season 2 episode 1 as watched, so episode 2 is next, then opens the show cold and twice more."""
    add_dispatcharr('sweep: generation'); time.sleep(20)
    def shows(): open_app('TV Shows', 8094); time.sleep(5); tab('TV Shows'); time.sleep(8)
    def opened(name):
        tap('Show 1'); time.sleep(6); words = [n['text'] for n in nodes()]
        if not any(re.match(r'Story \d-', w) for w in words): key('DPAD_CENTER'); time.sleep(6); words = [n['text'] for n in nodes()]
        season = next((w[6] for w in words if re.match(r'Story \d-', w)), 'none'); play = next((w for w in words if re.match(r'(Play|Resume) S', w)), 'none')
        shot(f'reopen-{name}'); say(f'{LABEL} / {name}: season {season} is shown, the button says {play!r}'); return season
    shows(); opened('before-marking')
    for _ in range(5):   # after a tap nothing has the focus, and the first press only gives it to a button
        if focused()[0].startswith('Season'): break
        key('DPAD_DOWN')
    else: stop(f'could not reach the seasons, on {focused()}')
    for _ in range(4):
        if focused()[0] == 'Season 2': break
        key('DPAD_RIGHT')
    else: stop(f'could not reach Season 2, on {focused()}')
    key('DPAD_CENTER'); time.sleep(2); key('DPAD_DOWN'); ep = focused()[0]
    if 'Story 2-' not in ep: stop(f'not on an episode of season 2, on {ep}')
    say('  marking', repr(ep)); sh('input keyevent --longpress DPAD_CENTER'); time.sleep(2); shot('reopen-menu')
    tap('Mark as Watched'); time.sleep(3); shot('reopen-marked')
    got = {'cold': [], 'again': []}
    for r in range(1, 5):
        shows(); got['cold'].append(opened(f'round{r}-cold'))
        for k in (1, 2):
            key('BACK'); time.sleep(3); got['again'].append(opened(f'round{r}-again{k}'))
    for k, v in got.items(): say(f'{LABEL}: opened {k}: season 2 shown {v.count("2")} of {len(v)} times {v}')

# ---------------------------------------------------------------- channel numbers typed on the remote

def typed(number): sh('; '.join(f'input keyevent KEYCODE_{d}' for d in number))

def played():
    """The channel the app asked the made-up server for last."""
    p = [e['path'] for e in json.loads(ctl(8092, 'log')) if e['path'].startswith('/live/')]
    return {'/live/11.ts': 'Channel 11 (number 1241)', '/live/12.ts': 'Channel 12 (number 12417)'}.get(p[-1], p[-1]) if p else 'nothing'

def digits():
    install(); add_playlist(); open_app('Live TV'); time.sleep(8); shot('digits-guide')
    for r in range(1, 4):
        for number in ('1241', '12417'):
            open_app('Live TV'); time.sleep(10); key('DPAD_DOWN'); typed(number); time.sleep(.7)
            if r == 1: shot(f'digits-typed-{number}')
            key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); time.sleep(12); a = played()
            typed('5'); time.sleep(.7); key('DPAD_CENTER'); time.sleep(8); b = played()
            # A typed number clears itself after a few seconds, so the screenshot gets an entry of its own.
            if r == 1: typed(number); time.sleep(.7); shot(f'digits-player-{number}'); time.sleep(7)
            typed(number); time.sleep(.7)
            key('DPAD_CENTER'); time.sleep(10); say(f'{LABEL} / round {r}: typed {number} in the guide, then OK: plays {a}; typed 5 in the player: plays {b}; typed {number} there: plays {played()}')

# ---------------------------------------------------------------- four faults read in the code, each to be made to happen

def watchnext():
    """An episode of 7 minutes, watched for a part and then to its last 5 minutes, which counts as finished."""
    add_dispatcharr('sweep: generation'); time.sleep(20)
    def shows():
        open_app('TV Shows', 8094); time.sleep(5)
        if TV: tab('TV Shows')
        else: tap('TV Shows', last=True)
        time.sleep(8)
    # A phone has no Play button on the page of a show: a tap on the episode plays it from where it was.
    def button(): return next((w for w in words() if re.match(r'(Play|Resume) S' if TV else r'E1 \W ', w)), None)
    def rows(): return sql("SELECT seriesId, episodeNumber, positionMs / 1000, durationMs / 1000, isFinished FROM watch_progress ORDER BY updatedAt DESC").split()
    def note(name):
        shows(); shot(f'watchnext-{name}'); w = words()
        raw = sh('content query --uri content://android.media.tv/watch_next_program 2>&1') if TV else ''
        launcher = (re.findall(r'title=([^,\n]*)', raw) or raw.strip()[:200]) if TV else 'no such row on a phone'
        say(f'{LABEL} / {name}: Continue Watching on the tab: {"Continue Watching" in w}; launcher row: {launcher}; saved (show|episode|at|of|finished): {rows()}; on screen {w[:30]}')
    def play(show, seconds):
        shows()
        for _ in range(4):
            if find(show, wait=2): break
            sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 400'); time.sleep(1)
        tap(show, last=True); time.sleep(6)
        if not button() and find('Continue Watching', wait=1): tap('Details', need=False); time.sleep(6)
        if not button(): key('DPAD_CENTER'); time.sleep(6)
        b = button() or stop('no Play button'); say(f'  {show}: pressed {b!r}'); tap(b); time.sleep(seconds); shot('watchnext-playing'); key('BACK'); time.sleep(4)
        if not button(): key('BACK'); time.sleep(3)
    note('0-nothing-watched')
    for show in ('Show 1', 'Show 2'):
        play(show, 60); note(f'{show[-1]}-part-watched')
        for _ in range(3):
            play(show, 110)
            if any(r.startswith(show[-1] + '|1|') and r.endswith('|1') for r in rows()): break
        else: stop(f'the episode never counted as finished: {rows()}')
        note(f'{show[-1]}-episode-finished')

def state(name):
    """What the TV's Manage Groups says beside a group."""
    ns = nodes(); r = next((n for n in ns if n['text'] == name), None)
    return next((n['text'] for n in ns if r and abs(n['y'] - r['y']) < 20 and n['text'] in ('On', 'Off', 'Moving')), 'not found')

KEYS = os.environ.get('LEDGER_KEYS', ''); keys_there = False
def press(code, seconds):
    """One key, down for [seconds] as a hand holds it; see KeyPress.java for why not `input keyevent`."""
    global keys_there
    if not keys_there: adb('push', KEYS, '/data/local/tmp/keys.jar'); keys_there = True
    x = sh(f'CLASSPATH=/data/local/tmp/keys.jar:/system/framework/android.test.runner.jar:/system/framework/uiautomator.jar app_process /system/bin KeyPress {code} {int(seconds * 1000)} 2>&1')
    if 'sent' not in x: stop(f'key {code} was not sent: {x[-300:]}')
    return x.strip().splitlines()[-1]

def pick_up(name):
    """Holds OK on a group until it says Moving after the release, up to 8 times; returns what it said after each hold.
    The holds differ in length, because a hand does not let go at the same repeat each time."""
    said = []
    for n in range(8):
        how = press(23, .9 + .035 * n); time.sleep(1); now = state(name); said.append(f'{now} ({how})')
        if now == 'Moving': return said
        if now == 'Off': key('DPAD_CENTER'); time.sleep(1)
        if state(name) != 'On': stop(f'{name} cannot be turned On again, it says {state(name)}')
    stop(f'{name} was not picked up in 8 holds of OK: {said}')

def groups():
    """Moves four groups in Manage Groups with Manual order, two put down with OK and two with Back, with keys that are
    down as long as a hand holds them, and reads what each is after it was put down."""
    install(); add_playlist()
    def panel():
        """The guide of a TV with its Groups panel open, which is behind a held Left; returns the first channels on the guide."""
        open_app('Live TV'); time.sleep(12); key('DPAD_DOWN', 2); rows = [n['desc'] for n in nodes() if re.match(r'[\d.]+, Channel', n['desc'])]
        for _ in range(3):
            sh('input keyevent --longpress KEYCODE_DPAD_LEFT'); time.sleep(2)
            if find('Groups', wait=1): return rows
        stop('Hold Left did not open the Groups panel')
    def shown(): w = words(); return [g for g in ('News', 'Sports', 'Films', 'Kids', 'Music') if g in w]
    first = panel(); shot('groups-0-panel'); say(f'{LABEL}: groups at first {shown()}; the guide starts with {first}'); off = {'OK': 0, 'Back': 0}; gone = 0
    for r, (name, down) in enumerate((('Sports', 'OK'), ('Kids', 'Back'), ('Music', 'OK'), ('Films', 'Back')), 1):
        n = next((n for n in nodes() if n['desc'].startswith('Manage groups')), None) or stop('no Manage groups button')
        sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(3); tap('Manual'); time.sleep(3); reach(name); a = state(name)
        b = pick_up(name); shot(f'groups-{r}-moving')
        press(19, .1); time.sleep(1); c = state(name); press(23 if down == 'OK' else 4, .1); time.sleep(1); d = state(name); shot(f'groups-{r}-put-down')
        if not find('Manual', wait=1): stop('Manage Groups closed when the group was put down')
        key('BACK'); time.sleep(4); first = panel(); shot(f'groups-{r}-panel'); left = shown(); off[down] += d == 'Off'; gone += name not in left
        say(f'{LABEL} / {name}: before {a}, after each hold of OK {b}, moved up {c}, put down with {down} {d}; groups then {left}; All Channels starts with {first}')
    say(f'{LABEL}: Off after it was put down with OK {off["OK"]} of 2, with Back {off["Back"]} of 2; gone from the groups {gone} of 4')

def order():
    """Which channels All Channels starts with after a group was moved to the top in Manual order. If the group is Off
    after it was put down, a fault of its own (groups), it is turned On again first. Channels 1 to 8 are News, 9 to 16 Sports."""
    install(); add_playlist()
    def panel():
        seen = lambda: [n['desc'] for n in nodes() if re.match(r'[\d.]+, Channel', n['desc'])]
        open_app('Live TV'); time.sleep(12); key('DPAD_DOWN', 2); opened = seen()
        # The guide can open further down than its first row, with a moved group above what is on screen.
        key('DPAD_UP', 20); time.sleep(2); rows = f'{seen()} (as it opened: {opened})'; shot(f'order-{len(done)}-guide'); key('DPAD_DOWN', 2)
        for _ in range(3):
            sh('input keyevent --longpress KEYCODE_DPAD_LEFT'); time.sleep(2)
            if find('Groups', wait=1): return rows
        stop('Hold Left did not open the Groups panel')
    done = []; say(f'{LABEL} / at first: the top of the guide is {panel()}')
    n = next((n for n in nodes() if n['desc'].startswith('Manage groups')), None) or stop('no Manage groups button')
    sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(3); tap('Manual'); time.sleep(3); reach('Sports')
    pick_up('Sports'); press(19, .1); time.sleep(1); press(4, .1); time.sleep(1); shot('order-put-down')
    if find('Manual', wait=1):
        if state('Sports') == 'Off': say('  Sports was Off after it was put down, turned On again'); key('DPAD_CENTER'); time.sleep(1)
        if state('Sports') != 'On': stop(f'Sports is not On after it was put down, it says {state("Sports")}')
        key('BACK')
    time.sleep(4); done.append('Sports')
    for r in (1, 2, 3): say(f'{LABEL} / Sports above News, start {r}: the top of the guide is {panel()}; Sports is there: {"Sports" in words()}')

def stale():
    """A Dispatcharr channel put off with the server's lockout answer (429, wait 45 s), closed while the app counts down.
    The close is a held Right on the small player, and the round counts only if the countdown was on screen and the
    player is gone. Nothing should ask for a channel after that."""
    add_dispatcharr('sweep: generation'); time.sleep(20); late = held = 0
    def asked(): return [e for e in json.loads(ctl(8094, 'log')) if e['path'].startswith('/proxy/ts/stream/')]
    def playing(): return re.findall(r'state=PlaybackState \{state=(\w+)', sh(f'dumpsys media_session | grep -A 12 {PKG}'))[:1]
    def small(): return any('Close' in w and 'Hold Right' in w for w in words())
    for r in (1, 2, 3):
        open_app('Live TV', 8094); time.sleep(10); adb('logcat', '-c'); ctl(8094, 'limit?s=45'); ctl(8094, 'reset'); ctl(8092, 'reset')
        key('DPAD_DOWN'); typed('4'); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); t0 = time.time(); said = []
        while time.time() - t0 < 15 and not said: said = [w for w in words() if re.search(r'rying again in \d+ second', w)]
        shot(f'stale-{r}-1-counting')
        if not asked(): stop('channel 4 was never asked for')
        if not said: stop(f'no countdown on screen: {words()}')
        key('BACK'); time.sleep(2); shot(f'stale-{r}-2-small'); was = small(); sh('input keyevent --longpress KEYCODE_DPAD_RIGHT'); time.sleep(2)
        if small() or not any('TV mini close' in l for l in adb('logcat', '-d').splitlines()): stop(f'the small player did not close (it was there: {was}): {words()}')
        closed = time.time() - t0; shot(f'stale-{r}-3-closed'); state = playing(); ctl(8094, 'limit?s=0'); before = len(asked()); time.sleep(80); again = asked()[before:]; late += bool(again); shot(f'stale-{r}-4-after')
        # The stream itself, which the live server sends until the app hangs up: is it still taken with nothing on screen?
        feed = [e for e in json.loads(ctl(8092, 'log')) if e['path'].startswith('/live/')]; held += any('ended' not in e for e in feed)
        say(f'{LABEL} / round {r}: the stream at {time.strftime("%H:%M:%S")}: {[(e["at"], e.get("ended", "still open")) for e in feed]}')
        after = [l for l in adb('logcat', '-d').splitlines() if 'Aerio' in l]; i = next((i for i, l in enumerate(after) if 'pause over' in l), None)
        for l in after[i:i + 25] if i is not None else []: say('      ', short(l))
        say(f'{LABEL} / round {r}: message {said}; closed {closed:.0f} s after the channel was picked, media state then {state}; channel asked for again {len(again)} times in the next 80 s; media state at the end {playing()}; on screen {words()[:12]}')
        for l in adb('logcat', '-d').splitlines():
            if '[RATE]' in l or 'TV mini close' in l: say('   ', short(l))
    say(f'{LABEL}: the closed channel started again by itself {late} of 3 times, and its stream was still open at the end {held} of 3 times')

def nopicture():
    """Two feeds with sound and no usable picture, and the same feed undamaged, 100 s each."""
    install(); add_playlist()
    for n, what in ((23, 'whole'), (21, 'damaged-video'), (22, 'one-frame-of-video')):
        open_app('Live TV'); time.sleep(10); ctl(8092, 'reset'); adb('logcat', '-c'); key('DPAD_DOWN'); typed(str(n)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); t0 = time.time(); seen = []
        while time.time() - t0 < 100:
            for w in words():
                if w not in [s[1] for s in seen]: seen.append((round(time.time() - t0), w))
            if len(seen) < 60: time.sleep(4)
        shot(f'nopicture-{what}'); tracks = re.findall(r'state:(\w+)', sh(f'dumpsys audio | grep -i "u/pid:$(dumpsys package {PKG} | grep -m1 -o "userId=[0-9]*" | cut -d= -f2)"'))
        raw = adb('logcat', '-d').splitlines(); open(f'{OUT}/{LABEL}-nopicture-{what}.log', 'w').write('\n'.join(l for l in raw if re.search(r'Aerio|ExoPlayer|MediaCodec|BLACKSCREEN|RECOVER|UNAVAILABLE', l)) + '\n')
        say(f'{LABEL} / {what}: opened {len([e for e in json.loads(ctl(8092, "log")) if e["path"] == f"/live/{n}.ts"])} times; audio {tracks}; words with the second they came {seen}')
        for l in raw:
            if re.search(r'\[BLACKSCREEN\]|\[RECOVER\]|\[UNAVAILABLE\]|\[NO-DATA\]', l): say('   ', short(l))

def stuck():
    """The feed whose every video frame is damaged, three times for 150 s: what is on screen, does the app try again, and does it end in
    a card with Retry? Then Retry itself, and the same feed undamaged, which nothing may touch."""
    install(); add_playlist(); held = card = 0
    def opened(n): return len([e for e in json.loads(ctl(8092, 'log')) if e['path'] == f'/live/{n}.ts'])
    def watch(n, seconds):
        open_app('Live TV'); time.sleep(10); ctl(8092, 'reset'); adb('logcat', '-c'); key('DPAD_DOWN'); typed(str(n)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); t0 = time.time(); seen = []
        while time.time() - t0 < seconds:
            w = [x for x in words() if re.search(r"econnecting|uffering|navailable|^Retry|couldn't be played", x)]
            if not seen or seen[-1][1] != w: seen.append((round(time.time() - t0), w))
            time.sleep(3)
        return seen
    def log():
        for l in adb('logcat', '-d').splitlines():
            if re.search(r'\[(STALL|BLACKSCREEN|RECOVER|UNAVAILABLE|NO-DATA|MPV-RELOAD)\]', l): say('   ', short(l))
    for r in (1, 2, 3):
        seen = watch(21, 150); shot(f'stuck-{r}'); n = opened(21); came = next((t for t, w in seen if any('navailable' in x for x in w)), None)
        held += n == 1 and any('Reconnecting' in x for x in seen[-1][1]); card += came is not None
        say(f'{LABEL} / round {r}: opened {n} times in 150 s; on screen, with the second it came {seen}; the card came after {came} s'); log()
    say(f'{LABEL}: still on Reconnecting after 150 s, with no new try, {held} of 3 times; the card came {card} of 3 times')
    if card:   # it counts down 5 s and tries again by itself; the log says "auto-retry firing" when that came before OK
        def fresh():
            t0 = time.time(); seen = []
            while time.time() - t0 < 80 and not any(re.search(r'Retrying in [45]', w) for w in seen): seen = words()
            return seen
        say(f'{LABEL} / the card says {fresh()[:12]}'); shot('stuck-card')
        for r in (1, 2, 3):
            time.sleep(6); seen = fresh(); adb('logcat', '-c'); before = opened(21); key('DPAD_CENTER'); time.sleep(1.5); n = opened(21) - before
            say(f"{LABEL} / OK on Retry {r}, at {[w for w in seen if 'Retrying' in w]}: opened {n} times within 1.5 s; tried by itself first: {'auto-retry firing' in adb('logcat', '-d')}"); log()
    seen = watch(23, 60); shot('stuck-whole'); say(f'{LABEL} / the undamaged feed: opened {opened(23)} times in 60 s; on screen {seen}'); log()

def jump():
    """Issue 257. Refresh Playlist with a list that takes 60 s, channel 3, then channel 2 before the list is there: does the player stay on 2?
    The names of the channels are other ones in every new list: the app only looks for its channel again when the list has changed."""
    install(); add_playlist(); back = 0
    for r in (1, 2, 3):
        open_app('Settings'); tab('Settings'); time.sleep(3); playlist_page(); ctl(8092, 'reset'); ctl(8092, 'change'); ctl(8092, 'slow?s=60'); key('DPAD_CENTER'); time.sleep(2)
        ask = lambda: [e for e in json.loads(ctl(8092, 'log')) if e['path'] == '/list.m3u']; live = lambda: [e for e in json.loads(ctl(8092, 'log')) if e['path'].startswith('/live/')]
        if not ask(): stop('Refresh Playlist did not ask for the list')
        t0 = ask()[0]['t']; key('BACK', 2); tab('Live TV'); time.sleep(3); key('DPAD_DOWN'); typed('3'); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); time.sleep(9)
        for _ in range(4):
            if live() and live()[-1]['path'] == '/live/2.ts': break
            key('DPAD_DOWN'); time.sleep(3)
        else: stop(f'could not change from channel 3 to 2, the server saw {live()}')
        if any('sent_t' in e for e in ask()): stop('the list came before the change to channel 2, so this round says nothing')
        shot(f'jump-{r}-before-the-list')
        while not any('sent_t' in e for e in ask()):
            if time.time() - t0 > 120: stop(f'the list never arrived: {ask()}')
            time.sleep(1)
        sent = ask()[0]['sent_t']; time.sleep(15); shot(f'jump-{r}-after-the-list'); ctl(8092, 'slow?s=0')
        tunes = [(round(e['t'] - t0, 1), e['path'][6:-3]) for e in live()]; late = [n for t, n in tunes if t0 + t >= sent - .5]; back += '3' in late
        say(f'{LABEL} / round {r}: list asked for at 0, there after {sent - t0:.1f} s; channels opened (second, channel) {tunes}; opened by itself after the list: {late or "none"}')
        for l in adb('logcat', '-d').splitlines():
            if re.search(r'\[TUNE\] press->firstFrame', l): say('   ', short(l))
    say(f'{LABEL}: went back to channel 3 by itself {back} of 3 times')

def silentpart():
    """Issue 256. A movie whose server accepts requests for second 60 to 75 and never answers them, played from the start for 230 s."""
    install(); tap('Other source types'); tap('Xtream Codes'); field('Name', 'Test'); field('Server URL', 'http://127.0.0.1:8094'); field('Username', 't'); field('Password', 'test')
    for _ in range(6):
        if tap('Test Connection', wait=1, need=False): break
        sh(f'input swipe {W//2} {H*7//10} {W//2} {H*3//10} 300'); time.sleep(1)
    asked_for(8094, '/player_api.php'); time.sleep(25); shot('playlist-added'); told = []
    for r in (1, 2, 3):
        open_app('Movies', 8094); time.sleep(5); tab('Movies'); time.sleep(8)
        n = next((n['text'] or n['desc'] for n in nodes() if 'Silent Stretch' in n['text'] + n['desc']), None) or stop('the movie is not on screen')
        tap('Details' if find('Continue Watching', wait=1) else n); time.sleep(7)
        begun = 'Play from Beginning' in words()
        if begun: reach('Play from Beginning', 'DPAD_RIGHT')
        else:
            for _ in range(4):
                if focused()[0].split(' ')[0] == 'Play': break
                key('DPAD_UP')
            else: stop(f'could not reach Play, on {focused()}')
        shot(f'silentpart-{r}-page'); adb('logcat', '-c'); ctl(8094, 'reset'); key('DPAD_CENTER'); t0 = time.time(); seen = []
        for at in (45, 70, 90, 120, 170, 200, 230):
            time.sleep(max(0, t0 + at - time.time())); shot(f'silentpart-{r}-{at}s'); seen.append((at, [w for w in words() if re.search('Problem|Retry|uffering|econnecting|skipped|Skipped', w)]))
        raw = adb('logcat', '-d').splitlines(); open(f'{OUT}/{LABEL}-silentpart-{r}.log', 'w').write('\n'.join(l for l in raw if 'AerioTrace' in l or 'VODPlayerScreen' in l) + '\n')
        asks = [e for e in json.loads(ctl(8094, 'log')) if e['path'] == '/movie']
        if not any(e['silent'] for e in asks): stop(f'the app never reached the silent part: {asks}')
        past = [round(e['t'] - t0, 1) for e in asks if e['from_s'] >= 75 and e['sent'] > 500000]; card = next((a for a, w in seen if any('Problem' in x for x in w)), None); told.append((past[0] if past else None, card))
        say(f'{LABEL} / round {r}: requests (second asked for, sent MB, silent, asked at) {[(e["from_s"], round(e["sent"] / 1e6, 1), e["silent"], round(e["t"] - t0, 1)) for e in asks]}; on screen {seen}')
        for l in raw:
            if re.search(r'\[(STALL|RECOVER|FAILURE)\]|press->firstFrame', l): say('   ', short(l))
        key('BACK'); time.sleep(3)
    say(f'{LABEL}: (second at which the movie went on past the silent part, picture on which Playback Problem was first seen) {told}')

def tv_player_menu(known):
    """Opens the player's Options menu on a TV. The controls hide again while the screen is being read, so the button is looked up once and
    kept in [known]; from then on the controls are brought up and the button pressed in one command. The letter ends touch mode, in which the
    next key of a remote would be lost, and does nothing else."""
    wake = 'input keyevent KEYCODE_A; sleep 0.3; input keyevent KEYCODE_DPAD_CENTER'
    for _ in range(8):
        if known: sh(f'{wake}; sleep 0.8; input tap {known[0]} {known[1]}'); time.sleep(1.5)
        else:
            sh(wake); n = find('Options', wait=1)
            if n: known[:] = [n['x'], n['y']]
        if known and 'Audio Track' in words(): return
        time.sleep(8)   # until the controls are hidden again, or the next press would hide them
    say('   on screen:', words()); stop('the player menu did not open')

def sync():
    """Issue 258. Audio Sync on channel 1 with a remote: can the focus leave the slider, do Left and Right move it, do the buttons work? Then what
    channel 2 shows, and both after a restart. Where the remote cannot reach a button it is pressed by touch, so that the rest can be compared."""
    install(); add_playlist(); known = []
    def value(): return next((w for w in words() if re.fullmatch(r'(0|[+-]\d+) ms', w) and w not in ('+100 ms', '-100 ms')), '100 (or not shown)')
    def panel(n, name):
        open_app('Live TV'); time.sleep(10); key('DPAD_DOWN'); typed(str(n)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); time.sleep(12)
        tv_player_menu(known); tap('Audio Track'); time.sleep(2); sh('input keyevent KEYCODE_A'); time.sleep(.5)
        shot(f'sync-{name}'); say(f'{LABEL} / {name}: Audio Sync on channel {n} says {value()}; {[w for w in words() if "Positive" in w]}')
    where = lambda: 'the slider' if focused()[0] == 'no words' and focused()[1][2] - focused()[1][0] > W // 4 else focused()[0]
    def button():
        """Down from the slider and over to +100 ms; False if the focus never gets there."""
        path = [where()]
        for way in ('DPAD_DOWN',) * 3 + ('DPAD_RIGHT',):
            if '100 ms' in path[-1] and way == 'DPAD_DOWN': continue
            if '+100 ms' in path[-1]: break
            key(way); path.append(where())
        say(f'{LABEL} / the remote went over {path}; the value is {value()}'); return '+100 ms' in path[-1]
    panel(1, '1-channel-1-first'); there = button(); shot('sync-2-after-down')
    for _ in range(3):
        if where() == 'the slider': break
        key('DPAD_UP')
    say(f'{LABEL} / Up again: on {where()}'); key('DPAD_RIGHT', 4); say(f'{LABEL} / Right four times on the slider: {value()}'); shot('sync-3-after-right')
    if there and button(): key('DPAD_CENTER', 13); how = 'with the remote'
    else:
        for _ in range(13): tap('+100 ms', wait=1)
        how = 'by touch, the remote cannot get there'
    time.sleep(1); say(f'{LABEL} / then +100 ms thirteen times {how}: {value()}'); shot('sync-4-after-button'); time.sleep(3)
    panel(2, '5-channel-2-after-a-restart'); panel(1, '6-channel-1-after-a-restart')
    for l in adb('logcat', '-d').splitlines():
        if 'AudioSyncChannel' in l: say('   ', short(l))

def color():
    """Bug 26. The custom theme color on a TV: can the remote leave the brightness slider, up and down, and get to the hex field and Done?"""
    install(); add_playlist(); open_app('Settings'); time.sleep(4); tab('Settings'); time.sleep(3); open_page('Appearance'); time.sleep(2)
    reach('Color Theme', back=True); key('DPAD_CENTER'); time.sleep(2); shot('color-0-themes'); reach('Custom', n=14, back=True); key('DPAD_CENTER'); time.sleep(3)
    def where():
        w, b = focused()
        return w if not b or w != 'no words' else 'the color grid' if b[3] - b[1] > H // 6 else 'the slider'
    def now(): return where(), next((w for w in words() if re.fullmatch('[0-9A-F]{6}', w)), 'no hex')
    def go(way, n, until):
        """Presses until the focus is on something else; every step is written down."""
        path = [now()]
        while len(path) <= n and not until(path[-1][0]): key(way); path.append(now())
        return path
    for r in (1, 2, 3):
        reach('Theme Color', back=True); key('DPAD_CENTER'); time.sleep(3); say(f'{LABEL} / round {r}: opened, on {now()}')
        for way in ('DPAD_DOWN', 'DPAD_UP'):
            path = go(way, 25, lambda w: w == 'the slider')
            if path[-1][0] == 'the slider': break
        say(f'   to the slider: {len(path) - 1} times {way[5:]}, from {path[0]} to {path[-1]}')
        if path[-1][0] != 'the slider': shot(f'color-{r}-no-slider'); stop(f'the slider was not reached: {path}')
        shot(f'color-{r}-1-on-the-slider'); a = now(); key('DPAD_RIGHT', 10); say(f'   ten times Right: {a[1]} to {now()}')
        # Up, back to the grid, to give the color back what Down took from it on the way here.
        path = go('DPAD_UP', 5, lambda w: w != 'the slider'); up = path[-1][0] == 'the color grid'
        say(f'   Up: {"LEFT the slider for the grid" if up else "NOT on the grid"} after {len(path) - 1}: {path}')
        if up:
            key('DPAD_UP', 5); say(f'   five more times Up in the grid: {now()}'); shot(f'color-{r}-2-back-in-the-grid')
            path = go('DPAD_DOWN', 25, lambda w: w == 'the slider'); say(f'   down to the slider again: {path[-1]} after {len(path) - 1}')
        else: shot(f'color-{r}-2-after-up')
        path = go('DPAD_DOWN', 5, lambda w: w != 'the slider'); left = path[-1][0] != 'the slider'
        say(f'   Down: {"LEFT the slider" if left else "STUCK on the slider"} after {len(path) - 1}: {path}'); shot(f'color-{r}-3-after-down')
        if left:   # the hex field opens the TV's own keyboard, which takes the keys until Back closes it
            time.sleep(1); board = 'mInputShown=true' in sh('dumpsys input_method'); say(f'   the keyboard is {"open, closed with Back" if board else "not open"}')
            if board: key('BACK'); time.sleep(1); shot(f'color-{r}-4-keyboard-closed')
        path = go('DPAD_DOWN', 6, lambda w: 'Done' in w); done = 'Done' in path[-1][0]
        say(f'   to Done with the remote: {"yes" if done else "NO"}, {path}'); shot(f'color-{r}-5-to-done'); key('DPAD_CENTER' if done else 'BACK')
        time.sleep(2); say(f'   the dialog is {"still open" if find("Hex Color", wait=2) else "closed"}, with {"Done" if done else "Back"}')
        if find('Hex Color', wait=1): key('BACK'); time.sleep(2)

def cutoff(slow=False):
    """A channel that plays and is cut off, and whose next connection stays silent for ever, while the one after that has video at once:
    how long is the picture gone? The server either ends the first connection or just stops sending on it. For comparison the same cut
    with a good next connection, and with a server that needs 20 s after the cut, which must not be asked to start over.
    With [slow] only the servers that need 20 or 40 s after the cut, twice each."""
    install(); add_playlist(); told = {}
    def watch(name, n, how, silent, left, seconds):
        ctl(8092, f'cut?n={n}&how=closed&silent=0&left=0')   # the build before this one used the same server and left the channel slow
        open_app('Live TV'); time.sleep(10); key('DPAD_DOWN'); typed(str(n)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER'); time.sleep(30)
        shot(f'cutoff-{name}-playing'); adb('logcat', '-c'); before = [e for e in json.loads(ctl(8092, 'log')) if e['path'] == f'/live/{n}.ts']
        if not before or 'end' in before[-1] or 'silent' in before[-1] or 'first' not in before[-1]: stop(f'{name}: channel {n} does not play before the cut')
        t0 = float(sh('date +%s.%N')); ctl(8092, f'cut?n={n}&how={how}&silent={silent}&left={left}'); cut = time.time(); seen = []
        for at in (10, 30, 50, 70, seconds):
            time.sleep(max(0, cut + at - time.time())); shot(f'cutoff-{name}-{at}s'); seen.append((at, [w for w in words() if re.search('econnecting|uffering|aiting|navailable|Retry|Problem', w)]))
        raw = adb('logcat', '-d', '-v', 'epoch').splitlines(); at = lambda l: float(l.split()[0]) - t0
        log = [l for l in raw if re.search(r'\[(TUNE|NO-DATA|CODEC|RECOVER|STALL|FAILOVER|UNAVAILABLE|MPV-RELOAD|RETUNE|FAILURE|LIVE-END)\]', l)]
        open(f'{OUT}/{LABEL}-cutoff-{name}.log', 'w').write('\n'.join(l for l in raw if not REAL or re.search(r' Aerio\w+ *:', l)) + '\n')   # on a real device nothing of other apps
        asks = [e for e in json.loads(ctl(8092, 'log')) if e['path'] == f'/live/{n}.ts' and e['t'] > cut - .5]; since = lambda e, k: round(e[k] - cut, 1) if k in e else None
        good = [since(e, 'first') for e in asks if 'first' in e]; silences = [round(e['end'] - e['t'], 1) for e in asks if 'silent' in e and 'end' in e]
        picture = [round(at(l), 1) for l in log if 'press->firstFrame' in l]
        say(f'{LABEL} / {name}: cut at 0, watched {seconds} s; next connections (opened, silent, first video sent, ended) {[(since(e, "t"), e.get("silent", "no"), since(e, "first"), since(e, "end")) for e in asks]}; pictures after {picture} s; on screen {seen}')
        for l in log:
            if not re.search(r'\[TUNE\] (playUrl|open|format)', l): say(f'    {at(l):6.1f}', re.sub(r'^\s*[\d.]+\s+\d+\s+\d+ ', '', l)[:210])
        told.setdefault(re.sub(r'-\d$', '', name), []).append((len(asks), silences, good[0] if good else None, picture[-1] if picture else None))
    if slow:
        for r in (1, 2):
            watch(f'closed-then-20s-{r}', 5 + r, 'closed', 20, 9, 100)
            watch(f'closed-then-40s-{r}', 15 + r, 'closed', 40, 9, 120)
            watch(f'dispatcharr-then-40s-{r}', 37 + r, 'closed', 40, 9, 110)
    else:
        for r in (1, 2, 3): watch(f'closed-then-silent-{r}', 1 + r, 'closed', 0, 1, 110)
        for r in (1, 2, 3): watch(f'quiet-then-silent-{r}', 11 + r, 'quiet', 0, 1, 130)
        watch('closed-then-good-1', 5, 'closed', 0, 0, 80); watch('quiet-then-good-1', 15, 'quiet', 0, 0, 80)
        watch('closed-then-20s-1', 6, 'closed', 20, 9, 100)
        watch('closed-then-40s-1', 7, 'closed', 40, 9, 120)   # what a shorter wait costs: this server is asked to start over once
        # The same with a Dispatcharr address, whose server may need up to 40 s and must not be asked to start over.
        for r in (1, 2): watch(f'dispatcharr-then-silent-{r}', 35 + r, 'closed', 0, 1, 110)
        watch('dispatcharr-then-40s-1', 38, 'closed', 40, 9, 110)
    for k, v in told.items(): say(f'{LABEL} / {k}: (connections after the cut, seconds the app waited on the silent one, first video sent after, last picture after) {v}')

def late():
    """A server that needs 20 s before it sends anything, on every connection, and then a good stream: how often does the app connect, and
    when is there a picture? Then the same for a channel that is joined while it runs, both without the wait, and a feed that cannot be decoded, which must still get its new player."""
    install(); add_playlist(); told = {}
    def watch(name, n, wait, seconds):
        open_app('Live TV'); time.sleep(10); ctl(8092, f'silent?s={wait}'); key('DPAD_DOWN'); typed(str(n)); time.sleep(.7); key('DPAD_CENTER'); time.sleep(1)
        adb('logcat', '-c'); ctl(8092, 'reset'); t0 = float(sh('date +%s.%N')); key('DPAD_CENTER'); time.sleep(seconds); shot(f'late-{name}'); ctl(8092, 'silent?s=0')
        raw = adb('logcat', '-d', '-v', 'epoch').splitlines(); at = lambda l: float(l.split()[0]) - t0
        log = [l for l in raw if re.search(r'\[(TUNE|NO-DATA|CODEC|RECOVER|STALL|FAILOVER|UNAVAILABLE|MPV-RELOAD)\]', l)]
        open(f'{OUT}/{LABEL}-late-{name}.log', 'w').write('\n'.join(log) + '\n'); asks = [e for e in json.loads(ctl(8092, 'log')) if e['path'] == f'/live/{n}.ts']
        when = lambda q: [round(at(l), 1) for l in log if q in l]; picture = when('press->firstFrame'); rebuilt = when('rebuilding player ch=')
        if not asks: stop(f'{name}: channel {n} was never asked for')
        say(f'{LABEL} / {name}: {seconds} s; connections {len(asks)} {[(e["at"], e.get("ended", "open")) for e in asks]}; first bytes after {when("[TUNE] firstByte")} s; rebuilt after {rebuilt} s; picture after {picture} s; on screen {[w for w in words() if re.search("econnecting|uffering|navailable|Retry", w)]}')
        for l in log:
            if not re.search(r'\[TUNE\] (playUrl|open|format)', l): say(f'    {at(l):6.1f}', re.sub(r'^\s*[\d.]+\s+\d+\s+\d+ ', '', l)[:210])
        told.setdefault(re.sub(r'-\d$', '', name), []).append((len(asks), picture[0] if picture else None, len(rebuilt)))
    for r in (1, 2, 3, 4, 5): watch(f'waits-20s-{r}', 1 + r, 20, 90)
    for r in (1, 2, 3): watch(f'no-wait-{r}', 1 + r, 0, 30)
    for r in (1, 2, 3): watch(f'joined-20s-{r}', 30 + r, 20, 90)
    for r in (1, 2): watch(f'joined-no-wait-{r}', 33 + r, 0, 30)
    for r in (1, 2): watch(f'cannot-be-decoded-{r}', 30, 0, 60)
    watch('waits-20s-cannot-be-decoded-1', 30, 20, 60)
    for k, v in told.items(): say(f'{LABEL} / {k}: (connections, seconds to the picture, new players) {v}')

def tiles():
    """Multiview with two channels, from the guide's menu, on a server that needs 20 s before it sends anything, on every connection: how often
    does each tile connect, does it ever play, and what does it say? Then the same without the wait, and with a server that never sends anything."""
    install(); add_playlist(); told = {}
    def stage(count):
        """Adds the next channel down that is not in yet. The app then puts the focus on Play."""
        for _ in range(4):
            key('DPAD_DOWN'); sh('input keyevent --longpress DPAD_CENTER'); time.sleep(2); w = words()
            if 'Add to Multiview' in w: break
            if 'Remove from Multiview' in w: key('BACK'); time.sleep(1)
        else: stop('no Add to Multiview in the menu')
        reach('Add to Multiview', n=10); key('DPAD_CENTER'); time.sleep(2)
        if not any(x.startswith(f'{count} channel') or x == f'{count} staged' for x in words()): stop(f'{count} channels are not staged')
    def watch(name, wait, seconds):
        open_app('Live TV'); time.sleep(10); stage(1); stage(2); shot(f'tiles-{name}-staged'); w, _ = focused()
        if 'Play' not in w: stop(f'the focus is not on Play but on {w}')
        ctl(8092, f'silent?s={wait}'); adb('logcat', '-c'); ctl(8092, 'reset'); t0 = float(sh('date +%s.%N')); key('DPAD_CENTER'); seen = []; shots = [30, 60]
        while float(sh('date +%s.%N')) - t0 < seconds:
            t = float(sh('date +%s.%N')) - t0; x = [v for v in words() if re.search(r"econnecting|uffering|navailable|Retry|data|couldn't|onnecting|aiting", v)]
            if not seen or seen[-1][1] != x: seen.append((round(t), x))
            if shots and t > shots[0]: shot(f'tiles-{name}-{shots.pop(0)}s')
            time.sleep(2)
        shot(f'tiles-{name}-end'); asks = [e for e in json.loads(ctl(8092, 'log')) if e['path'].startswith('/live/')]; ctl(8092, 'silent?s=0')
        raw = adb('logcat', '-d', '-v', 'epoch').splitlines(); at = lambda l: float(l.split()[0]) - t0
        log = [l for l in raw if re.search(r'\[(TUNE|RECOVER|FAILURE|STALL|FEED|MV)\]|MultiviewScreen|TileLiveCalls', l)]
        open(f'{OUT}/{LABEL}-tiles-{name}.log', 'w').write('\n'.join(log) + '\n'); by = {}
        for e in asks: by.setdefault(e['path'], []).append((e['at'], e.get('ended', 'open')))
        if len(by) < 2: stop(f'{name}: only {list(by)} asked for')
        when = lambda q: [round(at(l), 1) for l in log if q in l]; picture = when('press->firstFrame'); failed = when('[FAILURE] tile')
        say(f'{LABEL} / {name}: {seconds} s; connections {by}; first bytes after {when("[TUNE] firstByte")} s; pictures after {picture} s; connected again after {when("re-priming")} s; failure card after {failed} s; on screen {seen}')
        for l in log:
            if re.search(r'\[(RECOVER|FAILURE)\]|press->firstFrame|overlay retry', l): say(f'    {at(l):6.1f}', re.sub(r'^\s*[\d.]+\s+\d+\s+\d+ ', '', l)[:210])
        told.setdefault(re.sub(r'-\d$', '', name), []).append((sum(map(len, by.values())), picture, failed))
    for r in (1, 2, 3): watch(f'waits-20s-{r}', 20, 110)
    for r in (1, 2): watch(f'no-wait-{r}', 0, 40)
    watch('waits-35s-1', 35, 110)   # longer than the 30 s the tile's connection used to get
    watch('never-sends-1', 600, 80)   # the tile must still say so
    for k, v in told.items(): say(f'{LABEL} / {k}, two tiles: (connections, seconds to a picture, seconds to a failure card) {v}')

def rail():
    """Back to the settings list on a TV, from any page, without a new start of the app."""
    for i in range(8):
        w, b = focused()
        if b and b[2] < W * .28 and b[1] > 200: break
        # Back on the tab bar leaves Settings, so from there go down; from a page the list is to the left.
        key('DPAD_DOWN' if b and b[1] < 200 else 'DPAD_LEFT' if i % 2 == 0 else 'BACK'); time.sleep(1)
    else: stop(f'no way back to the settings list, the focus is on {focused()}')
    for _ in range(14):
        if 'Playlists' in focused()[0]: return
        key('DPAD_UP')
    stop(f'the top of the settings list was not reached, the focus is on {focused()}')

def pick(setting, value):
    """Sets one value on the Player page."""
    rail(); open_page('Player'); reach(setting, back=True); key('DPAD_CENTER'); time.sleep(1.5); reach(value, n=8, back=True); key('DPAD_CENTER'); time.sleep(1.5); say(f'   {setting}: chose {value!r}; on screen {words()[-14:]}')

def choices():
    """Recommended Settings on a TV: does it check on every opening, and does an unticked suggestion stay unticked."""
    add_dispatcharr('sweep: generation'); time.sleep(15); settings_root()
    def rows_now():
        w = words(); ts = ('Match Frame Rate', 'Startup Refresh Rate', 'Surround Sound Passthrough', 'Buffer Size', 'Request Timeout', 'Max Retries')
        return {t: next((x for x in w[i:i + 4] if x in ('On', 'Off')), '?') for i, t in enumerate(w) if t in ts}, next((x for x in w if x.startswith('Apply ')), 'no Apply'), next((x for x in w if x.startswith('Applied')), 'nothing applied yet')
    def note(name): time.sleep(3); shot(f'choices-{name}'); say(f'{LABEL} / {name}: {rows_now()}; the remote is on {focused()[0]!r}')
    open_page('Recommended Settings'); note('1-first-opening')
    pick('Startup Refresh Rate', '50 Hz'); pick('Buffer Size', 'Extra Large'); pick('Match Frame Rate', 'Always')
    rail(); open_page('Recommended Settings'); note('2-opened-again-without-check-again')
    if len(rows_now()[0]) < 2: stop('fewer than two suggestions to choose from')
    reach('Buffer Size'); key('DPAD_CENTER'); note('3-one-unticked'); reach('Apply '); key('DPAD_CENTER'); note('4-after-apply')
    key('DPAD_CENTER'); note('5-ok-pressed-again'); key('DPAD_UP'); note('6-up-from-apply'); key('DPAD_CENTER'); note('7-ticked-again')
    reach('Apply '); key('DPAD_CENTER'); note('8-all-applied'); key('DPAD_DOWN'); say('   Down then goes to', repr(focused()[0])); key('DPAD_UP'); say('   and Up to', repr(focused()[0]))

def infobar():
    """The player's info card and the Record page on a channel without a guide, on a server account that may record. Nothing is recorded."""
    add_dispatcharr('sweep: generation'); time.sleep(15); open_app('Live TV', 8094); time.sleep(12); mark = re.compile(r'\d+h|\d+ h |\d{1,2}:\d\d')
    if TV: key('DPAD_DOWN', 2); key('DPAD_CENTER'); time.sleep(1); key('DPAD_CENTER')
    else: tap('Live TV', last=True); time.sleep(3); tap('Channel 5')
    time.sleep(12); wake = 'input keyevent KEYCODE_DPAD_CENTER' if TV else f'input tap {W//2} {H//2}'; place = None; card = []
    if not any(e['path'].startswith('/proxy/ts/stream/') for e in json.loads(ctl(8094, 'log'))): stop('no channel is playing')
    for _ in range(4):
        sh(wake); ns = nodes(); shot('infobar-1-card'); got = [n['text'] for n in ns if n['text']]
        if len(got) > len(card): card = got
        n = next((n for n in ns if 'Record' in (n['text'], n['desc'])), None)
        if n: place = (n['x'], n['y'])
        time.sleep(8)
    say(f'{LABEL} / card: times on it {[x for x in card if mark.search(x)]}; all of it {card}')
    if not place: say('   no Record button seen'); return
    for _ in range(4):
        sh(f'{wake}; sleep 0.8; input tap {place[0]} {place[1]}'); time.sleep(2); w = words()
        if any('ecording' in x for x in w): break
        time.sleep(8)
    shot('infobar-2-record'); say(f'{LABEL} / Record: times on it {[x for x in w if mark.search(x)]}; all of it {w}')

def errors():
    """What the app says when a playlist cannot be loaded: a server name that does not exist, a server that answers 503,
    and a refresh of a saved playlist while the server answers 503."""
    install(); tap('Other source types'); tap('M3U Playlist'); field('Name', 'Test'); first = True
    words_of_failure = re.compile(r'HTTP \d|esolve|://|localhost|example|rror|can.t reach|ailed|could not|too long', re.I)
    def note(name):
        """Waits up to 90 s for a line about the failure; every line that names the server is counted."""
        end = time.time() + 90; w = []
        while time.time() < end:
            w = [x for x in words() if words_of_failure.search(x) and not re.match(r'https?://', x)]
            if w: break
            time.sleep(2)
        shot(f'errors-{name}'); say(f'{LABEL} / {name}: {w or "no line about it, on screen " + repr(words())}; names the server: {"yes" if any(re.search("example|localhost|127.0", x) for x in w) else "no"}')
    def test(name, url):
        nonlocal first
        if not first:
            for _ in range(3): sh(f'input swipe {W//2} {H*4//10} {W//2} {H*8//10} 300'); time.sleep(.5)
            e = next((n for n in nodes() if 'EditText' in n['cls'] and '://' in n['text']), None) or stop('the address field is not on screen')
            sh(f'input tap {e["x"]} {e["y"]}'); time.sleep(1.5); sh('input keyevent 123 ' + '67 ' * 60); time.sleep(1)
            if 'mInputShown=true' in sh('dumpsys input_method'): sh('input keyevent 4'); time.sleep(1)
        first = False; field('M3U URL', url)
        for _ in range(5):
            n = find('Test Connection', wait=1)
            if n and n['y'] < H * 9 // 10: break
            sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 300'); time.sleep(1)
        tap('Test Connection'); note(name)
    test('1-no-such-server', 'http://tv.example.test/list.m3u')
    ctl(8092, 'mode?m=down'); test('2-server-answers-503', 'http://localhost:8092/list.m3u'); ctl(8092, 'mode?m=ok')
    install(); add_playlist(); open_app('Settings')
    if TV:
        tab('Settings'); time.sleep(3); playlist_page(); ctl(8092, 'mode?m=down')
        key('DPAD_CENTER'); note('3-refresh-fails'); ctl(8092, 'mode?m=ok'); return
    tap('Settings', last=True); time.sleep(3); tap('Test'); time.sleep(3)
    ctl(8092, 'mode?m=down')
    for _ in range(6):
        n = find('Refresh Playlist', wait=1)
        if n and n['y'] < H * 85 // 100: break
        sh(f'input swipe {W//2} {H*7//10} {W//2} {H*4//10} 300'); time.sleep(1)
    tap('Refresh Playlist'); note('3-refresh-fails'); ctl(8092, 'mode?m=ok')

def banner():
    """The Channel Preview banner on channels with a guide (odd numbers) and without (even numbers)."""
    install(); add_playlist(guide=True); open_app('Settings'); time.sleep(4); tab('Settings'); time.sleep(3); open_page('Live TV'); reach('Channel Preview'); key('DPAD_CENTER'); time.sleep(2)
    open_app('Live TV'); time.sleep(12); wrong = []; real = bare = 0
    for r in range(3):
        for n in range(1, 9):
            if focused()[1] is None and r == 0 and n == 1: key('DPAD_DOWN')
            time.sleep(1.2); w = words(); top = [x for x in w if re.search(r'min left|\d - \d|m - \d', x)]; name = next((x for x in w if re.fullmatch(r'Channel \d+', x)), '?')
            if r == 0 and n < 5: shot(f'banner-step-{n}')
            real += any('Program' in x or 'filler' in x for x in w[:4]) and bool(top); bare += name in w[:2] and not top
            say(f'{LABEL} / round {r + 1}, step {n}: banner words {w[:6]}; times {top}')
            if any(int((re.search(r'(\d+) h', x) or [0, 0])[1]) >= 3 for x in top if 'left' in x): wrong.append((r + 1, n, top))
            key('DPAD_DOWN')
        open_app('Live TV'); time.sleep(12)
    say(f'{LABEL}: "left" of 3 hours or more in {len(wrong)} of 24 steps, no program is longer than 1 hour: {wrong}; a real program with its times in {real} steps, no times at all in {bare}')
    if not real: stop('no channel showed a real program, so the guide did not load')

def listrow():
    """The channel list on a phone: the row, and Record from the row's menu, on a channel with a guide (1) and without (2). Nothing is recorded."""
    install(); add_playlist(guide=True); open_app('Live TV'); time.sleep(12)
    if find('Show List', wait=3): tap('Show List'); time.sleep(4)
    if not find('Show Guide', wait=5): stop('the channel list is not on screen')
    mark = re.compile(r'\d+ ?h|\d+ ?m(in)?\b|\d{1,2}:\d\d'); shot('listrow-1-list')
    for name, kind in (('Channel 1', 'with a guide'), ('Channel 2', 'without a guide')):
        ns = [n for n in nodes() if n['text']]; at = next((n for n in ns if n['text'] == name), None) or stop(f'no {name} in the list')
        # A row is as high as the way to the next channel's name.
        below = min((n['y'] for n in ns if re.fullmatch(r'Channel \d+', n['text']) and n['text'] != name and n['y'] > at['y'] + 60), default=at['y'] + 250)
        say(f"{LABEL} / {name}, {kind}: row {[n['text'] for n in ns if at['y'] - 40 <= n['y'] < below - 40]}")
        sh(f'input swipe {at["x"]} {at["y"]} {at["x"]} {at["y"]} 1200'); time.sleep(2); w = words(); shot(f'listrow-{name[-1]}-menu')
        button = next((x for x in w if x in ('Record from Now', 'Record')), None) or stop(f'no Record in the menu: {w}')
        say(f"{LABEL} / {name}: menu says {button!r}, Program Info {'offered' if 'Program Info' in w else 'not offered'}")
        tap(button); time.sleep(3); w = words(); shot(f'listrow-{name[-1]}-record')
        # A program shows its times here, a channel without one says how long it records.
        if 'End Late' not in w and not any('Records ' in x for x in w): stop(f'the Record page did not open: {w}')
        say(f'{LABEL} / {name}: Record page, times {[x for x in w if mark.search(x) and not re.fullmatch(r"[0-9]+ min", x)]}')
        key('BACK'); time.sleep(3)

def startover():
    """Catch-up from the start, with the TV remote. A program that is on: is "Watch from Start" offered, what is asked of the server, and
    does it go on when the server sends 20 s at a time? A program that is over, watched for 100 s: what do Watch and "Play from
    Beginning" ask for? Channel 1 has catch-up, channel 2 has none. Programs last an hour, on the hour."""
    add_dispatcharr('sweep: generation'); time.sleep(20)
    def asked(): return [e for e in json.loads(ctl(8094, 'log')) if e['path'] == 'POST /api/catchup/sessions/']
    def into(e): return int(e['start'][14:16]) * 60 + int(e['start'][17:19])   # seconds from the hour, so from the program's start
    def menu(name, down=1, left=0):
        """Opens the guide anew and the menu of a cell of it; returns its words. The first Down goes from the tabs to channel 1."""
        open_app('Live TV', 8094); time.sleep(12); key('DPAD_DOWN', down); key('DPAD_LEFT', left)
        sh('input keyevent --longpress DPAD_CENTER'); time.sleep(2); shot(f'startover-{name}'); w = words()
        say(f"{LABEL} / {name}: menu {w[:14]}"); return w
    def play(choice, seconds, name):
        ctl(8094, 'reset'); adb('logcat', '-c'); reach(choice, n=6); key('DPAD_CENTER'); time.sleep(seconds); a = asked(); shot(f'startover-{name}-playing')
        say(f"{LABEL} / {name}: {choice!r} for {seconds} s; sessions asked for, seconds into the program: {[into(e) for e in a]}, channel {sorted({e['channel'] for e in a})}, minutes {[e['minutes'] for e in a]}; on screen {words()[:10]}")
        for l in adb('logcat', '-d').splitlines():
            if '[CATCHUP]' in l: say('   ', short(l))
        return a
    while not 5 <= time.gmtime().tm_min < 30: time.sleep(20)
    hour = time.gmtime().tm_hour; w = menu('1-on-now'); menu('2-no-catch-up', down=2)
    if f'Program {hour}' not in w: stop('the menu is not that of the program that is on')
    if 'Watch from Start' in w:
        for r in (1, 2, 3):
            menu(f'3-whole-{r}'); play('Watch from Start', 30, f'3-whole-{r}')
        ctl(8094, 'part?s=20'); menu('4-parts'); play('Watch from Start', 100, '4-parts'); 
        # The provider has 20 s and never more: the player must wait, ask three times and give up, once.
        ctl(8094, 'part?s=20&then=1'); menu('4-no-more'); play('Watch from Start', 28, '4-no-more'); t0 = time.time()
        while time.time() - t0 < 260 and 'giving up' not in adb('logcat', '-d'): time.sleep(2)
        shot('startover-4-gave-up'); time.sleep(70); say(f'{LABEL} / 4-no-more: gave up after {time.time() - t0 - 42:.0f} s; sessions asked for, seconds into the program: {[(e["t"], into(e)) for e in asked()]}')
        for l in adb('logcat', '-d').splitlines():
            if 'CatchupNextPart' in l: say('   ', short(l))
        ctl(8094, 'part?s=0')
        # Skipping forward must stop short of live: 10 presses of Right in the hidden controls.
        menu('5-skip'); play('Watch from Start', 15, '5-skip'); ctl(8094, 'reset'); key('DPAD_RIGHT', 30); time.sleep(8); shot('startover-5-skipped')
        say(f'{LABEL} / 5-skip: 30 times Right at minute {time.gmtime().tm_min}; seconds into the program asked for: {[into(e) for e in asked()]}; on screen {words()[:10]}')
    for left in range(1, 8):   # a press goes half an hour back
        w = menu('6-over-new', left=left)
        if f'Program {(hour - 1) % 24}' in w and 'Watch' in w: break
    else: stop('no program that is over was found to the left')
    say(f"{LABEL}: before it was watched, Play from Beginning offered: {'Play from Beginning' in w}"); play('Watch', 100, '6-over-new'); key('BACK'); time.sleep(4)
    menu('7-over-watch', left=left); play('Watch', 25, '7-over-watch')
    for r in (1, 2, 3):
        w = menu(f'8-over-beginning-{r}', left=left)
        if 'Play from Beginning' not in w: say(f'{LABEL}: no Play from Beginning'); break
        play('Play from Beginning', 25, f'8-over-beginning-{r}')

def pink():
    """How much of the screen has the made-up logos' color, in thousandths."""
    d = adb('exec-out', 'screencap', text=False); r, g, b = d[16::16], d[17::16], d[18::16]
    return round(1000 * sum(x > 240 and y < 20 and z > 240 for x, y, z in zip(r, g, b)) / max(1, len(b)), 1)

def logos():
    """The server of the logos answers 503 while the guide opens, and is good again 15 s later. Are the logos there 100 s after that, with
    the guide left alone? After going to Settings and back? And after the app was started again, which shows that they can be loaded? The app's stored pictures are deleted before every round."""
    install(); add_playlist(); came = 0
    asked = lambda: [e for e in json.loads(ctl(8092, 'log')) if e['path'].startswith('/logo/')]
    for r in (1, 2, 3):
        ctl(8092, 'logos?down=1'); sh(f'am force-stop {PKG}'); sh(f'run-as {PKG} rm -rf cache'); open_app('Live TV'); time.sleep(15); a = pink(); shot(f'logos-{r}-1-server-down')
        bad = [e['answer'] for e in asked()]
        if not bad or 200 in bad: stop(f'the guide did not ask for its logos while the server was down: {bad}')
        ctl(8092, 'logos?down=0'); ctl(8092, 'reset'); time.sleep(100); b = pink(); again = len(asked()); shot(f'logos-{r}-2-server-good-100s')
        tab('Settings'); time.sleep(3); tab('Live TV'); time.sleep(12); c = pink(); shot(f'logos-{r}-3-guide-reopened'); came += b > 1
        open_app('Live TV'); time.sleep(20); d = pink(); shot(f'logos-{r}-4-app-restarted')
        say(f'{LABEL} / round {r}: {len(bad)} logos asked for and refused; logo color on screen {a} of 1000; server good for 100 s: asked again {again}, color {b}; after Settings and back: color {c}; after the app was started again: color {d}')
        if d <= 1: stop('no logo after a new start either, so this says nothing')
    say(f'{LABEL}: logos came back by themselves {came} of 3 times')

def relearn():
    """A channel stalls after a silence of 9 s, so its next start waits up to 10 s. 40 minutes later that has expired. Then a silence of 3 s
    stalls it: how long does the start after that wait? A channel of its own for every round; the feed is even in the starts that are timed."""
    install(); add_playlist(); told = []
    def learned(name): return [m[0] for l in open(f'{OUT}/{LABEL}-{name}.log') for m in [re.search(r'start buffer \d+ -> \d+ ms', l)] if m]
    def first(name): m = re.search(r'press->firstFrame (\d+)ms', open(f'{OUT}/{LABEL}-{name}.log').read()); return int(m[1]) if m else None
    for r in (1,) if REAL else (1, 2, 3):   # a round takes about 50 minutes where the clock is not moved
        ch = 1 + r; n = f'round{r}'
        uneven(f'{n}-1-long-silence', ch, 70, 'feeds?ahead=4&quiet=9'); a = learned(f'{n}-1-long-silence')
        if not a: stop('nothing was learned from the long silence')
        uneven(f'{n}-2-start-after-it', ch, 25, 'feeds?ahead=2&quiet=0')
        if REAL:   # its clock is not moved, so this is waited for: in the guide, with a key now and then so that the TV stays on
            open_app('Live TV'); time.sleep(10); t0 = time.time(); k = 0
            while time.time() - t0 < 40 * 60:
                time.sleep(120); k += 1
                if not in_front(): stop('something else is in front, so somebody may be using the TV')
                key('DPAD_UP' if k % 2 == 0 else 'DPAD_DOWN')
        else: forward(40 * 60)
        uneven(f'{n}-3-40-minutes-later', ch, 25, 'feeds?ahead=2&quiet=0')
        uneven(f'{n}-4-short-silence', ch, 50, 'feeds?ahead=2&quiet=3'); b = learned(f'{n}-4-short-silence')
        uneven(f'{n}-5-start-after-it', ch, 25, 'feeds?ahead=2&quiet=0')
        told.append((a[-1], b[-1] if b else 'nothing', [first(f'{n}-{k}') for k in ('2-start-after-it', '3-40-minutes-later', '5-start-after-it')]))
        say(f'{LABEL} / {n}: learned from 9 s of silence: {told[-1][0]}; 40 minutes later, from 3 s: {told[-1][1]}; ms to the picture after the long silence, 40 minutes later, after the short silence: {told[-1][2]}')

LEAGUES = ('News', 'Hockey | NHL', 'Hockey | AHL', 'Films', 'Music', 'Hockey | WHL')
def refresh_list(gone):
    """Takes groups out of the playlist, and has the app load it again with Refresh Playlist."""
    ctl(8092, f'gone?n={gone}'); open_app('Settings'); tab('Settings'); time.sleep(3); playlist_page(); ctl(8092, 'reset'); key('DPAD_CENTER'); asked_for(8092, '/list.m3u'); time.sleep(20)

def groups_panel():
    """The groups in the guide's Groups panel, from the top."""
    open_app('Live TV'); time.sleep(12); key('DPAD_DOWN', 2)
    for _ in range(3):
        sh('input keyevent --longpress KEYCODE_DPAD_LEFT'); time.sleep(2)
        if find('Groups', wait=1): return [w for w in dict.fromkeys(words()) if w in LEAGUES]
    stop('Hold Left did not open the Groups panel')

def manage():
    n = next((n for n in nodes() if n['desc'].startswith('Manage groups')), None) or stop('no Manage groups button')
    sh(f'input tap {n["x"]} {n["y"]}'); time.sleep(3); tap('Manual'); time.sleep(3)

def one_up(name):
    """Moves a group up one place in Manual order. If it is Off after that, a fault of its own (issue 270), it is turned On again."""
    groups_panel(); manage(); reach(name); pick_up(name); press(19, .1); time.sleep(1); press(4, .1); time.sleep(1)
    if find('Manual', wait=1):
        if state(name) == 'Off': say(f'  {name} was Off after it was put down (issue 270), turned On again'); key('DPAD_CENTER'); time.sleep(1)
        key('BACK')
    time.sleep(3)

def gone():
    """Manual order. A group has no channels in the playlist for a while, meanwhile another group is moved up one place. Where is the first group
    when its channels are back?"""
    install(); ctl(8092, 'gone?n=5'); add_playlist(); one_up('Hockey | NHL'); bottom = 0
    for r, (name, k, other) in enumerate((('Hockey | AHL', 2, 'Films'), ('News', 0, 'Music'), ('Hockey | NHL', 1, 'Hockey | AHL')), 1):
        a = groups_panel(); shot(f'gone-{r}-1-before'); refresh_list(f'{k},5'); b = groups_panel()
        if name in b: stop(f'{name} is still there: {b}')
        one_up(other); c = groups_panel(); refresh_list('5'); d = groups_panel(); shot(f'gone-{r}-2-back')
        if name not in d: stop(f'{name} did not come back: {d}')
        bottom += d[-1] == name; say(f'{LABEL} / round {r}: {a}; without {name}, {other} moved up: {c}; {name} back: {d}')
    say(f'{LABEL}: came back at the bottom {bottom} of 3 times')

def similar():
    """Manual order and a group that is new in the playlist: where is it with the option off and on?"""
    install(); ctl(8092, 'gone?n=5'); add_playlist(); one_up('Hockey | NHL'); say(f'{LABEL} / at first: {groups_panel()}')
    refresh_list(''); say(f'{LABEL} / Hockey | WHL is new, option off: {groups_panel()}'); shot('similar-1-off'); manage()
    for want in ('On', 'Off', 'On'):
        ns = nodes(); r = next((n for n in ns if n['text'] == 'New Groups Next to Similar Ones'), None) or stop('no such option in Manual order')
        b = next((n for n in ns if n['text'] == want and abs(n['y'] - r['y']) < 25), None) or stop(f'no {want} beside the option')
        sh(f'input tap {b["x"]} {b["y"]}'); time.sleep(2); shot(f'similar-2-option-{want}'); key('BACK'); time.sleep(2)
        say(f'{LABEL} / option {want}, after a restart: {groups_panel()}'); shot(f'similar-3-panel-{want}')
        manage()

def back():
    """Back from a channel to the guide, first with no other tab opened, then with four. Reads the app's own log: from the Back press until
    the guide takes the buttons. The app waits 300 ms of that for a second press."""
    add_dispatcharr('sweep: generation'); time.sleep(20)
    def stamp(l): m = re.search(r'(\d+):(\d+):(\d+)\.(\d+)', l); return ((int(m[1]) * 60 + int(m[2])) * 60 + int(m[3])) * 1000 + int(m[4])
    def rounds(what, n=8):
        got = []
        for r in range(1, n + 1):
            adb('logcat', '-c'); key('DPAD_CENTER'); time.sleep(9)
            if r == 1: shot(f'back-{what}-1-channel')
            key('BACK'); time.sleep(8); ls = app_log('AerioFocus'); a = [l for l in ls if 'key Back' in l]
            b = [l for l in ls if 'grid focus gained' in l and a and stamp(l) > stamp(a[0])]
            if not a or not b: say(f'  {what} / round {r}: does not count, Back seen {len(a)}, guide seen {len(b)}'); shot(f'back-{what}-{r}-not'); continue
            got.append(stamp(b[0]) - stamp(a[0]))
        shot(f'back-{what}-2-guide')
        say(f'{LABEL} / {what}: {len(got)} of {n} rounds, middle {sorted(got)[len(got) // 2] if got else None} ms, all {got}')
        return got
    def guide(): tab('Live TV'); time.sleep(4); key('DPAD_DOWN', 2); time.sleep(2)
    def close_mini(): sh('input keyevent --longpress KEYCODE_DPAD_RIGHT'); time.sleep(4)   # while it plays, Up does not reach the tab bar
    say('memory:', sh('grep MemTotal /proc/meminfo').strip())
    open_app('Live TV', 8094); time.sleep(12); key('DPAD_DOWN', 2); a = rounds('no other tab opened'); close_mini()
    for name in ('Movies', 'TV Shows', 'Settings'): tab(name); time.sleep(6)
    guide(); b = rounds('Movies, TV Shows and Settings opened')
    # The tabs that come back later must still open.
    close_mini(); tab('Movies'); time.sleep(4); shot('back-movies-afterwards'); say(f'{LABEL} / Movies afterwards: a movie is on screen: {bool(find("Movie", wait=5) or [n for n in nodes() if n["text"].startswith("Movie ")])}')
    if len(a) < 5 or len(b) < 5: stop('too few rounds count')

def bar_refresh(until):
    """The round Refresh button left of the tabs, with the remote; then waits until the made-up server was asked for [until]."""
    for _ in range(8):
        w, b = focused()
        if b and b[3] < 200: break
        key('DPAD_UP')
    reach('Refresh channels and guide', way='DPAD_LEFT', n=12); ctl(8092, 'reset'); key('DPAD_CENTER'); asked_for(8092, until)

def log_focus():
    """What the app's own log says has the remote's focus. The screen reader sees no name on a poster."""
    ls = [l.split(' -> ')[-1].strip() for l in app_log('AerioFocus') if '[FOCUS]' in l and ' -> ' in l]; return ls[-1] if ls else 'nothing'

def backsearch():
    """Movies, a search, one of its titles, Back: are the search and its results still there? Three titles, one after another."""
    add_dispatcharr('sweep: generation'); time.sleep(30); kept = 0
    for r in (1, 2, 3):
        name = f'Movie 01-000{r}'; open_app('Movies', 8094); time.sleep(5)
        for _ in range(3):   # a press can come too late and go one tab too far
            tab('Movies'); time.sleep(6)
            if find('All Movies', wait=4): break
        else: stop('the Movies tab did not open')
        key('DPAD_DOWN')   # goes past the row with Search and the row of groups, to the posters
        for _ in range(4):
            if log_focus().startswith('header:'): break
            key('DPAD_UP')
        for way in ('DPAD_LEFT',) * 4 + ('DPAD_RIGHT',) * 4:
            if log_focus() == 'header:Search': break
            key(way)
        else: stop(f'the focus never reached Search, it is on {log_focus()}')
        key('DPAD_CENTER'); time.sleep(4)
        for _ in range(3):   # the field opens without always taking the typing at once
            f = next((n for n in nodes() if 'EditText' in n['cls']), None) or stop('no search field')
            if f['text'] == f'01-000{r}': break
            sh(f'input tap {f["x"]} {f["y"]}'); time.sleep(2); sh('input keyevent 123 ' + '67 ' * 12); sh(f"input text '01-000{r}'"); time.sleep(3)
        time.sleep(4)
        if 'mInputShown=true' in sh('dumpsys input_method'): sh('input keyevent 4'); time.sleep(2)
        def state(): w = words(); return f'01-000{r}' in w, sorted(x for x in w if re.match(r'Movie 0\d-', x))
        a = state(); shot(f'backsearch-{r}-1-found')
        if a != (True, [name]): stop(f'the search did not find just {name}: {a}, {words()}')
        for _ in range(6):
            if name in log_focus(): break
            key('DPAD_DOWN')
        else: stop(f'the focus never reached {name}, it is on {log_focus()}')
        key('DPAD_CENTER'); time.sleep(6); w = words()
        if not any(x.startswith(('Play', 'Resume')) for x in w): stop(f'the page of the movie did not open: {w}')
        shot(f'backsearch-{r}-2-title'); key('BACK'); time.sleep(5); b = state(); shot(f'backsearch-{r}-3-back'); kept += b == a
        say(f'{LABEL} / round {r}: found {a[1]}, opened it; Back: the search is {"still there" if b[0] else "GONE"}, {len(b[1])} titles on screen, the remote is on {log_focus()}')
    say(f'{LABEL}: the search was kept {kept} of 3 times')

def alarms():
    """When the app's reminder alarms go off, from the system's own list."""
    d = sh('dumpsys alarm'); return sorted({m[1] for b in re.split(r'\n\s*(?=(?:RTC|ELAPSED)\w* #|\w+ #\d+: Alarm)', d) if PKG in b[:600] and 'ReminderBroadcastReceiver' in b[:600] for m in [re.search(r'origWhen=([\d-]+ \d+:\d+)', b)] if m})

def moved():
    """Reminders on four shows. The next guide has the first 30 minutes later, the second 30 minutes earlier, the third 2 hours later and the
    fourth where it was. When do the alarms go off before and after? A reminder goes off 5 minutes before its show."""
    for n in (1, 2, 3, 4): ctl(8092, f'move?n={n}&m=0')
    install(); add_playlist(guide=True)
    def menu(n):
        """Opens the guide anew and goes along channel [n] until the menu that a held OK opens is that of its Moving Show."""
        open_app('Live TV'); time.sleep(15); key('DPAD_DOWN', n); seen = []
        for _ in range(12):
            sh('input keyevent --longpress DPAD_CENTER'); time.sleep(2); w = words(); seen.append(next((x for x in w if 'Program ' in x or 'Moving' in x), w[:3]))
            if f'Moving Show {n}' in w and 'Cancel' in w: return w
            if 'Cancel' in w: key('BACK'); time.sleep(1)
            key('DPAD_RIGHT')
        stop(f'the menu of Moving Show {n} never opened, only those of {seen}')
    for n in (1, 2, 3, 4):
        menu(n); old = alarms(); reach('Set Reminder', n=14); key('DPAD_CENTER'); time.sleep(3); got = alarms()
        say(f'{LABEL} / Moving Show {n}: reminder set; alarm {[a for a in got if a not in old] or "the same time as another one"}')
    shot('moved-1-set'); first = alarms()
    if not first: stop('no alarm of the app is in the system list: ' + '; '.join(l.strip() for l in sh('dumpsys alarm').splitlines() if PKG in l)[:600])
    for n, m in ((1, 30), (2, -30), (3, 120)): ctl(8092, f'move?n={n}&m={m}')
    adb('logcat', '-c'); bar_refresh('/guide.xml'); time.sleep(45); after = alarms()
    say(f'{LABEL}: alarms before: {first}; after the new guide: {after}')
    for l in adb('logcat', '-d').splitlines():
        if '[REMINDER]' in l: say('   ', short(l))
    for n, what in ((1, '30 minutes later'), (2, '30 minutes earlier'), (3, '2 hours later'), (4, 'not moved')):
        w = menu(n); shot(f'moved-2-menu-{n}')
        say(f'{LABEL} / Moving Show {n}, {what}: the menu on its new place says {"Cancel Reminder, so it HAS one" if "Cancel Reminder" in w else "Set Reminder, so it has NONE" if "Set Reminder" in w else w}')

def guidesave():
    """A guide of 7894 channels, stored once and then again four times with the Refresh button. The times are the app's own."""
    install(); add_playlist(guide=True)
    def saves(): return [int(m[1]) for l in app_log('PlaylistRepo') for m in [re.search(r'\[EPG\] cache save: \d+ programmes in \d+ batches, (\d+) ms', l)] if m]
    def wait(n):
        end = time.time() + 900
        while time.time() < end:
            if len(saves()) >= n: return
            time.sleep(5)
        stop(f'save {n} never came: {[short(l) for l in app_log("PlaylistRepo")][-8:]}')
    wait(1); time.sleep(20); a = saves(); say(f'{LABEL}: the first guide, saved in {a} ms'); open_app('Live TV'); time.sleep(40); b = saves(); say(f'{LABEL}: after a new start, saves {b} ms'); got = []
    for r in (1, 2, 3, 4):
        adb('logcat', '-c'); bar_refresh('/guide.xml'); wait(1); time.sleep(10); got += saves()
        for l in app_log('PlaylistRepo'):
            if 'cache save' in l: say(f'  refresh {r}:', short(l))
    shot('guidesave-guide'); say(f'{LABEL}: saved again after Refresh, middle {sorted(got)[len(got) // 2]} ms, all {got}')

def unchanged():
    """A list of 7894 channels from a server that says whether it changed. Turning Background Refresh off and on again makes Android run the
    app's own background refresh within a minute, so no clock is moved and no night is waited for. Four with the same list, then one with a changed list."""
    install(); add_playlist(); time.sleep(30)
    def background(what, again=True):
        open_app('Settings'); time.sleep(4); tab('Settings'); time.sleep(3); open_page('General'); reach('Background Refresh', back=True)
        key('DPAD_CENTER'); time.sleep(5); ctl(8092, 'reset'); adb('logcat', '-c'); key('DPAD_CENTER')   # off, then on
        # The open app has a player ready, and puts the refresh off for it (issue 250). So the app is left and closed as Android does it, and
        # the refresh that was put off runs without it.
        time.sleep(4); sh('input keyevent 3')
        for _ in range(8):
            time.sleep(3); sh(f'am kill {PKG}')
            if not pid(): break
        else: stop(f'{what}: the app did not close')
        t0 = time.time(); done = []
        while not done and time.time() - t0 < 300:
            # It starts by itself after half a minute or so. Ordering it while it runs would cancel it, so only when the app is not running.
            time.sleep(5); j = job() if time.time() - t0 > 60 and not pid() else None
            if j: sh(f'cmd jobscheduler run -f -n androidx.work.systemjobscheduler {PKG} {j} 2>&1 | grep -q unning || cmd jobscheduler run -f {PKG} {j}')
            time.sleep(4); done = [l for l in app_log('PlaylistRefreshWorker') if 'Background refresh OK' in l or 'EPG cache is fresh' in l]
        for l in app_log('PlaylistRefreshWorker'):
            if 'failed' in l or 'threw' in l or 'Exception' in l: say('    not finished the first time:', short(l))
        if not done:
            shot(f'unchanged-{what}-none'.replace(' ', '-'))
            if again: say(f'  {what}: no background refresh ran, so this round is done once more'); return background(what, False)   # a TV emulator's setup window can take the key presses
            stop(f'{what}: no background refresh ran')
        time.sleep(5); log = [e for e in json.loads(ctl(8092, 'log')) if e['path'] == '/list.m3u']; kept = [l for l in app_log('PlaylistRepo') if 'unchanged (304)' in l]
        say(f'{LABEL} / {what}: list asked for {len(log)} times, answers {[e["answer"] for e in log]}, {sum(e["bytes"] for e in log)} bytes sent{"; the app says: " + short(kept[0]) if kept else ""}')
        say('   ', short(done[0]))
        return sum(e['answer'] == 200 for e in log)
    first = background('first background refresh'); shot('unchanged-setting')
    same = [background(f'same list {n}') for n in (1, 2, 3, 4)]
    ctl(8092, 'change'); new = background('changed list'); open_app('Live TV'); tab('Live TV'); time.sleep(15); shot('unchanged-list')   # its names end in v2; the guide does not tell them to a screen dump
    say(f'{LABEL}: the same list downloaded again at {sum(n > 0 for n in same)} of 4 background refreshes; the changed list downloaded: {"yes" if new else "no"}')

def save():
    """7800 channels, loaded again with Refresh Playlist: which rows of the stored channel list are written? A row that is written again from
    scratch gets a new number (id), so the numbers tell without a build that says it."""
    add_dispatcharr('sweep: generation'); time.sleep(40)
    def rows():
        sh('input keyevent 3'); time.sleep(3); got = sql('SELECT url, id, position, fetchedAt FROM channel_snapshot').splitlines()
        if len(got) < 7000: stop(f'only {len(got)} channels are stored: {got[:2]}')
        cut = [l.rsplit('|', 3) for l in got]; return {u: (int(i), int(p)) for u, i, p, _ in cut}, max(int(f) for *_, f in cut)
    def refresh(what, extra):
        ctl(8094, f'extra?n={extra}'); a, before = rows(); open_app('Settings', 8094); time.sleep(20); tab('Settings'); time.sleep(3); playlist_page('Dispatcharr ')
        ctl(8094, 'reset'); adb('logcat', '-c'); key('DPAD_CENTER'); asked_for(8094, '/api/channels/channels/'); time.sleep(40); shot(f'save-{what.replace(" ", "-")}')
        b, after = rows()
        if after <= before: stop(f'{what}: the refresh was not stored')
        new = sum(1 for u in b if u not in a or a[u][0] != b[u][0]); moved = sum(1 for u in b if u in a and a[u][0] == b[u][0] and a[u][1] != b[u][1])
        say(f'{LABEL} / {what}: {len(b)} channels stored, {new} written again as new rows, {moved} more moved, {len(b) - new - moved} left as they were')
        for l in adb('logcat', '-d').splitlines():
            if 'snapshot.write' in l: say('   ', short(l))
        return new
    refresh('first refresh', 0); refresh('nothing changed', 0); refresh('one channel more in the middle', 1); refresh('that channel gone again', 0)

def remap():
    """The server gives every program a new number while the app runs; then Down through the guide. Android's own database timing says how long
    each save of a new number took (SQLiteTime), so nothing is added to the app."""
    ctl(8094, 'renumber?n=0')   # the server may still have the numbers of the run before
    sh('setprop log.tag.SQLiteTime VERBOSE'); add_dispatcharr('sweep: generation'); last = 0; still = time.time()
    while time.time() - still < 60:
        time.sleep(15); r = sql('SELECT count(*) FROM epg_programme'); n = int(r) if r.isdigit() else -1   # a copy taken while the app writes can be unreadable
        if n != last: last = n; still = time.time()
    if last < 1000: stop(f'only {last} programs are stored')
    sh(f'am force-stop {PKG}'); time.sleep(15)   # the TV's own home screen starts now, and would come in front of the app
    # Live TV Layout: Channel Preview, the banner above the guide that asks for each program. Added to the end of the settings file, which is valid.
    k, v = b'live_tv_layout', b'preview'; e = b'\x0a' + bytes([len(k)]) + k + b'\x12' + bytes([len(v) + 2]) + b'\x2a' + bytes([len(v)]) + v
    with tempfile.TemporaryDirectory() as d: open(f'{d}/p', 'wb').write(b'\x0a' + bytes([len(e)]) + e); adb('push', f'{d}/p', '/data/local/tmp/p')
    sh(f"chmod 644 /data/local/tmp/p; run-as {PKG} sh -c 'cat /data/local/tmp/p >> files/datastore/aerio_prefs.preferences_pb'")
    # The refresh after a start stores the guide again. The new numbers must come after it, or it brings them in itself.
    adb('logcat', '-c'); open_app('Live TV', 8094); quiet = t0 = time.time(); seen = 0
    while time.time() - quiet < 45 and time.time() - t0 < 600:
        time.sleep(5); n = sum('epg_programme' in l and ('INSERT' in l or 'UPDATE' in l or 'DELETE' in l) for l in adb('logcat', '-d', '-s', 'SQLiteTime').splitlines())
        if n != seen: seen = n; quiet = time.time()
        if time.time() - t0 < 60: quiet = time.time()
    key('DPAD_DOWN', 2); time.sleep(3); shot('remap-guide')
    ctl(8094, 'renumber?n=1'); ctl(8094, 'reset'); adb('logcat', '-c'); a = now()
    for _ in range(12): key('DPAD_DOWN'); time.sleep(3)   # long enough on each for its save; the guide's own renumbering (WHERE id = ?) is not counted
    time.sleep(10)
    ls = adb('logcat', '-d', '-v', 'epoch').splitlines(); open(f'{OUT}/{LABEL}-remap.log', 'w').write('\n'.join(ls))
    took = [(float(m[1]), round(float(m[2]))) for l in ls if 'UPDATE epg_programme SET dispatcharrProgramId' in l and 'WHERE id = ?' not in l and (m := re.search(r'^\s*([\d.]+).*? took ([\d.]+) ?ms', l))]
    ms = sorted(t for _, t in took); renewed = sum(1 for l in ls if 'stale program id' in l and 'detail unavailable' not in l); shot('remap-moved')
    left = int(sql(f'SELECT count(*) FROM epg_programme WHERE dispatcharrProgramId % 1000000 >= {(now() // 3600 + 400000) % 1000000 - 2000} AND dispatcharrProgramId % 1000000 <= {(now() // 3600 + 400000) % 1000000 + 2000}'))
    say(f'{LABEL}: {last} programs stored; {renewed} programs found under a new number; {len(ms)} saves, {sum(ms)} ms in all, middle {ms[len(ms) // 2] if ms else None} ms, longest {ms[-1] if ms else None} ms; {left} stored rows have the new number')
    if not ms: stop('no save was seen')

{'timezone': timezone, 'feedstop': feedstop, 'unchanged': unchanged, 'backsearch': backsearch, 'moved': moved, 'guidesave': guidesave, 'art': art, 'remap': remap, 'save': save, 'back': back, 'logos': logos, 'relearn': relearn, 'gone': gone, 'similar': similar, 'color': color, 'jump': jump, 'silentpart': silentpart, 'sync': sync, 'cutoff': cutoff, 'cutslow': lambda: cutoff(True), 'tiles': tiles, 'late': late, 'learn': learn, 'startover': startover, 'listrow': listrow, 'choices': choices, 'order': order, 'stuck': stuck, 'infobar': infobar, 'history': history, 'errors': errors, 'banner': banner, 'watchnext': watchnext, 'groups': groups, 'stale': stale, 'nopicture': nopicture, 'refresh': refresh, 'library': library, 'startup': startup, 'cold': cold, 'scan': scan, 'bursty': bursty, 'rows': rows, 'reopen': reopen, 'focus': focus, 'status': status, 'blackout': blackout, 'buttons': buttons, 'filler': filler, 'digits': digits, 'search': search, 'recommend': recommend, 'season': season, 'place': place, 'hints': hints, 'nameless': nameless}[ITEM]()
say(f'finished; crashes while starting: {crashes}')
