package local.gen24panel;
import android.content.Context;
import android.graphics.*;
import java.time.LocalDate;
/** Kurven und Balken. */
// shortcut: Verlauf bleibt hoch (750 x 1334) und ist auf quadratischen Displays klein; eigene Lage, wenn das jemand braucht
final class Verlauf extends Flaeche {
    Speicher sp; Runnable zurueck;
    final Zeitraum z = new Zeitraum(0, LocalDate.now());
    private int marke = -1; private double[][] k = new double[288][]; private Summe[] s = new Summe[0]; private Summe ges;
    private static final float L = 96, R = 702, OB = 300, UN = 700;
    private static final String[] ART = {"Tag", "Woche", "Monat", "Jahr"};
    Verlauf(Context c) { super(c); }
    void laden() {
        if (sp == null) return;
        ges = sp.summe(z.von(), z.bis());
        if (z.art == 0) k = sp.kurve(z.d);
        else { s = new Summe[z.balken()]; for (int i = 0; i < s.length; i++) { LocalDate[] b = z.balken(i); s[i] = sp.summe(b[0], b[1]); } }
        invalidate();
    }
    void heute() { z.art = 0; z.d = LocalDate.now(); marke = -1; laden(); }
    @Override void tipp(float x, float y) {
        if (y >= 1200) { if (zurueck != null) zurueck.run(); return; }
        if (y >= 36 && y <= 120) { z.art = Math.max(0, Math.min(3, (int) ((x - 36) / 170))); marke = -1; laden(); }
        else if (y > 120 && y <= 250 && (x < 190 || x > 560)) { z.schritt(x < 190 ? -1 : 1, LocalDate.now()); marke = -1; laden(); }
        else if (y > 260 && y < 760) {
            int n = z.art == 0 ? 288 : z.balken(), i = (int) Math.floor((x - L) / (R - L) * n);
            i = i < 0 || i >= n || i == marke ? -1 : i;
            if (i >= 0 && z.art == 0 && k[i] == null) { int b = -1; for (int j = 0; j < 288; j++) if (k[j] != null && (b < 0 || Math.abs(j - i) < Math.abs(b - i))) b = j; i = b; }
            marke = i; invalidate();
        }
    }
    private float y(double w, double max) { return (float) (UN - (UN - OB) * Math.max(0, w) / max); }
    private void achse(Canvas c, double max, String e) {
        t(c, e, 88, OB - 28, 21, G, false, Paint.Align.RIGHT, 80);
        for (int i = 0; i <= 4; i++) {
            float y = y(max * i / 4, max); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(0xFF26313A); c.drawLine(L, y, R, y, p);
            double w = max * i / 4; t(c, w == Math.rint(w) ? "" + (long) w : String.format(java.util.Locale.GERMANY, max < 1 ? "%.2f" : "%.1f", w), 88, y + 7, 21, G, false, Paint.Align.RIGHT, 76);
        }
    }
    private void linie(Canvas c, int wert, double max, int f, float dick, boolean strich) {
        Path w = new Path(); boolean auf = false;
        for (int i = 0; i < 288; i++) {
            if (k[i] == null || Double.isNaN(k[i][wert])) { auf = false; continue; }
            float x = L + (i + .5f) * (R - L) / 288, yy = y(k[i][wert], max);
            if (auf) w.lineTo(x, yy); else w.moveTo(x, yy); auf = true;
        }
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dick); p.setColor(f); p.setStrokeCap(Paint.Cap.BUTT);
        p.setPathEffect(strich ? new DashPathEffect(new float[]{9, 6}, 0) : null); c.drawPath(w, p); p.setPathEffect(null);
    }
    private void legende(Canvas c, String[] n, int[] f) {
        float x = 36; for (int i = 0; i < n.length; i++) { p.setStyle(Paint.Style.FILL); p.setColor(f[i]); c.drawRoundRect(x, 776, x + 20, 796, 5, 5, p); t(c, n[i], x + 30, 794, 22, T, false, Paint.Align.LEFT, 300); x += 30 + p.measureText(n[i]) + 26; }
    }
    private void kasten(Canvas c, float mx, String[] zl, int[] f) {
        float b = 250, l = mx < (L + R) / 2 ? R - b : L + 6, h = 20 + zl.length * 31;
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(G); c.drawLine(mx, OB, mx, UN, p);
        box(c, l, OB + 4, l + b, OB + 4 + h, 0xF01A2229);
        for (int i = 0; i < zl.length; i++) t(c, zl[i], l + 18, OB + 38 + i * 31, 22, f[i], i == 0, Paint.Align.LEFT, b - 34);
    }
    private void kachel(Canvas c, int i, String n, String w) {
        float l = 36 + i % 3 * 232, o = 830 + i / 3 * 134; box(c, l, o, l + 214, o + 116, K);
        t(c, n, l + 20, o + 44, 24, G, false, Paint.Align.LEFT, 176); t(c, w, l + 20, o + 90, 36, T, true, Paint.Align.LEFT, 176);
    }
    @Override void male(Canvas c) {
        for (int i = 0; i < 4; i++) { float l = 36 + i * 172; boolean a = z.art == i; box(c, l, 40, l + 160, 108, a ? PV : K); t(c, ART[i], l + 80, 84, 27, a ? BG : G, a, Paint.Align.CENTER, 140); }
        box(c, 36, 140, 126, 216, K); t(c, "‹", 81, 190, 40, T, false, Paint.Align.CENTER, 80);
        boolean letzte = z.bis().compareTo(LocalDate.now()) >= 0;
        box(c, 624, 140, 714, 216, K); t(c, "›", 669, 190, 40, letzte ? O : T, false, Paint.Align.CENTER, 80);
        t(c, z.titel(), 375, 189, 32, T, false, Paint.Align.CENTER, 470);
        if (z.art == 0) tag(c); else balken(c);
        Summe x = ges == null ? new Summe() : ges; boolean da = ges != null;
        kachel(c, 0, "PV", da ? Daten.kwh(x.pv) : "–"); kachel(c, 1, "Verbrauch", da ? Daten.kwh(x.last) : "–");
        kachel(c, 2, "Autarkie", da && !Double.isNaN(x.autarkie()) ? Math.round(x.autarkie()) + " %" : "–");
        kachel(c, 3, "Bezug", da ? Daten.kwh(x.bezug) : "–"); kachel(c, 4, "Einspeisung", da ? Daten.kwh(x.ein) : "–"); kachel(c, 5, "Akku geladen", da ? Daten.kwh(x.laden) : "–");
        if (sp != null && sp.pausiert) t(c, "Wenig Speicherplatz: Kurven pausiert", 375, 1180, 24, RO, false, Paint.Align.CENTER, 678);
        knopf(c, 36, 714, "Zurück zur Live-Anzeige");
    }
    private void tag(Canvas c) {
        double max = 0; boolean da = false; for (double[] x : k) if (x != null) { da = true; max = Math.max(max, x[0]); if (!Double.isNaN(x[1])) max = Math.max(max, x[1]); }
        max = Zeitraum.grenze(max / 1000) * 1000; achse(c, 0.001 * max, "kW");
        for (int h = 0; h <= 24; h += 6) t(c, "" + h, L + h * (R - L) / 24, 736, 21, G, false, Paint.Align.CENTER, 60);
        legende(c, new String[]{"PV", "Verbrauch", "Akku % (oben = 100)"}, new int[]{PV, T, GR});
        if (!da) { t(c, "Keine Aufzeichnung", (L + R) / 2, 510, 30, G, false, Paint.Align.CENTER, 500); return; }
        float w = (R - L) / 288; p.setStyle(Paint.Style.FILL); p.setColor(0x59F4B731);
        for (int i = 0; i < 288; i++) if (k[i] != null && k[i][0] > 0) c.drawRect(L + i * w, y(k[i][0], max), L + (i + 1) * w, UN, p);
        linie(c, 0, max, PV, 4, false); linie(c, 4, 100, GR, 3, true); linie(c, 1, max, T, 3, false);
        if (marke >= 0 && marke < 288 && k[marke] != null) {
            double[] x = k[marke];
            kasten(c, L + (marke + .5f) * w, new String[]{Nacht.text(marke * 5) + " Uhr", "PV " + Daten.watt(x[0]), "Haus " + Daten.watt(x[1]), Double.isNaN(x[4]) ? "Akku –" : "Akku " + Math.round(x[4]) + " %", (x[3] < 0 ? "Einspeisung " : "Bezug ") + Daten.watt(x[3])}, new int[]{T, PV, T, GR, x[3] < 0 ? BL : RO});
        }
    }
    private void balken(Canvas c) {
        double max = 0; for (Summe x : s) if (x != null) max = Math.max(max, Math.max(Math.max(x.pv, x.last), Math.max(x.bezug, x.ein)));
        max = Zeitraum.grenze(max / 1000) * 1000; achse(c, max / 1000, "kWh");
        float w = (R - L) / s.length, b = w * .86f / 4; int[] f = {PV, T, RO, BL}; p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < s.length; i++) {
            float x = L + i * w + w * .07f;
            if (s[i] != null) { double[] v = {s[i].pv, s[i].last, s[i].bezug, s[i].ein}; for (int j = 0; j < 4; j++) { p.setStyle(Paint.Style.FILL); p.setColor(f[j]); c.drawRect(x + j * b, y(v[j], max), x + (j + .9f) * b, UN, p); } }
            t(c, z.unten(i), L + (i + .5f) * w, 736, 21, G, false, Paint.Align.CENTER, 60);
        }
        legende(c, new String[]{"PV", "Verbrauch", "Bezug", "Einspeisung"}, f);
        if (ges == null) t(c, "Keine Aufzeichnung", (L + R) / 2, 510, 30, G, false, Paint.Align.CENTER, 500);
        if (marke >= 0 && marke < s.length && s[marke] != null) { Summe x = s[marke]; kasten(c, L + (marke + .5f) * w, new String[]{z.name(marke), "PV " + Daten.kwh(x.pv), "Verbrauch " + Daten.kwh(x.last), "Bezug " + Daten.kwh(x.bezug), "Einsp. " + Daten.kwh(x.ein)}, new int[]{T, PV, T, RO, BL}); }
    }
}
