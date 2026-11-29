package local.gen24panel;
import android.content.Context;
import android.graphics.*;
/** Live-Anzeige. */
final class Bild extends Flaeche {
    Daten d; Summe tag; long zeit; String fehler = "", ip = "", hinweis = "", version = ""; Runnable einstellungen, verlauf; Lasten lasten; int[] zeige = {}; String[] namen = {"", "", "", ""}; java.util.function.IntConsumer last;
    Bild(Context c) { super(c); }
    @Override void tipp(float x, float y) {
        if (lasten != null && zeige.length > 0 && y >= 936 && y <= 1044 && x >= 36 && x < 714) { int i = zeige.length == 1 ? 0 : (x < 375 ? 0 : 1) + (zeige.length > 2 && y >= 989 ? 2 : 0); if (last != null && i < zeige.length) last.accept(zeige[i]); return; }
        if (y < 1200) return;
        if (x >= 384 && einstellungen != null) einstellungen.run(); else if (x <= 366 && verlauf != null) verlauf.run();
    }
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
    @Override void male(Canvas c) {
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
            if (lasten != null) for (int i = 0; i < zeige.length; i++) {
                int n = zeige[i], sp = zeige.length == 1 ? 1 : 2; boolean an = lasten.ein[n], eng = zeige.length > 2;
                float b = (678f - 14 * (sp - 1)) / sp, l = 36 + i % sp * (b + 14), ob = eng ? 936 + i / 2 * 56 : 940, h = eng ? 50 : 100;
                String s = namen[n].isEmpty() ? "Last " + (n + 1) : namen[n];
                box(c, l, ob, l + b, ob + h, an ? 0xFF1E4A38 : K);
                p.setStyle(Paint.Style.FILL); p.setColor(an ? GR : O); c.drawCircle(l + 30, ob + h / 2, eng ? 11 : 14, p);
                if (eng) { t(c, s, l + 54, ob + 34, 24, T, true, Paint.Align.LEFT, b - 180); t(c, an ? "aktiv" : "nicht aktiv", l + b - 14, ob + 33, 20, an ? GR : G, false, Paint.Align.RIGHT, 110); }
                else { t(c, s, l + 60, ob + 43, 28, T, true, Paint.Align.LEFT, b - 80); t(c, an ? "aktiv" : "nicht aktiv", l + 60, ob + 78, 24, an ? GR : G, false, Paint.Align.LEFT, b - 80); }
            }
            if (alt) { p.setStyle(Paint.Style.FILL); p.setColor(0xB00F1418); c.drawRect(0, 270, 750, 1040, p); }
            kachel(c, 0, "Autarkie jetzt", Double.isNaN(d.autarkie) ? "–" : Math.round(d.autarkie) + " %");
        }
        if (tag != null) { kachel(c, 1, "PV heute", Daten.kwh(tag.pv)); kachel(c, 2, "Bezug heute", Daten.kwh(tag.bezug)); }
        String st = !hinweis.isEmpty() ? hinweis : alter < 0 ? "Gen24 " + ip : "Gen24 " + ip + " · vor " + alter + " s";
        t(c, st, 36, 1202, 19, G, false, Paint.Align.LEFT, 540);
        t(c, "Version " + version, 714, 1202, 19, G, false, Paint.Align.RIGHT, 130);
        knopf(c, 36, 366, "Verlauf"); knopf(c, 384, 714, "Einstellungen");
    }
}
