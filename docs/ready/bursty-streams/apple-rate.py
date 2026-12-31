# Media arrives as 2 s segments. Real time on average; silences of gap s every `every` s; afterwards the backlog comes at `speed` x real time.
# A stall = the cushion runs dry. Rate read at that moment by: Apple parent (30 s, ends at last segment), window ending now (Android before the fix), Apple with the fix.
import random
def run(gmin,gmax,emin,emax,speed,cushion,seed,dt=.05,T=900):
    r=random.Random(seed); t=0; sent=0.; nextgap=40; until=-1; clos=[]; seg=2.; stalls=[]; play=-cushion; stalled=False
    while t<T:
        if t>=nextgap: until=t+r.uniform(gmin,gmax); nextgap=until+r.uniform(emin,emax)
        if t>=until: sent=min(t,sent+dt*speed) if sent<t-dt else t
        while sent>=(len(clos)+1)*seg: clos.append(t)
        have=len(clos)*seg
        if not stalled:
            play+=dt
            if play>=have and t>40: stalled=True; stalls.append((t,list(clos)))
        elif have-play>=cushion*.9: stalled=False
        t+=dt
    return stalls
def short(c,now=None):
    end=c[-1]; w=[x for x in c if x>=end-30]
    if now is None: span=w[-1]-w[0]; return None if span<15 else (len(w)-1)*2/span
    w=[x for x in c if x>=now-30]; return len(w)*2/30
def fix(c,t):
    s=short(c); 
    w=[x for x in c if c[-1]-x<=120]; span=w[-1]-w[0]; l=(len(w)-1)*2/span if span>=45 else None
    if t-c[-1]>15: return s
    return l if s is None else s if l is None else max(s,l)
print('silence      every       catch-up  stalls  too slow: Apple now / measured to now / with the fix')
for g in ((4,6),(6,10),(8,9)):
  for e in ((10,20),(20,40)):
    for sp in (50,3,1.5,1.2):
        n=a=b=f=0
        for seed in range(12):
            for t,c in run(*g,*e,sp,6,seed):
                n+=1; x=short(c); a+= x is not None and x<.9; b+=short(c,t)<.9; y=fix(c,t); f+= y is not None and y<.9
        if n: print(f'{g} s  {e} s  {sp:>4}x  {n:5}   {a/n:5.0%} / {b/n:5.0%} / {f/n:5.0%}')
