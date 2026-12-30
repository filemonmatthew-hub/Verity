const fs=require("fs");const src=fs.readFileSync("t/mesin_data.js","utf8");
const {nilai,muatModel}=new Function(src+";return {nilai,muatModel}")();const m=muatModel(fs.readFileSync("t/model.b64","utf8"));
const L=fs.readFileSync("t/masuk.txt","utf8").split("\n").slice(0,-1),J=fs.readFileSync("t/java.txt","utf8").split("\n");let beda=0;
L.forEach((l,i)=>{const h=nilai(l,m),[s,t,d,p]=J[i].split("|");if(+s!==h.skor||t!==h.tingkat||d!=="["+h.tanda+"]"||Math.abs(p-h.p)>1e-6){if(beda++<5)console.log(l,J[i],h)}});console.log(L.length,"pesan",beda,"beda");
