package local.gen24panel;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
/** Liest den Gen24 auch im Hintergrund und zeichnet auf. */
public final class Dienst extends Service {
    static volatile Lasten lasten; static volatile long lastenZeit; static volatile Daten daten; static volatile long zeit; static volatile String fehler = "", teil = ""; static volatile boolean sichtbar;
    private static Speicher speicher;
    private volatile Thread leser; private PowerManager.WakeLock wach;
    static synchronized Speicher speicher(Context c) { if (speicher == null) speicher = new Speicher(new File(c.getApplicationContext().getFilesDir(), "verlauf")); return speicher; }
    static SharedPreferences ein(Context c) { return c.getSharedPreferences("e", 0); }
    static void start(Context c) { if (!ein(c).getString("ip", "").isEmpty()) try { c.startForegroundService(new Intent(c, Dienst.class)); } catch (RuntimeException x) { fehler = "Hintergrunddienst blockiert"; } }
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public int onStartCommand(Intent i, int f, int id) {
        NotificationManager n = getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel("a", "Aufzeichnung", NotificationManager.IMPORTANCE_MIN));
        startForeground(1, new Notification.Builder(this, "a").setSmallIcon(android.R.drawable.ic_menu_recent_history).setContentTitle("Gen24 Panel zeichnet auf")
            .setContentIntent(PendingIntent.getActivity(this, 2, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE)).build());
        if (leser == null) {
            wach = getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "gen24panel:lesen"); wach.acquire();
            Thread t = new Thread(this::lesen); leser = t; t.start();
        }
        return START_STICKY;
    }
    @Override public void onDestroy() {
        Thread t = leser; leser = null; if (t != null) t.interrupt();
        speicher(this).ende(); if (wach != null && wach.isHeld()) wach.release(); super.onDestroy();
    }
    private void lesen() {
        Thread ich = Thread.currentThread(); long zaehler = 0, lastVersuch = 0; Speicher sp = speicher(this); String vorher = "";
        while (leser == ich) {
            String ip = ein(this).getString("ip", "");
            if (!ip.isEmpty()) try {
                String fl = "/solar_api/v1/GetPowerFlowRealtimeData.fcgi", weg = "";
                java.util.List<String> adr = new java.util.ArrayList<>(); java.util.List<Daten> alle = new java.util.ArrayList<>();
                adr.add(ip); alle.add(Daten.lies(hole("http://" + ip + fl)));
                for (String w : ein(this).getString("weitere", "").split(", ")) if (!w.isEmpty()) try { alle.add(Daten.lies(hole("http://" + w + fl))); adr.add(w); } catch (Exception x) { weg += " " + w; }
                int b = Daten.basis(alle); Daten d = alle.get(b); String h = adr.get(b); // Netz, Akku, Zaehler und Lasten vom Geraet mit Zaehler
                for (int i = 0; i < alle.size(); i++) if (i != b) d.dazu(alle.get(i).pv);
                teil = weg.isEmpty() ? "" : "Nicht erreichbar:" + weg + " (PV zu niedrig)";
                if (!h.equals(vorher)) { zaehler = 0; lastVersuch = 0; lasten = null; vorher = h; }
                double[] z = {Double.NaN, Double.NaN}; long jetzt = SystemClock.elapsedRealtime();
                if (zaehler == 0 || jetzt - zaehler > 60000) {
                    zaehler = jetzt;
                    try { z = Daten.zaehler(hole("http://" + h + "/solar_api/v1/GetMeterRealtimeData.cgi?Scope=System")); } catch (Exception x) { /* naechste Minute wieder */ }
                }
                if (lastVersuch == 0 || jetzt - lastVersuch > (lasten == null ? 60000 : 9000)) {
                    lastVersuch = jetzt; // interne Schnittstelle: fehlt sie, laeuft der Rest normal weiter
                    try { Lasten l = Lasten.lies(hole("http://" + h + "/api/status/emrs")); if (ip.equals(ein(this).getString("ip", ""))) { lasten = l; lastenZeit = SystemClock.elapsedRealtime(); } }
                    catch (Exception x) { if (SystemClock.elapsedRealtime() - lastenZeit > 60000) lasten = null; }
                }
                if (ip.equals(ein(this).getString("ip", ""))) {
                    sp.wert(LocalDateTime.now(), SystemClock.elapsedRealtime(), d, z[0], z[1]);
                    daten = d; zeit = SystemClock.elapsedRealtime(); fehler = "";
                }
            } catch (Exception x) {
                fehler = x instanceof FileNotFoundException ? "Solar API am Gen24 einschalten" : x instanceof org.json.JSONException ? "Unerwartete Antwort" : "Gen24 " + ip + " nicht erreichbar";
            }
            try { Thread.sleep(sichtbar ? 5000 : 10000); } catch (InterruptedException x) { return; }
        }
    }
    private static String hole(String u) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection(Proxy.NO_PROXY);
        c.setConnectTimeout(4000); c.setReadTimeout(6000); c.setUseCaches(false);
        try (InputStream i = c.getInputStream()) {
            ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n;
            while ((n = i.read(b)) > 0) { o.write(b, 0, n); if (o.size() > 1 << 20) throw new IOException("zu gross"); }
            return o.toString("UTF-8");
        } finally { c.disconnect(); }
    }
}
