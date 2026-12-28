import id.filemon.cekchat.Detektor;
import java.nio.file.*; import java.util.*;
public class Ukur { public static void main(String[] a) throws Exception {
  int[][] c=new int[3][3]; long ns=0; int n=0; boolean show=a.length>1;
  for(String l:Files.readAllLines(Paths.get(a[0]))){ if(l.startsWith("#")) continue; int i=l.indexOf('\t'); int y=l.charAt(0)-'0'; String t=l.substring(i+1);
    long s=System.nanoTime(); Detektor.Hasil h=Detektor.nilai(t); ns+=System.nanoTime()-s; n++;
    c[y][h.tingkat.ordinal()]++; boolean w=h.skor>=40; if(show&&(w!=(y==1))) System.out.println(y+" "+h.skor+" "+h.tanda+" "+t.substring(0,Math.min(170,t.length()))); }
  String[] nm={"normal","penipuan","promo"}; for(int i=0;i<3;i++) System.out.println(nm[i]+" [aman,hati,bahaya]="+Arrays.toString(c[i]));
  System.out.printf("%d pesan, %.2f ms/pesan%n",n,ns/1e6/n);
}}
