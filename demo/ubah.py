import re,base64
import os;os.chdir(os.path.dirname(os.path.abspath(__file__)));os.makedirs('t',exist_ok=True)
R='../app/src/main/';J=R+'java/id/filemon/cekchat/'
s=open(J+'Detektor.java',encoding='utf8').read();z=open(J+'Samaran.java',encoding='utf8').read()
out=['// Dibuat otomatis dari Detektor.java, Samaran.java, dan Model.java di repo cek-chat.','const RAHASIA = '+re.search(r'String RAHASIA = (".*?");\n',s).group(1)+';']
n=0
for src,pat in((s,r'static final Pattern (\w+) = p\(\s*(.*?)\);\n'),(z,r'static final Pattern (\w+) = Pattern\.compile\(\s*(.*?)\);\n')):
    for m in re.finditer(pat,src,re.S):
        lit=m[2].strip()
        nama='URL_' if m[1]=='URL' else m[1]
        out.append(f'const {nama} = new RegExp({lit}, "u");');n+=1
sing=re.search(r'String\[\] s = \{(.*?)\};',s,re.S).group(1)
out.append('const SINGKATAN = new Map(['+' '.join(sing.split())+'].map(x => x.split("=")));')
out.append('const KATA = '+re.search(r'String KATA = (.*?);\n',z,re.S).group(1)+';')
out.append('const SERUPA = '+re.search(r'String SERUPA = (.*?);\n',z).group(1)+';')
print(n,'pola')
open('t/model.b64','w').write(base64.b64encode(open(R+'assets/model.bin','rb').read()).decode())
out.append(open('mesin.js').read());open('t/mesin_data.js','w').write('\n'.join(out)+'\n')
