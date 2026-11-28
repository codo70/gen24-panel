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
    private long wachBis; private boolean schluckt;
    private final Runnable sekunde = new Runnable() { public void run() { nacht(); bild.invalidate(); h.postDelayed(this, 1000); } };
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
    /** Dunkel in der Nachtzeit, ausser kurz nach einer Beruehrung oder bei offenem Fenster. */
    private void nacht() {
        Calendar k = Calendar.getInstance();
        boolean d = ein.getBoolean("nacht", false) && Nacht.dunkel(k.get(Calendar.HOUR_OF_DAY) * 60 + k.get(Calendar.MINUTE), ein.getInt("von", 1320), ein.getInt("bis", 360))
            && SystemClock.elapsedRealtime() >= wachBis && !(offen != null && offen.isShowing());
        if (d == bild.dunkel) return;
        bild.dunkel = d; bild.invalidate();
        WindowManager.LayoutParams a = getWindow().getAttributes();
        a.screenBrightness = d ? 0.01f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        getWindow().setAttributes(a);
    }
    /** Die Beruehrung, die den Bildschirm hell macht, loest sonst nichts aus. */
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        boolean war = bild.dunkel;
        wachBis = SystemClock.elapsedRealtime() + 30000;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { schluckt = war; nacht(); }
        return schluckt || super.dispatchTouchEvent(e);
    }
    private void zeit(Button b, String vor, int[] w, int i) {
        b.setText(vor + Nacht.text(w[i]));
        b.setOnClickListener(v -> new TimePickerDialog(this, (p, st, mi) -> { w[i] = st * 60 + mi; b.setText(vor + Nacht.text(w[i])); }, w[i] / 60, w[i] % 60, true).show());
    }
    private AlertDialog offen;
    private void fragen() {
        if (offen != null && offen.isShowing()) return;
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 16, 48, 0);
        EditText e = new EditText(this); e.setSingleLine(); e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setHint("z. B. 192.168.0.50"); e.setText(ip());
        CheckBox w = new CheckBox(this); w.setText("Bildschirm immer an"); w.setChecked(ein.getBoolean("wach", false));
        CheckBox s = new CheckBox(this); s.setText("Nach Neustart automatisch öffnen"); s.setChecked(ein.getBoolean("auto", false));
        CheckBox n = new CheckBox(this); n.setText("Nachts dunkel (Antippen macht 30 s hell)"); n.setChecked(ein.getBoolean("nacht", false));
        int[] zt = {ein.getInt("von", 1320), ein.getInt("bis", 360)};
        Button von = new Button(this), bis = new Button(this); zeit(von, "Von ", zt, 0); zeit(bis, "Bis ", zt, 1);
        LinearLayout z = new LinearLayout(this); z.addView(von, new LinearLayout.LayoutParams(0, -2, 1)); z.addView(bis, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(e); l.addView(w); l.addView(s); l.addView(n); l.addView(z);
        ScrollView rolle = new ScrollView(this); rolle.addView(l);
        offen = new AlertDialog.Builder(this).setTitle("Einstellungen (IP des Gen24)").setView(rolle).setNegativeButton("Abbrechen", null)
            .setPositiveButton("Speichern", (d, i) -> {
                String neu = sauber(e.getText().toString());
                if (!neu.equals(ip())) { tag.pvWh = 0; tag.start = tag.stand = Double.NaN; tag.letzte = 0; bild.d = null; bild.zeit = 0; }
                ein.edit().putString("ip", neu).putBoolean("wach", w.isChecked()).putBoolean("auto", s.isChecked()).putBoolean("nacht", n.isChecked()).putInt("von", zt[0]).putInt("bis", zt[1]).apply(); bild.ip = neu; bild.fehler = ""; sichern(); wach(); bild.invalidate();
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
