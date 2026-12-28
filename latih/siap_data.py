import csv,json,glob,re,collections,random
R='SUMBER/'; B=lambda t:' '.join(str(t).split())
K=lambda t:re.sub(r'\W|\d|_','',t.lower())
def sh(t): k=K(t); return {k[i:i+6] for i in range(max(1,len(k)-5))}
rd=lambda p:list(csv.DictReader(open(p,encoding='utf-8-sig',errors='replace')))
uji={}
uji['sms_lama']=[(l.split('\t',1)[1].rstrip('\n'),int(l[0]=='1')) for l in open('HASIL/test.tsv')]
uji['asli_2022_2026']=[(B(r['teks']),int(r['label']=='1')) for r in rd(R+'ardlcleon145-stack__scam-detection/data/dataset_baru.csv')]
c=[]
for f in glob.glob(R+'lildwagz__phishguard/data/raw/indo/curated_2022plus/*.jsonl'):
    for l in open(f): 
        o=json.loads(l); c.append((B(o['text']),int(o['label']=='phishing')))
uji['berita_2022plus']=c
latih=[]
latih+=[(l.split('\t',1)[1].rstrip('\n'),int(l[0]=='1'),'rahmi_wibisono_2016') for l in open('HASIL/dev.tsv')]
for l in open(R+'agustinustheo__indonesian-sms-spam-filtering/training_script/corpus/sms_corpus/data.txt',errors='replace'):
    if '<%>' in l: a,t=l.split('<%>',1); latih.append((B(t),int(a.strip()=='2'),'theodorus_dkk'))
for f in glob.glob(R+'bopbi__indonesia-sms-spam-dataset/*/*.txt'): latih.append((B(open(f,errors='replace').read()),int('promo' not in f and 'premium' not in f),'bopbi'))
for r in rd(R+'lildwagz__phishguard/data/processed/phishguard_sms.csv'):
    if r['source']=='judol_0xrafie': latih.append((B(r[[k for k in r if k in('text','teks','message')][0]]),int(r['label']=='phishing'),'ekaputra_judol_2026'))
for r in rd(R+'federicovalverde8__gakkelewat/data/dataset_penipuan.csv'): latih.append((B(r['teks']),int(r['label']=='penipuan'),'gakkelewat_buatan'))
g=rd(R+'federicovalverde8__gakkelewat/data/dataset_pesan_grup.csv'); print(g[0].keys())
for r in g: latih.append((B(max(r.values(),key=lambda v:len(v or ''))),0,'gakkelewat_buatan'))
for r in rd(R+'btc-droid__deteksi-phishing-id/data/sample_data.csv'): latih.append((B(r['text']),int(r['label']),'btcdroid_buatan'))
T=[sh(t) for v in uji.values() for t,_ in v]; inv=collections.defaultdict(list)
for i,s in enumerate(T):
    for x in s: inv[x].append(i)
seen={};out=[];buang=collections.Counter()
for t,y,s in latih:
    k=K(t)[:100]
    if len(K(t))<3: buang['kosong']+=1; continue
    if k in seen: buang['duplikat']+=1; continue
    q=sh(t); n=collections.Counter(i for x in q for i in inv.get(x,()))
    if any(c/(len(q)+len(T[i])-c)>.6 for i,c in n.most_common(3)): buang['mirip data ujian']+=1; continue
    seen[k]=1; out.append((t,y,s))
print('dibuang',dict(buang)); print('latih',len(out),collections.Counter((s,y) for _,_,s in [()]*0) if 0 else collections.Counter((s,y) for t,y,s in out))
for n,v in uji.items(): print(n,len(v),sum(y for _,y in v)); open(f'HASIL/uji_{n}.tsv','w').write(''.join(f'{y}\t{t}\n' for t,y in v))
open('HASIL/latih.tsv','w').write(''.join(f'{y}\t{s}\t{t}\n' for t,y,s in out))
