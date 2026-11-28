package local.gen24panel;
import android.content.Context;
import android.graphics.*;
import android.view.View;
/** Zeichnet alles auf einer Flaeche von 750 x 1334 und passt sie ins Display ein. */
final class Bild extends View {
    Daten d; Tag tag; long zeit; String fehler = "", ip = ""; Runnable einstellungen; boolean dunkel; private int dx, dy;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int BG = 0xFF0F1418, K = 0xFF1A2229, T = 0xFFEEF2F5, G = 0xFF8FA0AD, O = 0xFF2B363F,
        PV = 0xFFF4B731, GR = 0xFF4CC38A, RO = 0xFFEF6B5A, BL = 0xFF5AA9F0;
    Bild(Context c) { super(c); setBackgroundColor(BG); }
    /** Tippen auf den Knopf unten rechts. */
    @Override public boolean onTouchEvent(android.view.MotionEvent e) {
        if (e.getAction() == android.view.MotionEvent.ACTION_UP && einstellungen != null && e.getEventTime() - e.getDownTime() < 400) {
            float m = Math.min(getWidth() / 750f, getHeight() / 1334f);
            float x = (e.getX() - (getWidth() - 750 * m) / 2) / m - dx, y = (e.getY() - (getHeight() - 1334 * m) / 2) / m - dy;
            if (x >= 450 && x <= 730 && y >= 1200) { einstellungen.run(); }
        }
        return super.onTouchEvent(e);
    }
    private void t(Canvas c, String s, float x, float y, float gr, int f, boolean fett, Paint.Align a, float max) {
        p.setStyle(Paint.Style.FILL); p.setColor(f); p.setTextAlign(a); p.setTextSize(gr);
        p.setTypeface(fett ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        float b = p.measureText(s); if (b > max) p.setTextSize(gr * max / b);
        c.drawText(s, x, y, p);
    }
    private void box(Canvas c, float l, float o, float r, float u, int f) { p.setStyle(Paint.Style.FILL); p.setColor(f); c.drawRoundRect(l, o, r, u, 26, 26, p); }
    private void pfeil(Canvas c, float x1, float y1, float x2, float y2, int f, boolean an) {
        float L = (float) Math.hypot(x2 - x1, y2 - y1), u = (x2 - x1) / L, v = (y2 - y1) / L;
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(an ? 9 : 5); p.setColor(an ? f : O);
        c.drawLine(x1, y1, x2, y2, p);
        if (!an) return;
        Path w = new Path(); w.moveTo(x2 + u * 16, y2 + v * 16); w.lineTo(x2 - u * 18 - v * 20, y2 - v * 18 + u * 20); w.lineTo(x2 - u * 18 + v * 20, y2 - v * 18 - u * 20); w.close();
        p.setStyle(Paint.Style.FILL); c.drawPath(w, p);
    }
    private void kreis(Canvas c, float x, float y, int f, String n, String w, String s) {
        p.setStyle(Paint.Style.FILL); p.setColor(K); c.drawCircle(x, y, 84, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8); p.setColor(f); c.drawCircle(x, y, 84, p);
        t(c, n, x, y - 30, 22, G, false, Paint.Align.CENTER, 130);
        t(c, w, x, y + 16, 34, T, true, Paint.Align.CENTER, 146);
        t(c, s, x, y + 48, 21, T, false, Paint.Align.CENTER, 112);
    }
    private void kachel(Canvas c, int i, String n, String w) {
        float l = 36 + i * 232; box(c, l, 1060, l + 214, 1176, K);
        t(c, n, l + 20, 1104, 24, G, false, Paint.Align.LEFT, 176); t(c, w, l + 20, 1150, 36, T, true, Paint.Align.LEFT, 176);
    }
    @Override protected void onDraw(Canvas c) {
        float m = Math.min(getWidth() / 750f, getHeight() / 1334f);
        c.translate((getWidth() - 750 * m) / 2, (getHeight() - 1334 * m) / 2); c.scale(m, m);
        int[] vs = Nacht.versatz(android.os.SystemClock.elapsedRealtime()); dx = vs[0]; dy = vs[1]; c.translate(dx, dy);
        t(c, "Photovoltaik", 36, 66, 28, G, false, Paint.Align.LEFT, 400);
        t(c, new java.text.SimpleDateFormat("HH:mm", java.util.Locale.GERMANY).format(new java.util.Date()), 714, 66, 28, G, false, Paint.Align.RIGHT, 200);
        long alter = zeit == 0 ? -1 : (android.os.SystemClock.elapsedRealtime() - zeit) / 1000;
        boolean alt = alter < 0 || alter > 30;
        int f = alt ? G : new int[]{GR, PV, RO, G}[d.ampel()];
        box(c, 36, 100, 714, 254, f);
        t(c, alt ? "Keine Verbindung" : d.titel(), 70, 174, 54, BG, true, Paint.Align.LEFT, 610);
        t(c, alt ? (fehler.isEmpty() ? "Warte auf den Wechselrichter" : fehler) : d.text(), 70, 224, 30, BG, false, Paint.Align.LEFT, 610);
        if (d != null) {
            boolean laedt = d.akku < -50, entl = d.akku > 50, ein = d.netz < -50, bez = d.netz > 50;
            float y = 820, o = 416;
            pfeil(c, 375, o + 94, 375, y - 111, PV, d.pv > 50);
            if (laedt) pfeil(c, 320, o + 78, 178, y - 97, GR, true); else pfeil(c, 220, y, 268, y, GR, entl);
            if (ein) pfeil(c, 430, o + 78, 572, y - 97, BL, true); else pfeil(c, 530, y, 482, y, RO, bez);
            kreis(c, 375, o, PV, "PV", Daten.watt(d.pv), "");
            kreis(c, 375, y, T, "Haus", Daten.watt(d.last), "");
            kreis(c, 126, y, GR, Double.isNaN(d.soc) ? "Akku" : "Akku " + Math.round(d.soc) + " %", Daten.watt(d.akku), laedt ? "lädt" : entl ? "entlädt" : "ruht");
            kreis(c, 624, y, bez ? RO : BL, "Netz", Daten.watt(d.netz), ein ? "Einspeisung" : bez ? "Bezug" : "");
            if (alt) { p.setStyle(Paint.Style.FILL); p.setColor(0xB00F1418); c.drawRect(0, 270, 750, 1040, p); }
            kachel(c, 0, "Autarkie jetzt", Double.isNaN(d.autarkie) ? "–" : Math.round(d.autarkie) + " %");
        }
        if (tag != null) { kachel(c, 1, "PV heute", Daten.kwh(tag.pvWh)); kachel(c, 2, "Bezug heute", Daten.kwh(tag.bezug())); }
        t(c, alter < 0 ? "Gen24 " + ip : "Gen24 " + ip + " · vor " + alter + " s", 36, 1270, 22, G, false, Paint.Align.LEFT, 400);
        box(c, 464, 1214, 714, 1310, K);
        t(c, "Einstellungen", 589, 1272, 28, T, false, Paint.Align.CENTER, 220);
        if (dunkel) c.drawColor(0xD0000000);
    }
}
