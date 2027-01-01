"""Made-up Dispatcharr, loopback only: disp.py <port> <groups> <slow groups> <movies per group> [shows]
With "shows" it also has 6 TV shows of 3 seasons (the last has one) with 10 episodes, a trailer and a TMDB number each.
With "filler" it has 3000 channels, 1000 of them with a guide of one program an hour. The other 2000 have none, and as
the real server does, the guide grid makes up blocks of 4 hours for them, titled with the channel name.
With "versions=<file.mp4>" every movie has two versions, a trailer and a TMDB number, and plays that file.
"channels=<n>" sets how many channels there are.
With "viewer" the account is not an admin: channel status answers 403 (/ctl/role?admin=1 changes that). Channels play
from live.py on port 8092.
With "feeds" channel 5 has a blackout notice on its first two streams and a program on the third, channel 6 the notice on
both streams, and channel 7 two different notices, then a program. Channel 8
has a program on both, channel 9 a notice and then two programs. /proxy/ts/stream/<stream hash> plays one of them.
/ctl/refuse?n=503&s=30 answers 502 for 30 s to whoever asks for the third stream of channel 5 by its hash, as a server whose provider refuses it.
With "history=<days>" odd channels have catch-up through sessions, as the real server has them; the picture comes from live.py
on port 8092, so what was asked for is in the log ("start"). /ctl/part?s=20 ends every such stream after 20 s; s=0 stops that;
with &then=1 those that do not begin with the program, on the hour, end after 1 s.
/ctl/limit?s=45 makes every live stream answer 429 as the real server's lockout for too many key attempts does, wait 45 s; s=0 ends it.
/ctl/extra?n=1 adds a channel in the middle of the list.
/ctl/renumber?n=1 gives every program of the guide a new number, as the real server does when it reads a guide again; the old ones answer 404.
Slow groups take the request and never answer. /ctl/log ; /ctl/reset ; /ctl/slow?n=0"""
import json,os,re,sys,time
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
from urllib.parse import urlparse,parse_qs
PORT,G,SLOW,M=int(sys.argv[1]),int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]); SHOWS='shows' in sys.argv; FILLER='filler' in sys.argv; FILM=next((a[9:] for a in sys.argv if a.startswith('versions=')),None); ADMIN='viewer' not in sys.argv; PAST=next((int(a[8:]) for a in sys.argv if a.startswith('history=')),0); C=next((int(a[9:]) for a in sys.argv if a.startswith('channels=')),3000 if FILLER else 20); GUIDED=next((int(a[7:]) for a in sys.argv if a.startswith('guided=')),1000); log=[]; RECS=0; T0=time.time()
NOTICES={5:(901,901,3),6:(901,901),7:(901,902,3),8:(3,4),9:(901,3,4)} if 'feeds' in sys.argv else {}
def streams(i): return [{"id":i*100+k,"name":f"Feed {k}","m3u_account":1,"stream_hash":f"feed{i*100+k:060d}","stream_stats":None} for k in range(1,len(NOTICES.get(i,(i,)))+1)]
def source(last): n=int(last); return NOTICES[n//100][n%100-1] if n//100 in NOTICES else NOTICES.get(n,(n,))[0]
USER={"id":1,"username":"test","email":"","user_level":10 if ADMIN else 1,"first_name":"","last_name":"","custom_properties":{},"channel_profiles":[],"api_key":"testkey"}
def chan(i): return {"id":i,"channel_number":float(i),"name":f"Channel {i}","channel_group_id":1,"tvg_id":f"g{i}" if FILLER and i<=GUIDED else None,"epg_data_id":i if FILLER and i<=GUIDED else None,**({"is_catchup":True,"catchup_days":PAST} if PAST and i%2 else {}),"streams":[i],"uuid":f"00000000-0000-4000-8000-{i:012d}","logo_id":None,"user_level":0,"is_adult":False}
EXTRA=GEN=0
def number(i,t): return i*1000000+(t//3600+GEN*400000)%1000000
def iso(t): return time.strftime('%Y-%m-%dT%H:%M:%SZ',time.gmtime(t))
def when(v,d):
    try: return int(__import__('datetime').datetime.fromisoformat(v.replace('Z','+00:00')).timestamp())
    except (AttributeError,ValueError): return d
def grid(a,b):
    # With "history=14" odd channels have 14 days of catch-up, and the guide itself goes 14 days back and 14 ahead.
    if PAST: n=int(time.time()); a=max(a,n-PAST*86400); b=min(b,n+PAST*86400)
    o=[]; day=a-a%86400
    for i in range(1,GUIDED+1):
        for t in range(a-a%3600,b,3600): o.append({"id":number(i,t),"start_time":iso(t),"end_time":iso(t+3600),"title":f"Program {t//3600%24}","sub_title":None,"description":"Made-up test data.","tvg_id":f"g{i}"})
    for i in range(GUIDED+1,C+1):
        for t in range(day,b,14400):
            if t+14400>a: o.append({"id":f"dummy-standard-{i}-{t//14400}","start_time":iso(t),"end_time":iso(t+14400),"title":f"Channel {i}","sub_title":None,"description":f"Channel {i} - made-up text for a channel without a guide.","tvg_id":f"00000000-0000-4000-8000-{i:012d}"})
    return o
def movie(g,k):
    i=g*100000+k; return {"id":i,"uuid":f"00000000-0000-4000-9000-{i:012d}","name":f"Movie {g:02d}-{k:04d} (2001)","description":"Made-up test data.","year":2001,"rating":"5.0","genre":"Drama","duration_secs":5400,"tmdb_id":str(800000+i) if FILM else None,"imdb_id":None,"logo":None,"custom_properties":None}
def film(s):
    """The movie file, whole or the part asked for."""
    size=os.path.getsize(FILM); m=re.match(r'bytes=(\d+)-(\d*)',s.headers.get('Range') or ''); a=int(m[1]) if m else 0; b=min(int(m[2]),size-1) if m and m[2] else size-1
    s.send_response(206 if m else 200); s.send_header('Content-Type','video/mp4'); s.send_header('Accept-Ranges','bytes'); s.send_header('Content-Length',str(b-a+1))
    if m: s.send_header('Content-Range',f'bytes {a}-{b}/{size}')
    s.end_headers()
    if s.command=='HEAD': return
    with open(FILM,'rb') as f:
        f.seek(a); left=b-a+1
        while left>0:
            d=f.read(min(65536,left)); s.wfile.write(d); left-=len(d)
def show(i): return {"id":i,"uuid":f"00000000-0000-4000-a000-{i:012d}","name":f"Show {i}","description":"Made-up test data.","year":2001,"rating":"5.0","genre":"Drama","tmdb_id":str(900000+i),"imdb_id":None,"logo":None,"custom_properties":{"category_id":900,"youtube_trailer":"aaaaaaaaaaa"}}
def episode(i,se,ep): return {"id":i*1000+se*100+ep,"uuid":f"00000000-0000-4000-b000-{i*1000+se*100+ep:012d}","name":f"Story {se}-{ep}","title":f"Story {se}-{ep}","season_number":se,"episode_number":ep,"description":"Made-up test data.","duration_secs":2400,"custom_properties":None}
REFUSE={}; LOCKED=0; PART=THEN=0; SESSIONS={}
class H(BaseHTTPRequestHandler):
    protocol_version='HTTP/1.1'
    def log_message(s,*a): pass
    def r(s,c,o):
        b=o if isinstance(o,bytes) else json.dumps(o).encode(); s.send_response(c); s.send_header('Content-Type','application/json'); s.send_header('Content-Length',str(len(b))); s.end_headers()
        if s.command!='HEAD': s.wfile.write(b)
    def do_HEAD(s): s.do_GET()
    def do_POST(s):
        body=s.rfile.read(int(s.headers.get('Content-Length') or 0)); p=urlparse(s.path).path; e={'t':round(time.time()-T0,1),'path':s.command+' '+p}; log.append(e)
        if PAST and p=='/api/catchup/sessions/' and s.command=='POST':
            b=json.loads(body); k=f'{len(SESSIONS)+1:08d}'; SESSIONS[k]=b; e.update(start=b['start'],minutes=b.get('duration'),channel=int(b['channel_uuid'][-12:]))
            return s.r(201,{"session_id":k,"playback_url":f"/proxy/catchup/{b['channel_uuid']}?session_id={k}","expires_at":int(time.time())+600})
        s.r(200,{"access":"a.b.c","refresh":"d.e.f"} if 'token' in p else {})
    do_PUT=do_PATCH=do_DELETE=do_POST
    def do_GET(s):
        global SLOW,ADMIN,RECS,LOCKED,PART,THEN,EXTRA,GEN
        u=urlparse(s.path); p=u.path; q={k:v[0] for k,v in parse_qs(u.query).items()}
        if p=='/ctl/log': return s.r(200,log)
        if p=='/ctl/reset': log.clear(); return s.r(200,{})
        if p=='/ctl/role': ADMIN=q['admin']=='1'; USER['user_level']=10 if ADMIN else 1; return s.r(200,{})
        if p=='/ctl/recordings': RECS=int(q['n']); return s.r(200,{})
        if p=='/ctl/limit': LOCKED=int(q['s']); return s.r(200,{})
        if p=='/ctl/refuse': REFUSE[int(q['n'])]=time.time()+int(q['s']); return s.r(200,{})
        if p=='/ctl/part': PART=int(q['s']); THEN=int(q.get('then',PART)); return s.r(200,{})
        if p=='/ctl/extra': EXTRA=int(q['n']); return s.r(200,{})
        if p=='/ctl/renumber': GEN=int(q['n']); return s.r(200,{})
        if p=='/ctl/slow': SLOW=int(q['n']); return s.r(200,{})
        e={'t':round(time.time()-T0,1),'at':time.time(),'path':p,'q':u.query}; log.append(e)
        try:
            if p=='/api/core/version/': return s.r(200,{"version":"0.34.1","timestamp":None})
            if p=='/api/accounts/users/me/': return s.r(200,USER)
            if p=='/api/channels/channels/':
                c=[chan(i) for i in range(1,C+1)]+[{**chan(C+i),"channel_number":C//2+i/100} for i in range(1,EXTRA+1)]; return s.r(200,{"count":len(c),"next":None,"previous":None,"results":c} if 'page' in q else c)
            if NOTICES and re.fullmatch(r'/api/channels/channels/\d+/streams/',p): return s.r(200,streams(int(p.split('/')[4])))
            if p=='/api/channels/recordings/':
                day=lambda h: time.strftime('%Y-%m-%dT%H:%M:%SZ',time.gmtime(time.time()-h*3600))
                return s.r(200,[{"id":i,"channel":i,"start_time":day(26),"end_time":day(25),"task_id":None,"custom_properties":{"status":"completed","program":{"title":"Evening Program"}}} for i in range(1,RECS+1)])
            if p=='/api/channels/groups/': return s.r(200,[{"id":1,"name":"Test"}])
            if p=='/api/epg/grid/': n=int(time.time()); return s.r(200,{"data":grid(when(q.get('start'),n-3600),when(q.get('end'),n+86400)) if FILLER else []})
            if FILLER and re.fullmatch(r'/api/epg/programs/\d+/',p):
                n=int(p.split('/')[4]); h=time.time()//3600; t=next((int(h+d) for d in range(-800,801) if number(n//1000000,int(h+d)*3600)==n),None)
                if t is None: e['404']=True; return s.r(404,{"detail":"Not found."})
                return s.r(200,{"id":n,"start_time":iso(t*3600),"end_time":iso(t*3600+3600),"title":f"Program {t%24}","description":"Made-up test data.","tvg_id":f"g{n//1000000}"})
            if FILLER and p=='/api/epg/epgdata/': return s.r(200,[{"id":i,"tvg_id":f"g{i}","name":f"Channel {i}","epg_source":1} for i in range(1,GUIDED+1)])
            if p.startswith('/proxy/ts/stream/') and LOCKED:
                b=b'{"detail": "Too many API key attempts. Try again later."}'; e['answer']=429; s.send_response(429); s.send_header('Retry-After',str(LOCKED)); s.send_header('Content-Type','application/json'); s.send_header('Content-Length',str(len(b))); s.end_headers()
                if s.command!='HEAD': s.wfile.write(b)
                return
            if p.startswith('/proxy/ts/stream/feed') and time.time()<REFUSE.get(int(p.rstrip('/')[-12:]),0): e['answer']=502; return s.r(502,{"error":"Failed to connect to the stream"})
            if p.startswith('/proxy/ts/stream/'):
                s.send_response(302); s.send_header('Location',f"http://127.0.0.1:8092/live/{source(p.rstrip('/')[-12:])}.ts"); s.send_header('Content-Length','0'); s.end_headers(); return
            if PAST and p.startswith('/proxy/catchup/'):
                n=PART if SESSIONS.get(q.get('session_id'),{}).get('start','')[14:19]=='00:00' else THEN
                s.send_response(302); s.send_header('Location',f"http://127.0.0.1:8092/live/{int(p[-12:])}.ts"+(f'?seconds={n}' if n else '')); s.send_header('Content-Length','0'); s.end_headers(); return
            if p.startswith('/proxy/ts/status'):
                if not ADMIN: e['refused']=True; return s.r(403,{"detail":"You do not have permission to perform this action."})
                n=int(p.rstrip('/')[-12:]) if p.rstrip('/')[-1].isdigit() else 0; return s.r(200,{"channel_id":p.split('/')[-1],"state":"active","stream_id":n,"url":f"http://127.0.0.1:8092/live/{n}.ts","clients":[]} if n else {"channels":[]})
            if p=='/api/vod/categories/': return s.r(200,[{"id":g,"name":f"Group {g:02d}","category_type":"movie","m3u_accounts":[{"category":g,"m3u_account":1,"enabled":True}]} for g in range(1,G+1)]+([{"id":900,"name":"Shows","category_type":"series","m3u_accounts":[{"category":900,"m3u_account":1,"enabled":True}]}] if SHOWS else []))
            if FILM and p.startswith('/api/vod/movies/') and p.count('/')==6:
                w=p.split('/'); i=int(w[4])
                if w[5]=='providers': return s.r(200,[{"id":i*10+n,"stream_id":str(i*10+n),"container_extension":"mp4","quality_info":None,"m3u_account":{"id":n,"name":f"Provider {n}"}} for n in (1,2)])
                return s.r(200,{**movie(i//100000,i%100000),"youtube_trailer":"aaaaaaaaaaa"})
            if FILM and p.startswith('/proxy/vod/'):
                if '/vod_' in p: return film(s)
                s.send_response(301); s.send_header('Location',p.rstrip('/')+'/vod_1'); s.send_header('Content-Length','0'); s.end_headers(); return
            if p=='/api/vod/movies/':
                pg=int(q.get('page',1)); n=int(q.get('page_size',100)); cat=q.get('category')
                if q.get('search'):
                    hit=[m for g in range(1,G+1) for k in range(M) for m in [movie(g,k)] if q['search'].lower() in m['name'].lower()]
                    return s.r(200,{"count":len(hit),"next":None,"previous":None,"results":hit[(pg-1)*n:pg*n]})
                if not cat: return s.r(200,{"count":G*M,"next":None,"previous":None,"results":[movie(1,k) for k in range(min(n,M))]})
                g=int(cat.split('|')[0].split()[-1])
                if g<=SLOW: e['slow']=True; s.connection.settimeout(400); s.connection.recv(1); e['gone']=round(time.time()-T0,1); s.close_connection=True; return
                a=(pg-1)*n; nx=f"http://127.0.0.1:{PORT}/api/vod/movies/?category={q['category'].replace(' ','+').replace('|','%7C')}&page={pg+1}&page_size={n}" if a+n<M else None
                return s.r(200,{"count":M,"next":nx,"previous":None,"results":[movie(g,k) for k in range(a,min(a+n,M))]})
            if SHOWS and p=='/api/vod/series/': return s.r(200,{"count":6,"next":None,"previous":None,"results":[show(i) for i in range(1,7)] if q.get('page','1')=='1' else []})
            if SHOWS and p=='/api/vod/episodes/':
                i=int(q['series']); se=(1,) if i==6 else (1,2,3); return s.r(200,{"count":10*len(se),"next":None,"previous":None,"results":[episode(i,a,b) for a in se for b in range(1,11)]})
            if SHOWS and p.startswith('/api/vod/series/'):
                w=p.split('/'); i=int(w[4]); return s.r(200,[] if w[5]=='providers' else {**show(i),"youtube_trailer":"aaaaaaaaaaa"})
            if p=='/api/vod/series/': return s.r(200,{"count":0,"next":None,"previous":None,"results":[]})
            e['404']=True; s.r(404 if "app-data" in p or 'catchup' in p else 200,[])
        except OSError: e['gone']=round(time.time()-T0,1); s.close_connection=True
ThreadingHTTPServer.allow_reuse_address=__import__('os').name!='nt'; ThreadingHTTPServer(('127.0.0.1',PORT+int(__import__('os').environ.get('LEDGER_PORT_SHIFT','0'))),H).serve_forever()
