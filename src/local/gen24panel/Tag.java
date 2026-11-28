package local.gen24panel;
/** Tageswerte: PV aus der Leistung summiert, Bezug als Differenz des Zaehlers. */
final class Tag {
    String datum = ""; double pvWh = 0, start = Double.NaN, stand = Double.NaN; long letzte = 0;
    void leistung(String heute, double pv, long ms) {
        wechsel(heute);
        long dt = ms - letzte;
        if (letzte > 0 && dt > 0 && dt <= 60000) pvWh += Math.max(0, pv) * dt / 3.6e6; // Luecken nicht hochrechnen
        letzte = ms;
    }
    void zaehler(String heute, double wh) {
        if (Double.isNaN(wh)) return;
        wechsel(heute);
        if (Double.isNaN(start) || wh < start) start = wh;
        stand = wh;
    }
    private void wechsel(String heute) {
        if (heute.equals(datum)) return;
        pvWh = 0; start = Double.NaN; stand = Double.NaN; datum = heute;
    }
    double bezug() { return Double.isNaN(start) ? Double.NaN : stand - start; }
}
