package local.gen24panel;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
/** Verlauf auf Platte: je Tag eine Kurvendatei (5-Minuten-Werte) und eine Datei mit Tagessummen. Reines Java. */
class Speicher {
    static final int TAGE = 400; static final long MAX = 20L << 20, FREI = 100L << 20;
    private static final DateTimeFormatter F = DateTimeFormatter.BASIC_ISO_DATE;
    private final File dir, kurven, tageDatei, heuteDatei;
    private final TreeMap<String, Summe> tage = new TreeMap<>();
    private String tag = ""; private Summe heute = new Summe();
    private long letzte = 0, zZeit = 0; private double zBez = Double.NaN, zEin = Double.NaN;
    private int block = -1, n = 0; private final double[] m = new double[5];
    boolean pausiert = false;
    Speicher(File d) {
        dir = d; kurven = new File(d, "kurven"); kurven.mkdirs(); tageDatei = new File(d, "tage.csv"); heuteDatei = new File(d, "heute.csv");
        for (String z : zeilen(tageDatei)) try { String[] f = z.split(";"); if (f[0].length() == 8) tage.put(f[0], Summe.lies(f)); } catch (RuntimeException x) { /* defekte Zeile */ }
        try {
            List<String> h = zeilen(heuteDatei);
            if (!h.isEmpty()) {
                String[] f = h.get(0).split(";"); Summe s = Summe.lies(f); tag = f[0]; heute = s;
                if (h.size() > 1) { String[] g = h.get(1).split(";"); zZeit = Long.parseLong(g[0]); zBez = Double.parseDouble(g[1]); zEin = Double.parseDouble(g[2]); }
            }
        } catch (RuntimeException x) { tag = ""; heute = new Summe(); }
    }
    long frei() { return dir.getUsableSpace(); }
    private static List<String> zeilen(File f) {
        List<String> l = new ArrayList<>();
        if (f.exists()) try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) { for (String z; (z = r.readLine()) != null;) l.add(z); } catch (IOException x) { /* leer */ }
        return l;
    }
    private static void schreib(File f, String s, boolean an) throws IOException { try (FileOutputStream o = new FileOutputStream(f, an)) { o.write(s.getBytes(StandardCharsets.UTF_8)); if (!an) o.getFD().sync(); } }
    private void ganz(File f, String s) { // erst vollstaendig schreiben, dann tauschen
        File t = new File(f.getPath() + ".neu");
        try { schreib(t, s, false); if (!t.renameTo(f)) t.delete(); } catch (IOException x) { t.delete(); }
    }
    /** Neuer Messwert. Vor 2026 ist die Uhr noch nicht gestellt. */
    synchronized void wert(LocalDateTime t, long ms, Daten d, double bez, double ein) {
        if (t.getYear() < 2026) return;
        String k = t.format(F); int b = t.getHour() * 12 + t.getMinute() / 5;
        if (!k.equals(tag) || b != block) { if (block >= 0) ablegen(); block = b; }
        if (!k.equals(tag)) {
            if (!tag.isEmpty()) tage.put(tag, heute);
            tag = k; Summe alt = tage.remove(k); heute = alt == null ? new Summe() : alt;
            aufraeumen(t.toLocalDate());
        }
        long dt = ms - letzte;
        if (letzte > 0 && dt > 0 && dt <= 60000) {
            double h = dt / 3.6e6;
            heute.pv += Math.max(0, d.pv) * h;
            if (!Double.isNaN(d.last)) heute.last += d.last * h;
            if (d.akku < 0) heute.laden -= d.akku * h;
        }
        letzte = ms;
        m[0] += d.pv; m[1] += d.last; m[2] += d.akku; m[3] += d.netz; m[4] += d.soc; n++;
        if (!Double.isNaN(bez)) {
            long jetzt = t.toEpochSecond(ZoneOffset.UTC), luecke = jetzt - zZeit;
            boolean gleich = zZeit > 0 && LocalDateTime.ofEpochSecond(zZeit, 0, ZoneOffset.UTC).toLocalDate().equals(t.toLocalDate());
            if (zZeit > 0 && luecke > -7200 && (gleich || luecke < 600)) { heute.bezug += schritt(zBez, bez); heute.ein += schritt(zEin, ein); }
            zZeit = jetzt; zBez = bez; zEin = ein;
        }
    }
    private static double schritt(double alt, double neu) { double d = neu - alt; return d > 0 && d < 500000 ? d : 0; }
    private void ablegen() {
        if (tag.isEmpty() || n == 0) return;
        pausiert = frei() < FREI;
        if (!pausiert) try { schreib(new File(kurven, tag + ".csv"), String.format(Locale.US, "%d;%.0f;%.0f;%.0f;%.0f;%.1f\n", block, m[0] / n, m[1] / n, m[2] / n, m[3] / n, m[4] / n), true); } catch (IOException x) { pausiert = true; }
        Arrays.fill(m, 0); n = 0; sichern();
    }
    synchronized void sichern() { if (!tag.isEmpty()) ganz(heuteDatei, heute.zeile(tag) + "\n" + zZeit + ";" + zBez + ";" + zEin + "\n"); }
    synchronized void ende() { ablegen(); sichern(); }
    private void aufraeumen(LocalDate h) {
        String alt = h.minusYears(20).format(F); tage.headMap(alt).clear();
        StringBuilder s = new StringBuilder(); for (Map.Entry<String, Summe> e : tage.entrySet()) s.append(e.getValue().zeile(e.getKey())).append('\n');
        ganz(tageDatei, s.toString()); sichern();
        File[] l = kurven.listFiles(); if (l == null) return;
        Arrays.sort(l); String grenze = h.minusDays(TAGE).format(F); long sum = 0;
        for (File f : l) sum += platz(f);
        for (File f : l) if (f.getName().compareTo(grenze) < 0 || sum > max()) { sum -= platz(f); f.delete(); }
    }
    long max() { return MAX; }
    private static long platz(File f) { return (f.length() + 4095) / 4096 * 4096; }
    synchronized Summe heute() { Summe s = new Summe(); s.plus(heute); return s; }
    /** Summe von bis einschliesslich, null wenn keine Daten. */
    synchronized Summe summe(LocalDate von, LocalDate bis) {
        String a = von.format(F), b = bis.format(F); Summe s = null;
        for (Summe x : tage.subMap(a, true, b, true).values()) { if (s == null) s = new Summe(); s.plus(x); }
        if (!tag.isEmpty() && tag.compareTo(a) >= 0 && tag.compareTo(b) <= 0) { if (s == null) s = new Summe(); s.plus(heute); }
        return s;
    }
    /** 288 x {pv, last, akku, netz, soc}, fehlende Bloecke null. */
    synchronized double[][] kurve(LocalDate t) {
        double[][] r = new double[288][];
        for (String z : zeilen(new File(kurven, t.format(F) + ".csv"))) try {
            String[] f = z.split(";"); double[] w = new double[5]; for (int i = 0; i < 5; i++) w[i] = Double.parseDouble(f[i + 1].equals("NaN") ? "NaN" : f[i + 1]);
            r[Integer.parseInt(f[0])] = w;
        } catch (RuntimeException x) { /* defekte Zeile */ }
        return r;
    }
    /** Anderer Zaehler: nicht mit dem alten Stand verrechnen. */
    synchronized void neuerZaehler() { zZeit = 0; letzte = 0; Arrays.fill(m, 0); n = 0; sichern(); }
    synchronized void loeschen() {
        File[] l = kurven.listFiles(); if (l != null) for (File f : l) f.delete();
        tageDatei.delete(); heuteDatei.delete(); tage.clear(); heute = new Summe(); tag = ""; block = -1; neuerZaehler();
    }
}
