package local.gen24panel;
import java.nio.file.*;
public class Test { static int ok=0,nok=0; static void p(String n,Object a,Object b){ if(a.equals(b))ok++; else {nok++;System.out.println("FEHLER "+n+": "+a+" statt "+b);} }
 static Daten m(String pv,String g,String l,String a,String soc)throws Exception{return Daten.lies("{\"Head\":{\"Status\":{\"Code\":0}},\"Body\":{\"Data\":{\"Inverters\":{\"1\":{\"P\":1"+soc+"}},\"Site\":{\"P_PV\":"+pv+",\"P_Grid\":"+g+",\"P_Load\":"+l+",\"P_Akku\":"+a+",\"rel_Autonomy\":100}}}}");}
 public static void main(String[] z)throws Exception{
  Daten e=Daten.lies(new String(Files.readAllBytes(Paths.get(z[0])),"UTF-8"));
  System.out.println("LIVE "+e.titel()+" | PV "+Daten.watt(e.pv)+" Haus "+Daten.watt(e.last)+" Akku "+Daten.watt(e.akku)+" "+e.soc+"% Autarkie "+e.autarkie+" | Zaehler "+Daten.bezug(new String(Files.readAllBytes(Paths.get(z[1])),"UTF-8"))+" Wh");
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
  Tag t=new Tag();long s=1000;for(int i=0;i<=720;i++)t.leistung("a",3600,s+i*5000L);p("1h 3600W",Daten.kwh(t.pvWh),"3,6 kWh");
  t.leistung("a",5000,s+720*5000L+600000);p("luecke",Daten.kwh(t.pvWh),"3,6 kWh");
  t.zaehler("a",10000);t.zaehler("a",12500);p("bezug",Daten.kwh(t.bezug()),"2,5 kWh");t.zaehler("a",Double.NaN);p("bezug2",Daten.kwh(t.bezug()),"2,5 kWh");
  t.leistung("b",0,s+9999999);p("tagwechsel",Daten.kwh(t.pvWh),"0,0 kWh");p("tagwechselbezug",Daten.kwh(t.bezug()),"–");
  p("n22",Nacht.dunkel(1320,1320,360),true);p("n2159",Nacht.dunkel(1319,1320,360),false);p("n0",Nacht.dunkel(0,1320,360),true);p("n559",Nacht.dunkel(359,1320,360),true);p("n6",Nacht.dunkel(360,1320,360),false);
  p("tag",Nacht.dunkel(800,780,840),true);p("tag aus",Nacht.dunkel(840,780,840),false);p("gleich",Nacht.dunkel(60,60,60),false);p("text",Nacht.text(365),"06:05");
  for(long i=0;i<9;i++){int[] v=Nacht.versatz(i*180000);p("versatz",Math.abs(v[0])<=6&&Math.abs(v[1])<=6,true);}
  System.out.println(ok+" ok, "+nok+" Fehler");}}
