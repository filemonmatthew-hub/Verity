import subprocess,sys,os; sys.path.insert(0,'latih')
import subprocess,sys,re,random,collections,numpy as np
from scipy.sparse import csr_matrix
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import StratifiedKFold
import buatan
D='HASIL/'
JD=re.compile(r'slot|gacor|cor\b|casino|kasino|togel|t0g|toto|maxwin|wd\b|depo|jackpot|jp\b|scatter|zeus|olympus|pragmatic|mahjong|rtp|bet\b|\d{2}bet|poker|bonus|spin|sbobet|judi|taruhan|hoki|bandar|parlay|domino',re.I)
L=[l.rstrip('\n').split('\t',2) for l in open(D+'latih.tsv')]; n0=len(L)
L=[(t,int(y),s) for y,s,t in L if not(s.startswith('ekaputra') and y=='1' and not JD.search(t))]; print('label judi dari gambar dibuang',n0-len(L))
L+=[(t,y,'buatan') for t,y in buatan.semua()]
def fit(T):
    open('/tmp/in.txt','w').write('\n'.join(x.replace('\n',' ').replace('\r',' ').replace('\x85',' ').replace('\u2028',' ') for x in T)+'\n')
    subprocess.run(['java','-cp','out','Ekstrak','/tmp/in.txt','/tmp/fx.txt'],check=True,stderr=subprocess.DEVNULL)
    R=[l.rstrip('\n').split('\t') for l in open('/tmp/fx.txt')]; assert len(R)==len(T),(len(R),len(T))
    I=[list(map(int,r[2].split())) for r in R]; p=np.cumsum([0]+[len(i) for i in I])
    X=csr_matrix((np.concatenate([np.full(len(i),1/np.sqrt(max(1,len(i)))) for i in I]),np.concatenate([np.array(i,int) for i in I]),p),shape=(len(T),65536))
    return X,np.array([int(r[0]) for r in R]),[r[1] for r in R]
X,A,S=fit([t for t,_,_ in L]); y=np.array([v for _,v,_ in L]); src=np.array([s for *_,s in L])
w=np.ones(len(y)); w[(src=='ekaputra_judol_2026')]=.5; w[src=='buatan']=1.0
print('latih',len(y),'penipuan',y.sum(),dict(collections.Counter(src)))
best=None
for C in(3,10,30,100):
    p=np.zeros(len(y))
    for a,b in StratifiedKFold(5,shuffle=True,random_state=1).split(X,y): p[b]=LogisticRegression(C=C,max_iter=2000,class_weight='balanced').fit(X[a],y[a],w[a]).predict_proba(X[b])[:,1]
    nb=src!='buatan'; ns=nb&(src!='ekaputra_judol_2026')
    print('C',C,[(f'ambang {t}',f'recall {(p[nb&(y==1)]>=t).mean():.3f}',f'salah tuduh {(p[nb&(y==0)]>=t).mean():.4f}',f'sms saja {(p[ns&(y==0)]>=t).mean():.4f}') for t in(.5,.7,.85)])
    if C==10: best=p
np.savez('HASIL/cv.npz',p=best,A=A,y=y,src=src)
import struct
m=LogisticRegression(C=10,max_iter=3000,class_weight='balanced').fit(X,y,w); W=m.coef_[0]; k=np.abs(W).max()/127
q=np.round(W/k).astype(np.int8); import os; os.makedirs('app/src/main/assets',exist_ok=True)
open('app/src/main/assets/model.bin','wb').write(struct.pack('>iff',0x43434D31,k,m.intercept_[0])+q.tobytes())
p1=m.predict_proba(X)[:,1]; p2=1/(1+np.exp(-(X@(q*k)+m.intercept_[0]))); print('beda setelah dimampatkan maks',abs(p1-p2).max(), 'bobot nol',(q==0).mean())
