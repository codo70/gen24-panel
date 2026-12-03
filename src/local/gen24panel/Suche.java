package local.gen24panel;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONException;
import org.json.JSONObject;
/** Sucht im eigenen Netz (/24) nach Geraeten mit Fronius Solar API. Liest nur. */
final class Suche {
    static final class Fund {
        final String ip, text; final boolean passt;
        Fund(String ip, String text, boolean passt) { this.ip = ip; this.text = text; this.passt = passt; }
    }
    final AtomicInteger fertig = new AtomicInteger(); volatile int gesamt; private volatile boolean stopp;
    void stopp() { stopp = true; }
    boolean gestoppt() { return stopp; }

    /** Alle Adressen im /24 der eigenen Adresse, ohne die eigene. */
    static List<String> nachbarn(String eigene) {
        List<String> l = new ArrayList<>(); String n = eigene.substring(0, eigene.lastIndexOf('.') + 1);
        for (int i = 1; i < 255; i++) if (!(n + i).equals(eigene)) l.add(n + i);
        return l;
    }
    /** Eigene private IPv4-Adressen in WLAN und LAN, ohne VPN. */
    static List<String> eigene() throws SocketException {
        List<String> l = new ArrayList<>(); Enumeration<NetworkInterface> e = NetworkInterface.getNetworkInterfaces();
        while (e != null && e.hasMoreElements()) {
            NetworkInterface n = e.nextElement();
            if (!n.isUp() || n.isLoopback() || n.isPointToPoint() || !n.getName().matches("(wl|eth|en).*")) continue;
            for (InetAddress a : Collections.list(n.getInetAddresses())) if (a instanceof Inet4Address && a.isSiteLocalAddress()) l.add(a.getHostAddress());
        }
        return l;
    }
    /** Weitere Adressen, getrennt durch Komma, Strichpunkt oder Leerzeichen; ohne Hauptgeraet und doppelte. */
    static String liste(String s, String haupt) {
        Set<String> l = new LinkedHashSet<>(); for (String x : s.split("[,;\\s]+")) { x = sauber(x); if (!x.isEmpty() && !x.equals(haupt)) l.add(x); }
        return String.join(", ", l);
    }
    /** Erlaubt auch eingefuegte Adressen wie http://192.168.0.50/ */
    static String sauber(String s) { return s.trim().replaceFirst("(?i)^https?://", "").replaceFirst("/.*$", "").trim(); }
    static boolean fronius(String json) {
        try { return new JSONObject(json).optString("BaseURL").contains("/solar_api/"); } catch (JSONException x) { return false; }
    }
    /** Beschreibt den Fund anhand der Leistungsabfrage (null: keine Antwort). */
    static Fund fund(String ip, String json) {
        try {
            Daten d = Daten.lies(json); boolean z = !Double.isNaN(d.netz), a = !Double.isNaN(d.soc);
            return new Fund(ip, (z ? "mit Zähler" : "ohne Zähler") + (a ? ", Akku " + Math.round(d.soc) + " %" : ", ohne Akku"), z);
        } catch (Exception x) { return new Fund(ip, "liefert keine Leistungswerte", false); }
    }
    /** Blockiert. Passende Geraete (mit Zaehler) zuerst, dann nach Adresse. */
    List<Fund> los(Collection<String> ziele) throws InterruptedException {
        gesamt = ziele.size(); List<Fund> funde = Collections.synchronizedList(new ArrayList<>());
        ExecutorService x = Executors.newFixedThreadPool(48);
        for (String ip : ziele) x.execute(() -> {
            try {
                if (stopp || !fronius(hole("http://" + ip + "/solar_api/GetAPIVersion.cgi"))) return;
                String j = null; try { j = hole("http://" + ip + "/solar_api/v1/GetPowerFlowRealtimeData.fcgi"); } catch (IOException e) { /* unten */ }
                funde.add(fund(ip, j == null ? "" : j));
            } catch (IOException | RuntimeException e) { /* kein Fronius */ } finally { fertig.incrementAndGet(); }
        });
        x.shutdown(); x.awaitTermination(60, TimeUnit.SECONDS); x.shutdownNow();
        List<Fund> l; synchronized (funde) { l = new ArrayList<>(funde); }
        Collections.sort(l, (a, b) -> a.passt != b.passt ? (a.passt ? -1 : 1) : Long.compare(nr(a.ip), nr(b.ip)));
        return l;
    }
    private static long nr(String ip) { long n = 0; for (String s : ip.split("\\.")) n = n * 256 + Integer.parseInt(s); return n; }
    private static String hole(String u) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection(Proxy.NO_PROXY);
        c.setConnectTimeout(1200); c.setReadTimeout(4000); c.setUseCaches(false); c.setInstanceFollowRedirects(false);
        try {
            if (c.getResponseCode() != 200) throw new IOException("Code");
            try (InputStream i = c.getInputStream()) {
                ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[4096]; int n;
                while ((n = i.read(b)) > 0) { o.write(b, 0, n); if (o.size() > 1 << 16) throw new IOException("zu gross"); }
                return o.toString("UTF-8");
            }
        } finally { c.disconnect(); }
    }
}
