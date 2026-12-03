package local.gen24panel;
import android.app.*;
import android.content.SharedPreferences;
import android.hardware.*;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.*;
public final class Main extends Activity {
    private Bild bild; private Verlauf verlauf; private SharedPreferences ein; private Speicher sp;
    private final Handler h = new Handler(Looper.getMainLooper());
    private long wachBis, beruehrt, geladen; private boolean schluckt, dunkel; private float x0, y0;
    private AlertDialog offen; private final Naehe naehe = new Naehe(); private boolean vorn;
    private final SensorEventListener nah = new SensorEventListener() {
        public void onSensorChanged(SensorEvent e) { if (naehe.wechsel(e.values[0])) { wachBis = SystemClock.elapsedRealtime() + 30000; nacht(); } }
        public void onAccuracyChanged(Sensor s, int a) { }
    };
    /** Meldet den Naeherungssensor nur an, wenn er gebraucht wird. */
    private void naeherung() {
        SensorManager m = getSystemService(SensorManager.class); if (m == null) return;
        m.unregisterListener(nah); naehe.neu();
        Sensor s = m.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (vorn && s != null && ein.getBoolean("nacht", false) && ein.getBoolean("naehe", false)) m.registerListener(nah, s, SensorManager.SENSOR_DELAY_NORMAL, h);
    }
    private final Runnable sekunde = new Runnable() { public void run() { takt(); h.postDelayed(this, 1000); } };
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ein = Dienst.ein(this); sp = Dienst.speicher(this);
        bild = new Bild(this); verlauf = new Verlauf(this); verlauf.sp = sp; verlauf.setVisibility(View.GONE);
        FrameLayout f = new FrameLayout(this); f.addView(bild); f.addView(verlauf); setContentView(f);
        try { bild.version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (android.content.pm.PackageManager.NameNotFoundException x) { bild.version = "?"; }
        bild.ip = ip(); verlauf.zurueck = () -> zeige(false);
        regeln(); bild.last = i -> { Lasten x = Dienst.lasten; if (x != null) Toast.makeText(this, name(i) + (x.ein[i] ? " ist aktiv: " : " ist nicht aktiv: ") + x.text(i), Toast.LENGTH_LONG).show(); };
        bild.setOnLongClickListener(v -> { fragen(); return true; }); verlauf.setOnLongClickListener(v -> { fragen(); return true; }); verlauf.setClickable(true);
        wach(); Dienst.start(this);
        if (ip().isEmpty()) fragen();
    }
    private String ip() { return ein.getString("ip", ""); }
    private String name(int i) { String s = ein.getString("last_n" + i, ""); return s.isEmpty() ? "Last " + (i + 1) : s; }
    private void regeln() {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < 4; i++) { bild.namen[i] = ein.getString("last_n" + i, ""); if (ein.getBoolean("last_z" + i, false)) l.add(i); }
        int[] z = new int[l.size()]; for (int i = 0; i < z.length; i++) z[i] = l.get(i);
        bild.zeige = z; bild.invalidate();
    }
    /** Fragt, welche Lastmanagement-Regeln angezeigt werden. */
    private void regelnFragen() {
        Lasten x = Dienst.lasten; if (offen != null && offen.isShowing()) return;
        if (x == null) { Toast.makeText(this, "Dieser Gen24 liefert kein Lastmanagement (oder noch nicht verbunden)", Toast.LENGTH_LONG).show(); return; }
        boolean neu = !ein.getBoolean("last_gefragt", false);
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 16, 48, 0);
        CheckBox[] c = new CheckBox[4]; EditText[] e = new EditText[4];
        for (int i = 0; i < 4; i++) {
            c[i] = new CheckBox(this); c[i].setText("Last " + (i + 1) + ": " + x.text(i)); c[i].setChecked(neu ? x.eingerichtet(i) : ein.getBoolean("last_z" + i, false)); l.addView(c[i]);
            e[i] = new EditText(this); e[i].setSingleLine(); e[i].setHint("Name, z. B. Warmwasser"); e[i].setText(ein.getString("last_n" + i, "")); l.addView(e[i]);
        }
        ScrollView s = new ScrollView(this); s.addView(l);
        offen = new AlertDialog.Builder(this).setTitle("Welche Regeln anzeigen?").setView(s).setNegativeButton(neu ? "Keine" : "Abbrechen", (d, w) -> ein.edit().putBoolean("last_gefragt", true).apply())
            .setPositiveButton("Speichern", (d, w) -> {
                SharedPreferences.Editor a = ein.edit().putBoolean("last_gefragt", true);
                for (int i = 0; i < 4; i++) a.putBoolean("last_z" + i, c[i].isChecked()).putString("last_n" + i, e[i].getText().toString().trim());
                a.apply(); regeln();
            }).show();
    }
    private void zeige(boolean v) {
        if (v && verlauf.getVisibility() != View.VISIBLE) { verlauf.heute(); geladen = SystemClock.elapsedRealtime(); }
        verlauf.setVisibility(v ? View.VISIBLE : View.GONE); bild.setVisibility(v ? View.GONE : View.VISIBLE);
    }
    private void takt() {
        long j = SystemClock.elapsedRealtime();
        nacht();
        bild.d = Dienst.daten; bild.zeit = bild.d == null ? 0 : Dienst.zeit; bild.fehler = Dienst.fehler; bild.tag = sp.heute(); bild.hinweis = sp.pausiert ? "Wenig Speicherplatz: Kurven pausiert" : Dienst.teil;
        if (verlauf.getVisibility() == View.VISIBLE) {
            if (j - beruehrt > 120000) zeige(false); else if (j - geladen > 60000) { geladen = j; verlauf.laden(); } else verlauf.invalidate();
        }
        bild.lasten = Dienst.lasten;
        if (bild.lasten != null && !ein.getBoolean("last_gefragt", false) && !dunkel && !(offen != null && offen.isShowing())) {
            boolean da = false; for (int i = 0; i < 4; i++) da |= bild.lasten.eingerichtet(i);
            if (da) regelnFragen();
        }
        bild.invalidate();
    }
    private void wach() {
        if (ein.getBoolean("wach", false)) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    /** Dunkel in der Nachtzeit, ausser kurz nach einer Beruehrung oder bei offenem Fenster. */
    private void nacht() {
        Calendar k = Calendar.getInstance();
        boolean d = ein.getBoolean("nacht", false) && Nacht.dunkel(k.get(Calendar.HOUR_OF_DAY) * 60 + k.get(Calendar.MINUTE), ein.getInt("von", 1320), ein.getInt("bis", 360))
            && SystemClock.elapsedRealtime() >= wachBis && !(offen != null && offen.isShowing());
        if (d == dunkel) return;
        dunkel = bild.dunkel = verlauf.dunkel = d; bild.invalidate(); verlauf.invalidate();
        WindowManager.LayoutParams a = getWindow().getAttributes();
        a.screenBrightness = d ? 0.01f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        getWindow().setAttributes(a);
    }
    /** Die Beruehrung, die den Bildschirm hell macht, loest sonst nichts aus. Wischen wechselt die Ansicht. */
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        boolean war = dunkel; beruehrt = SystemClock.elapsedRealtime(); wachBis = beruehrt + 30000;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { schluckt = war; x0 = e.getX(); y0 = e.getY(); nacht(); }
        if (schluckt) return true;
        float dx = e.getX() - x0, dy = e.getY() - y0;
        if (Math.hypot(dx, dy) > 2 * ViewConfiguration.get(this).getScaledTouchSlop()) { bild.cancelLongPress(); verlauf.cancelLongPress(); } // Wischen ist kein langes Druecken
        if (e.getActionMasked() == MotionEvent.ACTION_UP && Math.abs(dx) > bild.getResources().getDisplayMetrics().widthPixels / 6f && Math.abs(dx) > 2 * Math.abs(dy)) {
            MotionEvent c = MotionEvent.obtain(e); c.setAction(MotionEvent.ACTION_CANCEL); super.dispatchTouchEvent(c); c.recycle();
            zeige(dx < 0); return true;
        }
        return super.dispatchTouchEvent(e);
    }
    private void zeit(Button b, String vor, int[] w, int i) {
        b.setText(vor + Nacht.text(w[i]));
        b.setOnClickListener(v -> new TimePickerDialog(this, (p, st, mi) -> { w[i] = st * 60 + mi; b.setText(vor + Nacht.text(w[i])); }, w[i] / 60, w[i] % 60, true).show());
    }
    private CheckBox haken(LinearLayout l, String s, String k) { CheckBox c = new CheckBox(this); c.setText(s); c.setChecked(ein.getBoolean(k, false)); l.addView(c); return c; }
    private void fragen() {
        if (offen != null && offen.isShowing()) return;
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 16, 48, 0);
        EditText e = new EditText(this); e.setSingleLine(); e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setHint("z. B. 192.168.0.50"); e.setText(ip()); l.addView(e);
        EditText we = new EditText(this); we.setSingleLine(); we.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        we.setHint("Weitere Wechselrichter (nur PV), z. B. 192.168.0.51"); we.setText(ein.getString("weitere", "")); l.addView(we);
        Suche[] lauf = {null}; Button su = new Button(this); su.setText("Wechselrichter suchen"); su.setOnClickListener(v -> suchen(su, e, we, lauf)); l.addView(su);
        CheckBox w = haken(l, "Bildschirm immer an", "wach"), s = haken(l, "Nach Neustart automatisch öffnen", "auto"), n = haken(l, "Nachts dunkel (Antippen macht 30 s hell)", "nacht"), na = haken(l, "Nachts auch bei Annäherung 30 s hell", "naehe");
        int[] zt = {ein.getInt("von", 1320), ein.getInt("bis", 360)};
        Button von = new Button(this), bis = new Button(this), weg = new Button(this), last = new Button(this); zeit(von, "Von ", zt, 0); zeit(bis, "Bis ", zt, 1);
        LinearLayout z = new LinearLayout(this); z.addView(von, new LinearLayout.LayoutParams(0, -2, 1)); z.addView(bis, new LinearLayout.LayoutParams(0, -2, 1)); l.addView(z);
        last.setText("Lastmanagement: Regeln wählen"); last.setOnClickListener(v -> { offen.dismiss(); regelnFragen(); }); l.addView(last);
        weg.setText("Verlauf löschen"); weg.setOnClickListener(v -> loeschen("Alle aufgezeichneten Werte löschen?")); l.addView(weg);
        Button alles = new Button(this); alles.setText("Alles zurücksetzen (neuer Wechselrichter)"); alles.setOnClickListener(v -> zuruecksetzen()); l.addView(alles);
        Button se = new Button(this); se.setText("Sensoren anzeigen"); se.setOnClickListener(v -> sensoren()); l.addView(se);
        ScrollView rolle = new ScrollView(this); rolle.addView(l);
        offen = new AlertDialog.Builder(this).setTitle("Einstellungen (IP des Gen24), Version " + bild.version).setView(rolle).setOnDismissListener(d -> { if (lauf[0] != null) lauf[0].stopp(); }).setNegativeButton("Abbrechen", null)
            .setPositiveButton("Speichern", (d, i) -> {
                String alt = ip(), neu = Suche.sauber(e.getText().toString());
                ein.edit().putString("ip", neu).putString("weitere", Suche.liste(we.getText().toString(), neu)).putBoolean("wach", w.isChecked()).putBoolean("auto", s.isChecked()).putBoolean("nacht", n.isChecked()).putBoolean("naehe", na.isChecked()).putInt("von", zt[0]).putInt("bis", zt[1]).apply();
                if (!neu.equals(alt)) { Dienst.daten = null; Dienst.lasten = null; ein.edit().putBoolean("last_gefragt", false).apply(); Dienst.fehler = ""; bild.ip = neu; sp.neuerZaehler(); if (!alt.isEmpty()) loeschen("Neue IP. Ist es ein anderer Wechselrichter? Dann den alten Verlauf löschen."); }
                wach(); naeherung(); Dienst.start(this); takt();
            }).show();
    }
    /** Zeigt Naeherung und Helligkeit live mit kleinstem und groesstem Wert. Nur zum Pruefen. */
    private void sensoren() {
        SensorManager m = getSystemService(SensorManager.class); List<SensorEventListener> hoerer = new ArrayList<>();
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48, 16, 48, 0);
        int[] art = {Sensor.TYPE_PROXIMITY, Sensor.TYPE_LIGHT}; String[] n = {"Näherung", "Helligkeit"};
        for (int i = 0; i < 2; i++) {
            TextView t = new TextView(this); t.setTextSize(20); t.setPadding(0, 8, 0, 8); l.addView(t);
            Sensor s = m == null ? null : m.getDefaultSensor(art[i]); String name = n[i];
            if (s == null) { t.setText(name + ": kein Sensor"); continue; }
            String kopf = name + " (" + s.getName() + ", max " + s.getMaximumRange() + ")\n";
            t.setText(kopf + "noch kein Wert");
            float[] g = {Float.MAX_VALUE, -Float.MAX_VALUE}; int[] z = {0};
            SensorEventListener e = new SensorEventListener() {
                public void onSensorChanged(SensorEvent v) {
                    float w = v.values[0]; g[0] = Math.min(g[0], w); g[1] = Math.max(g[1], w); z[0]++; wachBis = SystemClock.elapsedRealtime() + 30000;
                    t.setText(kopf + "Wert " + w + "\nkleinster " + g[0] + ", größter " + g[1] + ", Meldungen " + z[0]);
                }
                public void onAccuracyChanged(Sensor x, int a) { }
            };
            hoerer.add(e);
            if (!m.registerListener(e, s, SensorManager.SENSOR_DELAY_NORMAL, h)) t.setText(kopf + "lässt sich nicht lesen");
        }
        ScrollView r = new ScrollView(this); r.addView(l);
        new AlertDialog.Builder(this).setTitle("Sensoren (Hand davor halten)").setView(r).setPositiveButton("Schließen", null)
            .setOnDismissListener(d -> { for (SensorEventListener e : hoerer) m.unregisterListener(e); }).show();
    }
    /** Sucht im Netz und laesst einen Fund ins IP-Feld uebernehmen, Geraete ohne Zaehler ins Feld der weiteren. Gespeichert wird erst mit "Speichern". */
    private void suchen(Button b, EditText feld, EditText weitere, Suche[] lauf) {
        Suche s = new Suche(); lauf[0] = s; b.setEnabled(false); b.setText("Suche läuft …");
        Runnable stand = new Runnable() { public void run() { wachBis = SystemClock.elapsedRealtime() + 30000; b.setText("Suche läuft … " + s.fertig.get() + " / " + s.gesamt); h.postDelayed(this, 300); } };
        h.postDelayed(stand, 300);
        new Thread(() -> {
            List<Suche.Fund> l = new ArrayList<>(); boolean netz = false;
            try {
                Set<String> z = new LinkedHashSet<>(); for (String ich : Suche.eigene()) z.addAll(Suche.nachbarn(ich));
                netz = !z.isEmpty(); if (netz) l = s.los(z);
            } catch (Exception x) { /* keine Funde */ }
            List<Suche.Fund> funde = l; boolean verbunden = netz;
            h.post(() -> {
                h.removeCallbacks(stand); b.setEnabled(true); b.setText("Wechselrichter suchen");
                if (s.gestoppt() || isFinishing() || isDestroyed()) return;
                AlertDialog.Builder a = new AlertDialog.Builder(this);
                if (funde.isEmpty()) a.setTitle("Nichts gefunden").setMessage(verbunden ? "Im selben Netz antwortet kein Fronius-Gerät. Ist die Solar API am Gen24 eingeschaltet (Kommunikation, Solar API)?" : "Keine Verbindung mit WLAN oder LAN.").setPositiveButton("OK", null).show();
                else {
                    String[] t = new String[funde.size()]; for (int i = 0; i < t.length; i++) t[i] = funde.get(i).ip + "\n" + funde.get(i).text;
                    a.setTitle("Gefunden: " + t.length).setItems(t, (d, i) -> {
                        feld.setText(funde.get(i).ip); StringBuilder w = new StringBuilder(weitere.getText());
                        for (Suche.Fund f : funde) if (!f.passt && f != funde.get(i)) w.append(", ").append(f.ip); // Geraete ohne Zaehler: nur PV
                        weitere.setText(Suche.liste(w.toString(), funde.get(i).ip));
                    }).setNegativeButton("Abbrechen", null).show();
                }
            });
        }).start();
    }
    private void zuruecksetzen() {
        new AlertDialog.Builder(this).setTitle("Alles zurücksetzen?").setMessage("IP, Regeln, Namen, alle Einstellungen und der gesamte Verlauf werden gelöscht. Das lässt sich nicht rückgängig machen.")
            .setNegativeButton("Abbrechen", null).setPositiveButton("Zurücksetzen", (d, i) -> {
                if (offen != null) offen.dismiss();
                ein.edit().clear().commit(); // zuerst die IP weg, dann nimmt der Dienst nichts mehr an
                stopService(new android.content.Intent(this, Dienst.class));
                sp.loeschen(); Dienst.daten = null; Dienst.lasten = null; Dienst.zeit = 0; Dienst.fehler = "";
                bild.ip = ""; regeln(); wach(); naeherung(); zeige(false); takt(); fragen();
            }).show();
    }
    private void loeschen(String t) {
        new AlertDialog.Builder(this).setTitle("Verlauf").setMessage(t).setNegativeButton("Behalten", null).setPositiveButton("Löschen", (d, i) -> { sp.loeschen(); verlauf.laden(); takt(); }).show();
    }
    @Override protected void onResume() {
        super.onResume();
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        vorn = true; naeherung(); Dienst.sichtbar = true; Dienst.start(this); h.removeCallbacks(sekunde); h.post(sekunde);
    }
    @Override protected void onPause() { super.onPause(); vorn = false; naeherung(); Dienst.sichtbar = false; h.removeCallbacks(sekunde); sp.sichern(); }
}
