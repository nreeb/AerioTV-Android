"""Made-up Dispatcharr, loopback only: disp.py <port> <groups> <slow groups> <movies per group>
Slow groups take the request and never answer. /ctl/log ; /ctl/reset ; /ctl/slow?n=0"""
import json,sys,time
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
from urllib.parse import urlparse,parse_qs
PORT,G,SLOW,M=int(sys.argv[1]),int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]); log=[]; T0=time.time()
USER={"id":1,"username":"test","email":"","user_level":10,"first_name":"","last_name":"","custom_properties":{},"channel_profiles":[],"api_key":"testkey"}
def chan(i): return {"id":i,"channel_number":float(i),"name":f"Channel {i}","channel_group_id":1,"tvg_id":None,"epg_data_id":None,"streams":[i],"uuid":f"00000000-0000-4000-8000-{i:012d}","logo_id":None,"user_level":0,"is_adult":False}
def movie(g,k):
    i=g*100000+k; return {"id":i,"uuid":f"00000000-0000-4000-9000-{i:012d}","name":f"Movie {g:02d}-{k:04d} (2001)","description":"Made-up test data.","year":2001,"rating":"5.0","genre":"Drama","duration_secs":5400,"tmdb_id":None,"imdb_id":None,"logo":None,"custom_properties":None}
class H(BaseHTTPRequestHandler):
    protocol_version='HTTP/1.1'
    def log_message(s,*a): pass
    def r(s,c,o):
        b=o if isinstance(o,bytes) else json.dumps(o).encode(); s.send_response(c); s.send_header('Content-Type','application/json'); s.send_header('Content-Length',str(len(b))); s.end_headers()
        if s.command!='HEAD': s.wfile.write(b)
    def do_HEAD(s): s.do_GET()
    def do_POST(s):
        s.rfile.read(int(s.headers.get('Content-Length') or 0)); p=urlparse(s.path).path; log.append({'t':round(time.time()-T0,1),'path':'POST '+p})
        s.r(200,{"access":"a.b.c","refresh":"d.e.f"} if 'token' in p else {})
    do_PUT=do_PATCH=do_POST
    def do_GET(s):
        global SLOW
        u=urlparse(s.path); p=u.path; q={k:v[0] for k,v in parse_qs(u.query).items()}
        if p=='/ctl/log': return s.r(200,log)
        if p=='/ctl/reset': log.clear(); return s.r(200,{})
        if p=='/ctl/slow': SLOW=int(q['n']); return s.r(200,{})
        e={'t':round(time.time()-T0,1),'path':p,'q':u.query}; log.append(e)
        try:
            if p=='/api/core/version/': return s.r(200,{"version":"0.34.1","timestamp":None})
            if p=='/api/accounts/users/me/': return s.r(200,USER)
            if p=='/api/channels/channels/':
                c=[chan(i) for i in range(1,21)]; return s.r(200,{"count":20,"next":None,"previous":None,"results":c} if 'page' in q else c)
            if p=='/api/channels/groups/': return s.r(200,[{"id":1,"name":"Test"}])
            if p=='/api/epg/grid/': return s.r(200,{"data":[]})
            if p=='/api/vod/categories/': return s.r(200,[{"id":g,"name":f"Group {g:02d}","category_type":"movie","m3u_accounts":[{"category":g,"m3u_account":1,"enabled":True}]} for g in range(1,G+1)])
            if p=='/api/vod/movies/':
                pg=int(q.get('page',1)); n=int(q.get('page_size',100)); cat=q.get('category')
                if not cat: return s.r(200,{"count":G*M,"next":None,"previous":None,"results":[movie(1,k) for k in range(min(n,M))]})
                g=int(cat.split('|')[0].split()[-1])
                if g<=SLOW: e['slow']=True; s.connection.settimeout(400); s.connection.recv(1); e['gone']=round(time.time()-T0,1); s.close_connection=True; return
                a=(pg-1)*n; nx=f"http://127.0.0.1:{PORT}/api/vod/movies/?category={q['category'].replace(' ','+').replace('|','%7C')}&page={pg+1}&page_size={n}" if a+n<M else None
                return s.r(200,{"count":M,"next":nx,"previous":None,"results":[movie(g,k) for k in range(a,min(a+n,M))]})
            if p=='/api/vod/series/': return s.r(200,{"count":0,"next":None,"previous":None,"results":[]})
            e['404']=True; s.r(404 if "app-data" in p or 'catchup' in p else 200,[])
        except OSError: e['gone']=round(time.time()-T0,1); s.close_connection=True
ThreadingHTTPServer(('127.0.0.1',PORT),H).serve_forever()
