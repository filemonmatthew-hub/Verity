import id.filemon.cekchat.*; import java.nio.file.*;
public class Banding { public static void main(String[] a) throws Exception {
 Model m=new Model(Files.newInputStream(Paths.get(a[0]))); StringBuilder b=new StringBuilder();
 for(String l:Files.readAllLines(Paths.get(a[1]))){Detektor.Hasil h=Detektor.nilai(l,m);b.append(h.skor+"|"+h.tingkat+"|"+h.tanda.toString().replace(" ","")+"|"+String.format(java.util.Locale.ROOT,"%.9f",m.peluang(Detektor.untukModel(l)))+"\n");}
 Files.writeString(Paths.get(a[2]),b);}}
