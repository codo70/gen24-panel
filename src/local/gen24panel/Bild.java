package local.gen24panel;
import android.content.Context;
import android.graphics.*;
/** Live-Anzeige, hoch (z. B. NSPanel Pro 120) oder gedrungen (quadratisch, quer, z. B. NSPanel Pro 86). */
final class Bild extends Flaeche {
    Daten d; Summe tag; long zeit; String fehler = "", ip = "", hinweis = "", version = ""; Lasten lasten; int[] zeige = {}; String[] namen = {"", "", "", ""}; java.util.function.IntConsumer last;
    Bild(Context c) { super(c); }
    /** Gedrungene Flaeche, sobald das Display weniger als 1,5-mal so hoch wie breit ist. */
    @Override float hoehe() { return getHeight() < getWidth() * 1.5f ? 950 : 1334; }
    // Lage der Bereiche (y), je nach Form gesetzt in male()
    private float kopf, boxU, titelY, titelGr, textY, textGr, o, y, lastO, kachO, fuss;
    private void lage(boolean hoch) {
        if (hoch) { kopf = 66; boxU = 254; titelY = 174; titelGr = 54; textY = 224; textGr = 30; o = 430; y = 905; lastO = 1048; kachO = 1172; fuss = 1318; }
        else { kopf = 56; boxU = 196; titelY = 148; titelGr = 46; textY = 182; textGr = 26; o = 300; y = 568; lastO = 676; kachO = 794; fuss = 940; }
    }
    @Override void tipp(float x, float y) {
        if (lasten != null && zeige.length > 0 && y >= lastO && y <= lastO + 108 && x >= 36 && x < 714) { int i = zeige.length == 1 ? 0 : (x < 375 ? 0 : 1) + (zeige.length > 2 && y >= lastO + 53 ? 2 : 0); if (last != null && i < zeige.length) last.accept(zeige[i]); return; }
    }
    private void pfeil(Canvas c, float x1, float y1, float x2, float y2, int f, boolean an) {
        float L = (float) Math.hypot(x2 - x1, y2 - y1), u = (x2 - x1) / L, v = (y2 - y1) / L;
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(an ? 9 : 5); p.setColor(an ? f : O);
        c.drawLine(x1, y1, x2, y2, p);
        if (!an) return;
        Path w = new Path(); w.moveTo(x2 + u * 16, y2 + v * 16); w.lineTo(x2 - u * 18 - v * 20, y2 - v * 18 + u * 20); w.lineTo(x2 - u * 18 + v * 20, y2 - v * 18 - u * 20); w.close();
        p.setStyle(Paint.Style.FILL); c.drawPath(w, p);
    }
    /** Pfeil von Kreis a nach Kreis b, an den Raendern gekuerzt. */
    private void fluss(Canvas c, float ax, float ay, float bx, float by, int f, boolean an) {
        float L = (float) Math.hypot(bx - ax, by - ay), u = (bx - ax) / L, v = (by - ay) / L;
        pfeil(c, ax + u * 104, ay + v * 104, bx - u * 121, by - v * 121, f, an);
    }
    private void kreis(Canvas c, float x, float y, int f, String n, String w, String s) {
        p.setStyle(Paint.Style.FILL); p.setColor(K); c.drawCircle(x, y, 92, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8); p.setColor(f); c.drawCircle(x, y, 92, p);
        t(c, n, x, y - 32, 24, G, false, Paint.Align.CENTER, 140);
        t(c, w, x, y + 17, 37, T, true, Paint.Align.CENTER, 158);
        t(c, s, x, y + 52, 22, T, false, Paint.Align.CENTER, 122);
    }
    private void kachel(Canvas c, int i, String n, String w) {
        float l = 36 + i * 232; box(c, l, kachO, l + 214, kachO + 116, K);
        t(c, n, l + 20, kachO + 44, 24, G, false, Paint.Align.LEFT, 176); t(c, w, l + 20, kachO + 90, 36, T, true, Paint.Align.LEFT, 176);
    }
    @Override void male(Canvas c) {
        lage(hoehe() > 1000);
        t(c, "Photovoltaik", 36, kopf, 28, G, false, Paint.Align.LEFT, 400);
        t(c, new java.text.SimpleDateFormat("HH:mm", java.util.Locale.GERMANY).format(new java.util.Date()), 714, kopf, 28, G, false, Paint.Align.RIGHT, 200);
        long alter = zeit == 0 ? -1 : (android.os.SystemClock.elapsedRealtime() - zeit) / 1000;
        boolean alt = alter < 0 || alter > 30;
        int f = alt ? G : new int[]{GR, PV, RO, G}[d.ampel()];
        box(c, 36, kopf + 34, 714, boxU, f);
        t(c, alt ? "Keine Verbindung" : d.titel(), 70, titelY, titelGr, BG, true, Paint.Align.LEFT, 610);
        t(c, alt ? (fehler.isEmpty() ? ip.isEmpty() ? "Lange drücken: Einstellungen" : "Warte auf den Wechselrichter" : fehler) : d.text(), 70, textY, textGr, BG, false, Paint.Align.LEFT, 610);
        if (d != null) {
            boolean laedt = d.akku < -50, entl = d.akku > 50, ein = d.netz < -50, bez = d.netz > 50;
            fluss(c, 375, o, 375, y, PV, d.pv > 50);
            if (laedt) fluss(c, 375, o, 130, y, GR, true); else fluss(c, 130, y, 375, y, GR, entl);
            if (ein) fluss(c, 375, o, 620, y, BL, true); else fluss(c, 620, y, 375, y, RO, bez);
            kreis(c, 375, o, PV, "PV", Daten.watt(d.pv), "");
            kreis(c, 375, y, T, "Haus", Daten.watt(d.last), "");
            kreis(c, 130, y, GR, Double.isNaN(d.soc) ? "Akku" : "Akku " + Math.round(d.soc) + " %", Daten.watt(d.akku), laedt ? "lädt" : entl ? "entlädt" : "ruht");
            kreis(c, 620, y, bez ? RO : BL, "Netz", Daten.watt(d.netz), ein ? "Einspeisung" : bez ? "Bezug" : "");
            if (lasten != null) for (int i = 0; i < zeige.length; i++) {
                int n = zeige[i], sp = zeige.length == 1 ? 1 : 2; boolean an = lasten.ein[n], eng = zeige.length > 2;
                float b = (678f - 14 * (sp - 1)) / sp, l = 36 + i % sp * (b + 14), ob = eng ? lastO + i / 2 * 56 : lastO + 4, h = eng ? 50 : 100;
                String s = namen[n].isEmpty() ? "Last " + (n + 1) : namen[n];
                box(c, l, ob, l + b, ob + h, an ? 0xFF1E4A38 : K);
                p.setStyle(Paint.Style.FILL); p.setColor(an ? GR : O); c.drawCircle(l + 30, ob + h / 2, eng ? 11 : 14, p);
                if (eng) { t(c, s, l + 54, ob + 34, 24, T, true, Paint.Align.LEFT, b - 180); t(c, an ? "aktiv" : "nicht aktiv", l + b - 14, ob + 33, 20, an ? GR : G, false, Paint.Align.RIGHT, 110); }
                else { t(c, s, l + 60, ob + 43, 28, T, true, Paint.Align.LEFT, b - 80); t(c, an ? "aktiv" : "nicht aktiv", l + 60, ob + 78, 24, an ? GR : G, false, Paint.Align.LEFT, b - 80); }
            }
            if (alt) { p.setStyle(Paint.Style.FILL); p.setColor(0xB00F1418); c.drawRect(0, boxU + 16, 750, kachO - 8, p); }
            kachel(c, 0, "Autarkie jetzt", Double.isNaN(d.autarkie) ? "–" : Math.round(d.autarkie) + " %");
        }
        if (tag != null) { kachel(c, 1, "PV heute", Daten.kwh(tag.pv)); kachel(c, 2, "Bezug heute", Daten.kwh(tag.bezug)); }
        String st = !hinweis.isEmpty() ? hinweis : alter < 0 ? "Gen24 " + ip : "Gen24 " + ip + " · vor " + alter + " s";
        t(c, st + " · Version " + version, 36, fuss, 19, G, false, Paint.Align.LEFT, 380);
        t(c, "Weihnachtsedition für Andrea und Andi 2026", 714, fuss, 19, G, false, Paint.Align.RIGHT, 290);
    }
}
