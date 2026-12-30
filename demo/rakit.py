# python3 demo/rakit.py <tujuan.html>
import re,base64,os,sys,subprocess
tuju=os.path.abspath(sys.argv[1])
os.chdir(os.path.dirname(os.path.abspath(__file__)));subprocess.run([sys.executable,'ubah.py'],check=True)
b=lambda p:base64.b64encode(open(p,'rb').read()).decode()
F='node_modules/@fontsource/'
s=open('../app/src/main/java/id/filemon/cekchat/Detektor.java',encoding='utf8').read()
t=','.join(f' {m[1]}: ["{m[2]}", "{m[3]}"]' for m in re.finditer(r'\b(DATA|TRANSFER|MENDESAK|MENYAMAR|TAUTAN|IMING|SAMAR|MIRIP)\("(.*?)",\s*"(.*?)"\)',s))
assert t.count('[')==8
h=open('halaman.html',encoding='utf8').read()
for k,v in {'@@F900':b(F+'schibsted-grotesk/files/schibsted-grotesk-latin-900-normal.woff2'),'@@F400':b(F+'figtree/files/figtree-latin-400-normal.woff2'),'@@F700':b(F+'figtree/files/figtree-latin-700-normal.woff2'),'@@MESIN':open('t/mesin_data.js').read(),'@@MODEL':open('t/model.b64').read(),'@@TANDA':t}.items(): h=h.replace(k,v)
os.makedirs(os.path.dirname(tuju),exist_ok=True)
open(tuju,'w',encoding='utf8').write(h);print(len(h))
