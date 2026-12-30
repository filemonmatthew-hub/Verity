# Pastikan mesin JavaScript di demo memberi hasil yang sama dengan mesin Java. Jalankan alat/bangun.sh dulu.
# Pemakaian: bash demo/banding.sh [latih.tsv]
set -e
L=$([ -n "$1" ] && realpath "$1" || true)
cd "$(dirname "$0")"; python3 ubah.py; javac -cp ../out -d t Banding.java; L="$L" python3 - <<'P'
import random,re,os
random.seed(9);L=[l.split('\t',1)[1].strip() for f in ('kasus','uji_modus_baru') for l in open(f'../tes/{f}.tsv',encoding='utf8') if '\t' in l]
if os.environ['L']:
    A=list(open(os.environ['L'],encoding='utf8'));L+=[l.rstrip('\n').split('\t',3)[3] for l in random.sample(A,min(6000,len(A)))]
o=list(L);M={'o':'0','i':'1','a':'4','e':'3','s':'5'}
for _ in range(5000):
    a,b=random.choice(L).split(),random.choice(L).split();s=' '.join(a[:random.randint(0,len(a))]+b[random.randint(0,len(b)):]);r=random.random()
    if r<.2:s=''.join(M.get(c,c) if random.random()<.4 else c for c in s)
    elif r<.35:s=re.sub(r'\b[a-z]{4,}\b',lambda m:random.choice([' ','.','-']).join(m[0]) if random.random()<.3 else m[0],s)
    elif r<.45:s=s.replace('a','а',3).replace('o','ο',2)
    elif r<.55:s=s.replace(' ',' 😂*',2)
    o.append(s)
open('t/masuk.txt','w').write('\n'.join(re.sub(r'[\n\r\x85\u2028\u2029\x0b\x0c]',' ',x) for x in o)+'\n')
P
java -cp ../out:t Banding ../app/src/main/assets/model.bin t/masuk.txt t/java.txt; node banding.js
