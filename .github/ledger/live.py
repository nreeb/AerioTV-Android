"""Made-up live source, loopback only: live.py <port> <clip.h264> [numbers]
With "numbers" channels 11 and 12 are numbered 1241 and 12417.
/list.m3u /guide.xml ; /live/N.ts endless MPEG-TS at 30 fps ; /ctl/change new list ; /ctl/mode?m=ok|503 ; /ctl/log
/ctl/feeds turns some channels uneven, from their start each time: 2, 3 and 5 to 8 go silent now and then and catch up at
once, 4 delivers 0.7 s of video per second. Their clock starts at the first request and runs on across reconnects.
/live/N.ts?seconds=20 ends after 20 s of video.
/ctl/feeds?ahead=12 makes them all silent for 9 s of every 20 s, from the 10th second on, and catch up at once: each request gets
12 s of video at once and never more than that ahead. From second 75 to 95 they send 0.3 s of video per second.
/ctl/silent?s=20 makes every live stream send nothing for its first 20 s, each time it is asked for; s=0 ends it. Channel 30
sends frames without the setup a decoder needs, so bytes come and nothing can be decoded.
/ctl/slow?s=40 makes the list take 40 s to arrive, a line a second in between; s=0 ends it.
/ctl/cut?n=2&how=closed&silent=0&left=1 cuts channel 2 off for whoever watches it now: "closed" ends the connection, "quiet" keeps
it open and sends nothing more. The next [left] connections send nothing for [silent] s, or for ever with 0; later ones are good.
With "gaps" every other channel has no guide.
/ctl/feeds?ahead=4&quiet=3 makes the silences 3 s; quiet=0 none, and no slow spell.
With "logos" every channel has a pink logo; /ctl/logos?down=1 answers 503 for them, down=0 sends them again.
With "leagues" the channels are in six groups of six, three of them leagues; /ctl/gone?n=2,5 takes groups 2 and 5 (from 0) out of the list.
With "groups" the channels are in five groups of eight. /ctl/limit?n=4&s=40 makes channel 4 answer 429, wait 40 s; s=0 ends it.
With "joined=<clip.h264>" channels 31 to 35 start as a real channel does that is joined while it runs: half a second after a whole picture,
so the next one is 1.5 s away, at the speed of the channel and with nothing sent ahead.
With "moves" channels 1 to 4 have "Moving Show 1" to 4 two hours ahead; /ctl/move?n=2&m=-30 puts channel 2's show 30 minutes earlier.
With "many" there are 7894 channels of 8 programs, in groups of three that share their times, as the times in a real guide do.
With "sound=<file.ts>" channel 21 has sound and only damaged video, 22 sound and one frame, 23 the file as it is."""
import json,os,re,sys,time,struct,zlib
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
from urllib.parse import urlparse,parse_qs
from nopicture import feed
NUM={11:1241,12:12417} if 'numbers' in sys.argv else {}; PORT=int(sys.argv[1]); N=7894 if 'many' in sys.argv else 40; moved={}; delay=0; version=1; mode='ok'; log=[]; feeds=False; AHEAD=0; begun={}; silent=0; GROUPS=['News','Hockey | NHL','Hockey | AHL','Films','Music','Hockey | WHL'] if 'leagues' in sys.argv else ['News','Sports','Films','Kids','Music'] if 'groups' in sys.argv else ['Test']; EACH=6 if 'leagues' in sys.argv else 8; gone=set(); logos_down=False; QUIET=9; limit={}; cut={}; slow=0
SOUND=next((open(a[6:],'rb').read() for a in sys.argv if a.startswith('sound=')),None); FILES={21:feed(SOUND,'damaged'),22:feed(SOUND,'missing'),23:SOUND} if SOUND else {}; LENGTH=240   # seconds the file lasts
GAPS=[6,4,8,5,10,7,4,9,6,10,5,8]   # seconds of silence, one every 30 s from the 60th second on, written down before any run
START=int(time.time()); raw=open(sys.argv[2],'rb').read()
def units(raw,setup=True):
    nals=[n for n in re.split(b'\x00\x00\x00\x01|\x00\x00\x01',raw) if n]
    cfg=b''.join(b'\0\0\0\1'+n for n in nals if n[0]&31 in(7,8))[:400]*setup; aus=[]
    for n in nals:
        t=n[0]&31
        if t in(1,5): aus.append(b'\0\0\0\1\x09\xf0'+(cfg if t==5 else b'')+b'\0\0\0\1'+n)
    return aus
aus=units(raw)
BLANK=units(raw,False)
JOINED=next((units(open(a[7:],'rb').read()) for a in sys.argv if a.startswith('joined=')),None)
# Channels 901 and 902 show a still notice each, as a blacked out feed does.
STILL={900+k: units(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),f'notice{k}.h264'),'rb').read()) for k in (1,2)}
def crc(b):
    c=0xffffffff
    for x in b:
        c^=x<<24
        for _ in range(8): c=((c<<1)^0x04c11db7)&0xffffffff if c&0x80000000 else (c<<1)&0xffffffff
    return struct.pack('>I',c)
def psi(pid,sec,cc):
    sec+=crc(sec); return bytes([0x47,0x40|pid>>8,pid&255,0x10|cc])+b'\0'+sec+b'\xff'*(183-len(sec))
PAT=bytes([0,0xb0,13,0,1,0xc1,0,0,0,1,0xe1,0]); PMT=bytes([2,0xb0,18,0,1,0xc1,0,0,0xe1,1,0xf0,0,0x1b,0xe1,1,0xf0,0])
def frame(i,cc,aus=aus):
    pts=(90000+i*3000)&0x1ffffffff; au=aus[i%len(aus)]
    p=bytes([0x21|(pts>>29)&14,(pts>>22)&255,1|(pts>>14)&254,(pts>>7)&255,1|(pts<<1)&254])
    pes=b'\0\0\1\xe0\0\0\x80\x80\5'+p+au; out=[]; first=True; pcr=pts-9000
    if i%15==0: out+=[psi(0,PAT,i//15&15),psi(256,PMT,i//15&15)]
    while pes:
        af=b''
        if first: af=bytes([0x50 if i%len(aus)==0 else 0x10])+struct.pack('>IH',(pcr>>1)&0xffffffff,((pcr&1)<<15)|0x7e00)
        room=184-(len(af)+1 if af else 0); body=pes[:room]; pes=pes[room:]
        pad=room-len(body)
        if pad and not af:
            af=b'' if pad==1 else b'\0'+b'\xff'*(pad-2); adapt=bytes([len(af)])+af
        elif af: af+=b'\xff'*pad; adapt=bytes([len(af)])+af
        else: adapt=b''
        out.append(bytes([0x47,(0x40 if first else 0)|1,1,(0x30 if adapt else 0x10)|cc])+adapt+body); cc=(cc+1)&15; first=False
    return b''.join(out),cc
def ready(n,t):
    """Seconds of video channel n has sent t seconds after its first request; 3 s ahead at best."""
    if AHEAD:
        slow=max(0,min(t,95)-75)*.7 if t<95 and QUIET==9 else 0   # what the slow spell holds back until it is over
        if t%20>=10 and t%20<10+QUIET: t-=t%20-10
        return AHEAD+t-slow
    if n==4: return 3+.7*t
    k=int(t//30)-2
    if k>=0 and t%30<GAPS[k%len(GAPS)]: t-=t%30
    return t+3
def ts(s): return time.strftime('%Y%m%d%H%M%S +0000',time.gmtime(s))
def m3u():
    o=[f'#EXTM3U url-tvg="http://127.0.0.1:{PORT}/guide.xml"']
    for i in range(1,N+1):
        if (i-1)//EACH%len(GROUPS) in gone: continue
        o+=[f'#EXTINF:-1 tvg-id="c{i}" tvg-chno="{NUM.get(i,i)}"'+(f' tvg-logo="http://127.0.0.1:{PORT}/logo/{i}.png"' if 'logos' in sys.argv else '')+f' group-title="{GROUPS[(i-1)//EACH%len(GROUPS)]}",Channel {i}'+(f' v{version}' if version>1 else ''),f'http://127.0.0.1:{PORT}/'+(f'proxy/ts/stream/{i}' if 36<=i<=39 else f'live/{i}.ts')]
    return '\n'.join(o).encode()
def chunk(k,b): return struct.pack('>I',len(b))+k+b+struct.pack('>I',zlib.crc32(k+b))
LOGO=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',240,160,8,2,0,0,0))+chunk(b'IDAT',zlib.compress((b'\0'+b'\xff\0\xff'*240)*160))+chunk(b'IEND',b'')
def guide():
    b=int(time.time())//1800*1800-3600; o=['<?xml version="1.0"?><tv>']+[f'<channel id="c{i}"><display-name>Channel {i}</display-name></channel>' for i in range(1,N+1)]
    if 'many' in sys.argv:
        # Eight programs of 3 hours; the start and the end differ from one group of three channels to the next.
        for i in range(1,N+1):
            g=(i-1)//3; a=b-(g%180)*60; z=(g//180)*60
            for k in range(8): o.append(f'<programme start="{ts(a+k*10800)}" stop="{ts(a+(k+1)*10800+(z if k==7 else 0))}" channel="c{i}"><title>Program {k}</title></programme>')
        return '\n'.join(o+['</tv>']).encode()
    for i in range(1,N+1):
        if 'moves' in sys.argv and i<=4:
            # One hour before the hour the server was started in, plain programs; the show two to three hours after it.
            h=START//3600*3600; t=h-3600; at=h+3*3600+moved.get(i,0)*60; k=0
            while t<h+12*3600:
                e=at if t<at<t+3600 else t+3600; title=f'Moving Show {i}' if t==at else f'Plain Program {k}'
                o.append(f'<programme start="{ts(t)}" stop="{ts(e)}" channel="c{i}"><title>{title}</title><desc>Made-up test data.</desc></programme>'); t=e; k+=1
            continue
        if 'gaps' in sys.argv and i%2==0: continue   # every other channel has no guide
        t=b
        for k in range(40):
            L=[25,5,30,60][(k+i)%4]*60; o.append(f'<programme start="{ts(t)}" stop="{ts(t+L)}" channel="c{i}"><title>{"Short filler" if L==300 else "Evening Program"} {k}</title><desc>Made-up test data.</desc>{"<new/>" if k%3==0 else ""}</programme>'); t+=L
    return '\n'.join(o+['</tv>']).encode()
class H(BaseHTTPRequestHandler):
    protocol_version='HTTP/1.1'
    def log_message(s,*a): pass
    def r(s,c,b=b'',t='text/plain'):
        s.send_response(c); s.send_header('Content-Type',t); s.send_header('Content-Length',str(len(b))); s.end_headers()
        if s.command!='HEAD': s.wfile.write(b)
    def hung_up(s,seconds):
        "Sends nothing for so long, or until the app hangs up (None); true if it did."
        s.connection.settimeout(seconds)
        try: gone=not s.connection.recv(1)
        except TimeoutError: gone=False
        except OSError: gone=True
        s.connection.settimeout(None); return gone
    def do_HEAD(s): s.do_GET()
    def do_GET(s):
        global version,mode,delay,feeds,AHEAD,silent,slow,QUIET,gone,logos_down
        u=urlparse(s.path); p=re.sub(r'^/proxy/ts/stream/(\d+)$',r'/live/\1.ts',u.path)   # channels 36 to 39 have a Dispatcharr address
        if p=='/ctl/log': return s.r(200,json.dumps(log).encode())
        if p=='/ctl/reset': log.clear(); return s.r(200,b'ok')
        if p=='/ctl/feeds': feeds=True; AHEAD=int(parse_qs(u.query).get('ahead',['0'])[0]); QUIET=int(parse_qs(u.query).get('quiet',['9'])[0]); begun.clear(); return s.r(200,b'ok')
        if p=='/ctl/logos': logos_down=parse_qs(u.query)['down'][0]=='1'; return s.r(200,b'ok')
        if p=='/ctl/gone': gone={int(x) for x in parse_qs(u.query).get('n',[''])[0].split(',') if x}; return s.r(200,b'ok')
        if p=='/ctl/move': q=parse_qs(u.query); moved[int(q['n'][0])]=int(q['m'][0]); return s.r(200,b'ok')
        if p=='/ctl/change': version+=1; return s.r(200,b'ok')
        if p=='/ctl/delay': delay=int(parse_qs(u.query)['s'][0]); return s.r(200,b'ok')
        if p=='/ctl/silent': silent=int(parse_qs(u.query)['s'][0]); return s.r(200,b'ok')
        if p=='/ctl/slow': slow=int(parse_qs(u.query)['s'][0]); return s.r(200,b'ok')
        if p=='/ctl/mode': mode=parse_qs(u.query)['m'][0]; return s.r(200,b'ok')
        if p=='/ctl/limit': q=parse_qs(u.query); limit[int(q['n'][0])]=int(q['s'][0]); return s.r(200,b'ok')
        if p=='/ctl/cut': q=parse_qs(u.query); cut[int(q['n'][0])]={'t':time.time(),'how':q['how'][0],'silent':int(q['silent'][0]),'left':int(q['left'][0])}; return s.r(200,b'ok')
        e={'at':time.strftime('%H:%M:%S'),'t':time.time(),'path':p,'mode':mode}; log.append(e)
        if p=='/list.m3u':
            if slow and s.command!='HEAD':
                b=m3u(); s.send_response(200); s.send_header('Content-Type','text/plain'); s.send_header('Content-Length',str(len(b)+slow+1)); s.end_headers()
                try:
                    k=b.index(b'\n')+1; s.wfile.write(b[:k])
                    for _ in range(slow): s.wfile.write(b'\n'); s.wfile.flush(); time.sleep(1)
                    s.wfile.write(b[k:]+b'\n'); e['sent']=time.strftime('%H:%M:%S'); e['sent_t']=time.time()
                except OSError: e['cut_short']=True
                return
            if 'etag' in sys.argv:   # as most web servers do: a copy with the same tag is not sent again
                b=m3u(); tag='"%08x"'%zlib.crc32(b); same=s.headers.get('If-None-Match')==tag; e['answer']=304 if same else 200; e['bytes']=0 if same else len(b)
                s.send_response(e['answer']); s.send_header('ETag',tag); s.send_header('Content-Type','text/plain')
                if not same: s.send_header('Content-Length',str(len(b)))
                s.end_headers()
                if not same and s.command!='HEAD': s.wfile.write(b)
                return
            time.sleep(delay); e['sent']=time.strftime('%H:%M:%S'); return s.r(200,m3u()) if mode!='down' else s.r(503)
        if p.startswith('/logo/'): e['answer']=503 if logos_down else 200; return s.r(503) if logos_down else s.r(200,LOGO,'image/png')
        if p=='/guide.xml': return s.r(200,guide(),'application/xml')
        if not p.startswith('/live/'): return s.r(404)
        if mode!='ok': return s.r(int(mode))
        wait=limit.get(int(re.sub(r'\D','',p) or 0),0)
        if wait:
            b=b'{"error":"Too many requests"}'; e['answer']=429; s.send_response(429); s.send_header('Retry-After',str(wait)); s.send_header('Content-Type','application/json'); s.send_header('Content-Length',str(len(b))); s.end_headers()
            if s.command!='HEAD': s.wfile.write(b)
            return
        s.send_response(200); s.send_header('Content-Type','video/mp2t'); s.send_header('Connection','close'); s.end_headers()
        if s.command=='HEAD': return
        if silent:
            # Watches for the app hanging up meanwhile, as the real server does.
            s.connection.settimeout(silent); e['silent']=silent
            try: left=not s.connection.recv(1)
            except TimeoutError: left=False
            except OSError: left=True
            s.connection.settimeout(None)
            if left: e['ended']=time.strftime('%H:%M:%S'); s.close_connection=True; return
        c=cut.get(int(re.sub(r'\D','',p) or 0)); born=time.time()
        if c and c['left']>0:
            c['left']-=1; e['silent']=c['silent'] or 'for ever'
            if s.hung_up(c['silent'] or None): e['ended']=time.strftime('%H:%M:%S'); e['end']=time.time(); s.close_connection=True; return
        i=cc=0; t0=time.time(); n=int(re.sub(r'\D','',p) or 0); clip=BLANK if n==30 else STILL.get(n,aus); uneven=feeds and 2<=n<=8; joined=JOINED and 31<=n<=35; ahead=90
        if joined: clip=JOINED; i=ahead=15
        if uneven: t0=begun.setdefault(n,t0); i=max(0,int(ready(n,time.time()-t0)*30)-(AHEAD or 3)*30)//60*60; e['from']=i
        try:
            if n in FILES:
                data=FILES[n]; rate=len(data)/LENGTH; at=0
                while at<len(data):
                    s.wfile.write(data[at:at+188*20]); at+=188*20; d=t0+at/rate-3-time.time()
                    if d>0: time.sleep(d)
                e['ended']=time.strftime('%H:%M:%S'); s.close_connection=True; return
            while uneven:
                if i<ready(n,time.time()-t0)*30: b,cc=frame(i,cc); s.wfile.write(b); i+=1
                else: time.sleep(.01)
            most=int(parse_qs(u.query).get('seconds',['0'])[0])*30
            while not most or i<most:
                c=cut.get(n)
                if c and born<c['t']:
                    e['cut']=c['how']
                    if c['how']=='quiet': s.hung_up(None)
                    break
                e.setdefault('first',time.time())
                b,cc=frame(i,cc,clip); s.wfile.write(b); i+=1
                d=t0+max(0,i-ahead)/30-time.time()
                if d>0: time.sleep(d)
            e['ended']=time.strftime('%H:%M:%S'); e['end']=time.time(); s.close_connection=True
        except OSError: e['ended']=time.strftime('%H:%M:%S'); e['end']=time.time(); s.close_connection=True
print(len(aus),'frames'); ThreadingHTTPServer.allow_reuse_address=__import__('os').name!='nt'; ThreadingHTTPServer(('127.0.0.1',PORT+int(__import__('os').environ.get('LEDGER_PORT_SHIFT','0'))),H).serve_forever()
