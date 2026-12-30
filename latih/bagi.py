import csv,random,re
rows=[(r[0],r[1]) for r in csv.reader(open('SUMBER/ardlcleon145-stack__scam-detection/data/dataset_sms_spam_v1.csv',encoding='utf-8-sig'))][1:]
seen=set();u=[]
for t,l in rows:
    k=re.sub(r'\W|\d','',t.lower())[:80]
    if k in seen: continue
    seen.add(k);u.append((' '.join(t.split()),l))
random.Random(7).shuffle(u);h=len(u)//2
for n,p in(('dev',u[:h]),('test',u[h:])): open('HASIL/'+n+'.tsv','w').write(''.join(f'{l}\t{t}\n' for t,l in p));print(n,len(p))
