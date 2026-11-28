package local.gen24panel;
import android.app.*;
import android.content.SharedPreferences;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
public final class Main extends Activity {
    private Bild bild; private SharedPreferences ein; private final Tag tag = new Tag();
    private final Handler h = new Handler(Looper.getMainLooper());
    private volatile Thread leser;
    private final Runnable sekunde = new Runnable() { public void run() { bild.invalidate(); h.postDelayed(this, 1000); } };
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ein = getSharedPreferences("e", 0);
        tag.datum = ein.getString("tag", ""); tag.pvWh = ein.getFloat("pv", 0);
        tag.start = Double.longBitsToDouble(ein.getLong("start", Double.doubleToLongBits(Double.NaN)));
        tag.stand = Double.longBitsToDouble(ein.getLong("stand", Double.doubleToLongBits(Double.NaN)));
        bild = new Bild(this); bild.tag = tag; bild.ip = ip(); bild.einstellungen = this::fragen; setContentView(bild);
        bild.setOnLongClickListener(v -> { fragen(); return true; });
        wach();
        if (ip().isEmpty()) fragen();
    }
    private String ip() { return ein.getString("ip", ""); }
    private void wach() {
        if (ein.getBoolean("wach", false)) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    private AlertDialog offen;
    private void fragen() {
        if (offen != null && offen.isShowing()) return;
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 16, 48, 0);
        EditText e = new EditText(this); e.setSingleLine(); e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setHint("z. B. 192.168.0.50"); e.setText(ip());
        CheckBox w = new CheckBox(this); w.setText("Bildschirm immer an"); w.setChecked(ein.getBoolean("wach", false));
        CheckBox s = new CheckBox(this); s.setText("Nach Neustart automatisch öffnen"); s.setChecked(ein.getBoolean("auto", false));
        l.addView(e); l.addView(w); l.addView(s);
        offen = new AlertDialog.Builder(this).setTitle("IP-Adresse des Gen24").setView(l).setNegativeButton("Abbrechen", null)
            .setPositiveButton("Speichern", (d, i) -> {
                String neu = sauber(e.getText().toString());
                if (!neu.equals(ip())) { tag.pvWh = 0; tag.start = tag.stand = Double.NaN; tag.letzte = 0; bild.d = null; bild.zeit = 0; }
                ein.edit().putString("ip", neu).putBoolean("wach", w.isChecked()).putBoolean("auto", s.isChecked()).apply(); bild.ip = neu; bild.fehler = ""; sichern(); wach(); bild.invalidate();
            }).show();
    }
    /** Erlaubt auch eingefuegte Adressen wie http://192.168.0.50/ */
    static String sauber(String s) { return s.trim().replaceFirst("(?i)^https?://", "").replaceFirst("/.*$", "").trim(); }
    private void sichern() {
        ein.edit().putString("tag", tag.datum).putFloat("pv", (float) tag.pvWh).putLong("start", Double.doubleToLongBits(tag.start)).putLong("stand", Double.doubleToLongBits(tag.stand)).apply();
    }
    @Override protected void onResume() {
        super.onResume();
        bild.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        h.post(sekunde);
        Thread t = new Thread(this::lesen); leser = t; t.start();
    }
    @Override protected void onPause() { super.onPause(); leser = null; h.removeCallbacks(sekunde); sichern(); }
    private void lesen() {
        Thread ich = Thread.currentThread(); long zaehler = 0;
        while (leser == ich) {
            String ip = ip();
            if (!ip.isEmpty()) try {
                Daten d = Daten.lies(hole("http://" + ip + "/solar_api/v1/GetPowerFlowRealtimeData.fcgi"));
                double z = Double.NaN; long jetzt = SystemClock.elapsedRealtime();
                if (zaehler == 0 || jetzt - zaehler > 60000) {
                    zaehler = jetzt;
                    try { z = Daten.bezug(hole("http://" + ip + "/solar_api/v1/GetMeterRealtimeData.cgi?Scope=System")); } catch (Exception x) { /* Tageswert bleibt stehen */ }
                }
                final double wh = z;
                h.post(() -> {
                    if (leser != ich || !ip.equals(ip())) return;
                    String heute = new java.text.SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
                    tag.leistung(heute, d.pv, SystemClock.elapsedRealtime()); tag.zaehler(heute, wh);
                    bild.d = d; bild.zeit = SystemClock.elapsedRealtime(); bild.fehler = "";
                    if (!Double.isNaN(wh)) sichern();
                });
            } catch (Exception x) {
                String s = x instanceof FileNotFoundException ? "Solar API am Gen24 einschalten" : x instanceof org.json.JSONException ? "Unerwartete Antwort" : "Gen24 " + ip + " nicht erreichbar";
                h.post(() -> bild.fehler = s);
            }
            try { Thread.sleep(5000); } catch (InterruptedException x) { return; }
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
