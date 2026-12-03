package local.gen24panel;
import java.nio.file.*;
public class Test { static int ok=0,nok=0; static void p(String n,Object a,Object b){ if(a.equals(b))ok++; else {nok++;System.out.println("FEHLER "+n+": "+a+" statt "+b);} }
 static Daten m(String pv,String g,String l,String a,String soc)throws Exception{return Daten.lies("{\"Head\":{\"Status\":{\"Code\":0}},\"Body\":{\"Data\":{\"Inverters\":{\"1\":{\"P\":1"+soc+"}},\"Site\":{\"P_PV\":"+pv+",\"P_Grid\":"+g+",\"P_Load\":"+l+",\"P_Akku\":"+a+",\"rel_Autonomy\":100}}}}");}
 public static void main(String[] z)throws Exception{
  Daten e=Daten.lies(new String(Files.readAllBytes(Paths.get(z[0])),"UTF-8"));
  System.out.println("LIVE "+e.titel()+" | PV "+Daten.watt(e.pv)+" Haus "+Daten.watt(e.last)+" Akku "+Daten.watt(e.akku)+" "+e.soc+"% Autarkie "+e.autarkie+" | Zaehler "+Daten.zaehler(new String(Files.readAllBytes(Paths.get(z[1])),"UTF-8"))[0]+" Wh");
  Daten d=m("6420","-2640","-780","-3000",",\"SOC\":64"); p("ueber",d.titel(),"2,64 kW übrig");p("text",d.text(),"Guter Moment zum Waschen");p("haus",Daten.watt(d.last),"780 W");
  p("klein",m("900","-200","-700","0","").text(),"Kleiner Überschuss");
  d=m("310","0","-920","610",",\"SOC\":47");p("sonneakku",d.titel(),"Sonne + Akku");p("sonneakku t",d.text(),"Akku 47 %, Waschen besser später");
  p("akku",m("0","0","-920","920","").titel(),"Strom vom Akku");p("akku ohne soc",m("null","0","-920","920","").text(),"Akku, Waschen besser später");
  d=m("900","10","-910","0","");p("sonne",d.titel(),"Strom von der Sonne");p("sonne t",d.text(),"Kein Netzbezug");
  d=m("2900","0","-800","-2100",",\"SOC\":47");p("laedt",d.titel(),"Akku wird geladen");p("laedt t",d.text(),"Akku 47 %, lädt mit 2,10 kW");
  p("wasch 50",m("2900","0","-800","-2100",",\"SOC\":50").text(),"Waschen möglich, Akku 50 %");p("wasch wenig",m("1900","0","-800","-1100",",\"SOC\":80").text(),"Akku 80 %, lädt mit 1,10 kW");
  p("wasch ohne soc",m("2900","0","-800","-2100","").text(),"Akku, lädt mit 2,10 kW");p("ruhe",m("0","20","-20","0","").titel(),"Kaum Verbrauch");
  d=m("null","1807","-1807","null","");p("nacht",d.titel(),"1,81 kW vom Netz");p("rottext",d.text(),"Waschen besser später");p("pv0",Daten.watt(d.pv),"0 W");p("akkufehlt",Daten.watt(d.akku),"–");
  p("ohnezaehler",m("500","null","null","0","").titel(),"Kein Zählerwert");p("runden",Daten.watt(999.6),"1,00 kW");
  try{Daten.lies("{\"Head\":{\"Status\":{\"Code\":8}},\"Body\":{\"Data\":{}}}");p("code","durch","fehler");}catch(org.json.JSONException x){ok++;}
  Path tmp=Files.createTempDirectory("sp"); java.io.File dir=tmp.toFile(); java.time.LocalDateTime s0=java.time.LocalDateTime.of(2026,5,17,10,0); long ms=1000; double NN=Double.NaN;
  Speicher sp=new Speicher(dir); Daten w=m("3600","0","-1200","-2400",",\"SOC\":50");
  for(int i=0;i<=720;i++)sp.wert(s0.plusSeconds(i*5),ms+i*5000L,w,i%12==0?10000+i:NN,i%12==0?5000+2*i:NN);
  p("pv 1h",Daten.kwh(sp.heute().pv),"3,6 kWh");p("last 1h",Daten.kwh(sp.heute().last),"1,2 kWh");p("laden",Daten.kwh(sp.heute().laden),"2,4 kWh");p("bezug",Math.round(sp.heute().bezug),720L);p("ein",Math.round(sp.heute().ein),1440L);
  p("autarkie",Math.round(sp.heute().autarkie()),40L);
  sp.wert(s0.plusMinutes(90),ms+5400000L,w,NN,NN);p("luecke",Daten.kwh(sp.heute().pv),"3,6 kWh");
  sp.ende();double[][] kv=sp.kurve(s0.toLocalDate());int za=0;for(double[] x:kv)if(x!=null)za++;p("bloecke",za,14);p("kurve pv",kv[120][0],3600.0);p("kurve soc",kv[120][4],50.0);p("kurve leer",kv[0]==null,true);
  sp=new Speicher(dir);p("neustart",Daten.kwh(sp.heute().pv),"3,6 kWh");
  sp.wert(s0.plusHours(3),9e6>0?20000000L:0,w,11000,7000);p("bezug nach ausfall",Math.round(sp.heute().bezug),1000L);
  sp.wert(s0.plusDays(1),30000000L,w,20000,9000);p("tagwechsel pv",sp.heute().pv,0.0);p("tagwechsel bezug (lange luecke)",sp.heute().bezug,0.0);
  p("gestern",Daten.kwh(sp.summe(s0.toLocalDate(),s0.toLocalDate()).pv),"3,6 kWh");p("leer",sp.summe(s0.toLocalDate().minusDays(5),s0.toLocalDate().minusDays(2))==null,true);
  sp.wert(s0.plusDays(1).plusSeconds(5),30005000L,w,19000,9000);p("zaehler rueckwaerts",sp.heute().bezug,0.0);
  sp.wert(s0.plusHours(4),30010000L,w,NN,NN);p("uhr zurueck",Math.round(sp.heute().pv)>=3600,true);
  sp.wert(java.time.LocalDateTime.of(2018,1,1,0,0),30015000L,w,NN,NN);p("uhr ungestellt",sp.summe(java.time.LocalDate.of(2018,1,1),java.time.LocalDate.of(2018,1,1))==null,true);
  sp.ende();sp=new Speicher(dir);p("summe beide",sp.summe(s0.toLocalDate(),s0.toLocalDate().plusDays(1))!=null,true);
  java.time.LocalDateTime mn=java.time.LocalDateTime.of(2026,6,1,23,59,30);sp.wert(mn,50000000L,w,30000,10000);sp.wert(mn.plusSeconds(60),50060000L,w,30050,10000);p("ueber mitternacht",Math.round(sp.heute().bezug),50L);
  Files.write(tmp.resolve("tage.csv"),"kaputt\n20260501;1;2\n20260502;1000;2000;300;4;5\n".getBytes());Files.write(tmp.resolve("heute.csv"),"xx".getBytes());sp=new Speicher(dir);
  p("defekt",Math.round(sp.summe(java.time.LocalDate.of(2026,5,1),java.time.LocalDate.of(2026,5,3)).pv),1000L);
  sp.loeschen();p("loeschen",new java.io.File(dir,"kurven").list().length,0);p("loeschen2",sp.summe(java.time.LocalDate.of(2026,1,1),java.time.LocalDate.of(2027,1,1))==null,true);
  Path t2=Files.createTempDirectory("sp2");Speicher lang=new Speicher(t2.toFile());java.time.LocalDateTime a0=java.time.LocalDateTime.of(2026,1,1,0,0);long q=1000;
  for(int tg=0;tg<800;tg++)for(int i=0;i<288;i++){lang.wert(a0.plusDays(tg).plusMinutes(i*5),q,w,NN,NN);q+=300000;}lang.ende();
  long gr=0;java.io.File[] fl=new java.io.File(t2.toFile(),"kurven").listFiles();for(java.io.File f:fl)gr+=(f.length()+4095)/4096*4096;System.out.println("800 Tage: "+fl.length+" Kurvendateien, "+gr/1024+" KB, tage.csv "+new java.io.File(t2.toFile(),"tage.csv").length()/1024+" KB");
  p("400 tage",fl.length<=401,true);p("unter 20MB",gr<(20L<<20),true);
  Path t3=Files.createTempDirectory("sp3");Speicher klein=new Speicher(t3.toFile()){long max(){return 40960;}};q=1000;for(int tg=0;tg<30;tg++)for(int i=0;i<288;i++){klein.wert(a0.plusDays(tg).plusMinutes(i*5),q,w,NN,NN);q+=300000;}
  gr=0;for(java.io.File f:new java.io.File(t3.toFile(),"kurven").listFiles())gr+=(f.length()+4095)/4096*4096;p("obergrenze",gr<=40960+16384,true);
  Path t4=Files.createTempDirectory("sp4");Speicher voll=new Speicher(t4.toFile()){long frei(){return 1000;}};for(int i=0;i<200;i++)voll.wert(a0.plusSeconds(i*5),1000+i*5000L,w,NN,NN);p("platz knapp",voll.pausiert,true);p("platz knapp keine kurve",new java.io.File(t4.toFile(),"kurven").list().length,0);p("platz knapp summe",voll.heute().pv>900,true);
  java.time.LocalDate dd=java.time.LocalDate.of(2026,5,17);Zeitraum zr=new Zeitraum(1,dd);p("woche",zr.von()+"/"+zr.bis(),"2026-05-11/2026-05-17");zr.schritt(1,dd);p("nicht in zukunft",zr.von().toString(),"2026-05-11");zr.schritt(-1,dd);p("zurueck",zr.von().toString(),"2026-05-04");
  zr=new Zeitraum(2,java.time.LocalDate.of(2028,2,10));p("feb",zr.balken(),29);p("monat bis",zr.bis().toString(),"2028-02-29");zr=new Zeitraum(3,dd);p("jahr",zr.balken(11)[1].toString(),"2026-12-31");
  p("g1",Zeitraum.grenze(0),0.4);p("g2",Zeitraum.grenze(6.5),8.0);p("g3",Zeitraum.grenze(35.5),40.0);p("g4",Zeitraum.grenze(9),12.0);
  double[] zs=Daten.zaehler(new String(Files.readAllBytes(Paths.get(z[1])),"UTF-8"));p("zaehler live",zs[0]>0&&zs[1]>0,true);
  p("n22",Nacht.dunkel(1320,1320,360),true);p("n2159",Nacht.dunkel(1319,1320,360),false);p("n0",Nacht.dunkel(0,1320,360),true);p("n559",Nacht.dunkel(359,1320,360),true);p("n6",Nacht.dunkel(360,1320,360),false);
  p("tag",Nacht.dunkel(800,780,840),true);p("tag aus",Nacht.dunkel(840,780,840),false);p("gleich",Nacht.dunkel(60,60,60),false);p("text",Nacht.text(365),"06:05");
  for(long i=0;i<9;i++){int[] v=Nacht.versatz(i*180000);p("versatz",Math.abs(v[0])<=6&&Math.abs(v[1])<=6,true);}
  String pj="{\"pin1\":{\"reason\":\"PSTR_EMRS_REASON_5\",\"state\":true},\"pin2\":{\"reason\":\"PSTR_EMRS_REASON_0\",\"state\":false},\"pin3\":{\"reason\":\"NEU\",\"state\":false}}";Lasten la=Lasten.lies(pj);
  p("l1",la.ein[0]+la.text(0),"trueLeistung über Schwellwert");p("l1e",la.eingerichtet(0),true);p("l2",la.eingerichtet(1),false);p("l3",la.text(2),"Grund unbekannt");p("l4",la.eingerichtet(3),false);
  try{Lasten.lies("{}");p("leer","durch","fehler");}catch(org.json.JSONException x){ok++;}
  try{Lasten.lies("<html>");p("html","durch","fehler");}catch(org.json.JSONException x){ok++;}
  la=Lasten.lies(new String(Files.readAllBytes(Paths.get(z[2])),"UTF-8"));for(int i=0;i<4;i++)System.out.println("LIVE Last "+(i+1)+" "+(la.ein[i]?"aktiv":"nicht aktiv")+": "+la.text(i));
  p("s1",Suche.nachbarn("10.0.0.68").size(),253);p("s2",Suche.nachbarn("10.0.0.68").contains("10.0.0.68"),false);
  p("s3",Suche.fronius("{\"BaseURL\":\"/solar_api/v1/\"}"),true);p("s4",Suche.fronius("<html>"),false);p("s5",Suche.fronius("{}"),false);
  p("s6",Suche.fund("1.2.3.4","").passt,false);p("s7",Suche.fund("1.2.3.4",new String(Files.readAllBytes(Paths.get(z[0])),"UTF-8")).passt,true);
  Naehe nh=new Naehe();p("nh1",nh.wechsel(1),false);p("nh2",nh.wechsel(1),false);p("nh3",nh.wechsel(0),true);p("nh4",nh.wechsel(0),false);p("nh5",nh.wechsel(1),true);nh.neu();p("nh6",nh.wechsel(0),false);
  Daten dz=m("1000","500","0","-200",",\"SOC\":50");dz.dazu(2000);p("dz pv",dz.pv,3000.0);p("dz haus",dz.last,3300.0);p("dz autarkie",Math.round(dz.autarkie),85L);
  dz=m("1000","-800","0","0","");dz.dazu(500);p("dz ein haus",dz.last,700.0);p("dz ein autarkie",dz.autarkie,100.0);
  dz=m("0","null","0","0","");dz.dazu(800);p("dz ohne zaehler pv",dz.pv,800.0);
  p("liste",Suche.liste("10.0.0.232; http://10.0.0.9/ 10.0.0.75,,10.0.0.232","10.0.0.75"),"10.0.0.232, 10.0.0.9");
  Daten sy=m("0","null","null","null",""),gz=m("0","1062","-1062","0",",\"SOC\":20");p("basis symo oben",Daten.basis(java.util.Arrays.asList(sy,gz)),1);p("basis gen24 oben",Daten.basis(java.util.Arrays.asList(gz,sy)),0);p("basis ohne zaehler",Daten.basis(java.util.Arrays.asList(sy,sy)),0);
  gz.dazu(sy.pv);p("nacht haus",gz.last,1062.0);p("nacht netz",gz.netz,1062.0);p("nacht soc",gz.soc,20.0);
  System.out.println(ok+" ok, "+nok+" Fehler");}}
