"""For issue 256. Loopback Xtream server with one made-up 10 minute movie: vod.py <port> <clip.h264>
Bytes for 60 s to 75 s are never sent: the connection opens, then stays silent. /ctl/log, /ctl/reset, /ctl/dead?on=0|1"""
import json,re,struct,sys,time,select
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
from urllib.parse import urlparse,parse_qs
PORT=int(sys.argv[1]); raw=open(sys.argv[2],'rb').read(); FPS=30; TS=30000; dead=True; log=[]
nals=[n for n in re.split(b'\0\0\0\1|\0\0\1',raw) if n]
sps=next(n for n in nals if n[0]&31==7); pps=next(n for n in nals if n[0]&31==8)
smp=[struct.pack('>I',len(n))+n for n in nals if n[0]&31 in(1,5)]; G=len(smp)
CH=int(G/FPS*250000)                      # 2 Mbit/s, padded between chunks
PAD=(CH-sum(map(len,smp)))//G; assert PAD>0; OFF=[]; chunk=b''
for x in smp: OFF.append(len(chunk)); chunk+=x+b'\0'*PAD      # even padding, so the player reads straight through
CH=len(chunk)
N=round(600*FPS/G); F=N*G; DUR=F*TS//FPS
def box(t,*b): b=b''.join(b); return struct.pack('>I',8+len(b))+t+b
def full(t,*b,v=0,f=0): return box(t,struct.pack('>I',v<<24|f),*b)
I=lambda *a: struct.pack('>%dI'%len(a),*a)
MAT=I(0x10000,0,0,0,0x10000,0,0,0,0x40000000)
def head(first):
    avcc=box(b'avcC',bytes([1,sps[1],sps[2],sps[3],0xff,0xe1])+struct.pack('>H',len(sps))+sps+b'\1'+struct.pack('>H',len(pps))+pps)
    avc1=box(b'avc1',b'\0'*6+b'\0\1'+b'\0'*16+struct.pack('>HH',640,360)+I(0x480000,0x480000,0)+b'\0\1'+b'\0'*32+b'\0\x18\xff\xff',avcc)
    stbl=box(b'stbl',full(b'stsd',I(1),avc1),full(b'stts',I(1,F,TS//FPS)),full(b'stss',I(N,*[k*G+1 for k in range(N)])),
        full(b'stsc',I(1,1,1,1)),full(b'stsz',I(0,F),I(*[len(s) for s in smp])*N),full(b'stco',I(F,*[first+k*CH+o for k in range(N) for o in OFF])))
    minf=box(b'minf',full(b'vmhd',b'\0'*8,f=1),box(b'dinf',full(b'dref',I(1),full(b'url ',f=1))),stbl)
    mdia=box(b'mdia',full(b'mdhd',I(0,0,TS,DUR),b'\x55\xc4\0\0'),full(b'hdlr',I(0),b'vide',b'\0'*12,b'v\0'),minf)
    trak=box(b'trak',full(b'tkhd',I(0,0,1,0,DUR),b'\0'*16,MAT,I(640<<16,360<<16),f=3),mdia)
    moov=box(b'moov',full(b'mvhd',I(0,0,TS,DUR,0x10000),b'\1\0'+b'\0'*10,MAT,b'\0'*24,I(2)),trak)
    return box(b'ftyp',b'isom\0\0\2\0isomavc1')+moov+struct.pack('>I',8+N*CH)+b'mdat'
HEAD=head(len(head(0))); SIZE=len(HEAD)+N*CH; D0=len(HEAD)+60*250000; D1=len(HEAD)+75*250000
def data(a,b):
    out=b''
    while a<b:
        if a<len(HEAD): p=HEAD[a:min(b,len(HEAD))]
        else: o=(a-len(HEAD))%CH; p=chunk[o:o+min(b-a,CH-o)]
        out+=p; a+=len(p)
    return out
MOV=[{"num":1,"name":"Silent Stretch","stream_type":"movie","stream_id":1000,"stream_icon":"","rating":"5","added":"1600000000","category_id":"100","container_extension":"mp4","year":"2001","plot":"A made-up test movie."}]
class H(BaseHTTPRequestHandler):
    protocol_version='HTTP/1.1'
    def log_message(s,*a): pass
    def send(s,b,t='application/json',c=200):
        s.send_response(c); s.send_header('Content-Type',t); s.send_header('Content-Length',str(len(b))); s.end_headers(); s.wfile.write(b)
    def do_GET(s):
        global dead
        u=urlparse(s.path); p=u.path; q=parse_qs(u.query)
        if p=='/ctl/log': return s.send(json.dumps(log).encode())
        if p=='/ctl/reset': log.clear(); return s.send(b'ok')
        if p=='/ctl/dead': dead=q['on'][0]=='1'; return s.send(b'ok')
        if p.startswith('/movie/'): return s.movie()
        log.append({'at':time.strftime('%H:%M:%S'),'path':p})
        if p=='/player_api.php':
            a=q.get('action',[''])[0]
            return s.send({'':b'{"user_info":{"auth":1,"status":"Active","username":"t"},"server_info":{"timezone":"UTC","url":"127.0.0.1"}}',
              'get_live_categories':b'[{"category_id":"1","category_name":"Live","parent_id":0}]',
              'get_live_streams':b'[{"num":1,"name":"Live 1","stream_type":"live","stream_id":1,"stream_icon":"","epg_channel_id":"a","category_id":"1"}]',
              'get_vod_categories':b'[{"category_id":"100","category_name":"Made-up","parent_id":0}]','get_vod_streams':json.dumps(MOV).encode(),
              'get_vod_info':json.dumps({"info":{"duration_secs":600,"plot":"A made-up test movie."},"movie_data":MOV[0]}).encode()}.get(a,b'[]'))
        if p=='/xmltv.php': return s.send(b'<?xml version="1.0"?><tv></tv>','application/xml')
        s.send(b'','text/plain',404)
    def movie(s):
        m=re.match(r'bytes=(\d+)-(\d*)',s.headers.get('Range','')); a=int(m[1]) if m else 0; b=int(m[2])+1 if m and m[2] else SIZE
        e={"path":"/movie","t":time.time(),"from_s":round(max(0,a-len(HEAD))/250000,1),"sent":0,"silent":False}; log.append(e); s.close_connection=True
        try:
            if not(dead and D0<=a<D1):
                s.send_response(206 if m else 200); s.send_header('Content-Type','video/mp4'); s.send_header('Accept-Ranges','bytes'); s.send_header('Content-Length',str(b-a))
                if m: s.send_header('Content-Range',f'bytes {a}-{b-1}/{SIZE}')
                s.end_headers(); stop=D0 if dead and a<D0 else b
                while a<min(b,stop): n=min(a+65536,b,stop); s.wfile.write(data(a,n)); e["sent"]+=n-a; a=n
            if a<b:
                e["silent"]=True; t=time.time(); select.select([s.connection],[],[],180); e["hung_up_after_s"]=round(time.time()-t,1)
        except OSError: pass
        e["end"]=time.time()
if __name__=='__main__':
    if len(sys.argv)>3: open(sys.argv[3],'wb').write(data(0,len(HEAD)+20*CH))
    print(G,'frames a chunk',N,'chunks',SIZE,'bytes'); ThreadingHTTPServer.allow_reuse_address=__import__('os').name!='nt'; ThreadingHTTPServer(('127.0.0.1',PORT+int(__import__('os').environ.get('LEDGER_PORT_SHIFT','0'))),H).serve_forever()
