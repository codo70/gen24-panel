package local.gen24panel;
import org.json.JSONException;
import org.json.JSONObject;
/** Werte einer Solar-API-Antwort. Fehlende Zahlen sind NaN. */
final class Daten {
    double pv, netz, last, akku, soc, autarkie;

    static double zahl(JSONObject o, String k) { return o == null || o.isNull(k) ? Double.NaN : o.optDouble(k); }

    static Daten lies(String json) throws JSONException {
        JSONObject r = new JSONObject(json);
        JSONObject st = r.getJSONObject("Head").getJSONObject("Status");
        if (st.optInt("Code", -1) != 0) throw new JSONException("Solar API Code " + st.optInt("Code", -1));
        JSONObject d = r.getJSONObject("Body").getJSONObject("Data");
        JSONObject s = d.getJSONObject("Site");
        Daten x = new Daten();
        x.pv = zahl(s, "P_PV"); if (Double.isNaN(x.pv)) x.pv = 0; // nachts null
        x.netz = zahl(s, "P_Grid"); x.akku = zahl(s, "P_Akku");
        x.last = Math.abs(zahl(s, "P_Load")); x.autarkie = zahl(s, "rel_Autonomy");
        JSONObject inv = d.optJSONObject("Inverters");
        x.soc = Double.NaN;
        if (inv != null) for (java.util.Iterator<String> it = inv.keys(); it.hasNext();) {
            double v = zahl(inv.optJSONObject(it.next()), "SOC");
            if (!Double.isNaN(v)) { x.soc = v; break; }
        }
        return x;
    }

    /** Zaehlerstaende {Bezug, Einspeisung} in Wh, NaN wenn kein Zaehler am Netzanschluss da ist. */
    static double[] zaehler(String json) throws JSONException {
        JSONObject d = new JSONObject(json).getJSONObject("Body").getJSONObject("Data");
        for (java.util.Iterator<String> it = d.keys(); it.hasNext();) {
            JSONObject m = d.optJSONObject(it.next());
            if (m != null && m.optInt("Meter_Location_Current", -1) == 0) return new double[]{zahl(m, "EnergyReal_WAC_Sum_Consumed"), zahl(m, "EnergyReal_WAC_Sum_Produced")};
        }
        return new double[]{Double.NaN, Double.NaN};
    }

    /** Das erste Geraet mit Zaehler am Netz ist die Basis, egal in welchem Feld es eingetragen ist; sonst das erste. */
    static int basis(java.util.List<Daten> l) { for (int i = 0; i < l.size(); i++) if (l.get(i) != null && !Double.isNaN(l.get(i).netz)) return i; return 0; }

    /** PV weiterer Wechselrichter dazu: Haus und Autarkie neu, Netz und Akku bleiben vom Hauptgeraet. */
    void dazu(double pv2) {
        pv += pv2;
        if (Double.isNaN(netz)) return; // ohne Zaehler laesst sich der Hausverbrauch nicht rechnen
        last = Math.max(0, netz + pv + (Double.isNaN(akku) ? 0 : akku));
        autarkie = last > 0 ? Math.max(0, Math.min(100, 100 * (1 - Math.max(netz, 0) / last))) : Double.NaN;
    }

    static final int GRUEN = 0, GELB = 1, ROT = 2, GRAU = 3;
    int ampel() { return Double.isNaN(netz) ? GRAU : netz < -50 ? GRUEN : netz > 50 ? ROT : GELB; }
    String titel() {
        switch (ampel()) {
            case GRUEN: return watt(netz) + " übrig";
            case ROT: return watt(netz) + " vom Netz";
            case GELB: return akku < -50 ? "Akku wird geladen" : akku > 50 ? (pv > 50 ? "Sonne + Akku" : "Strom vom Akku") : pv > 50 ? "Strom von der Sonne" : "Kaum Verbrauch";
            default: return "Kein Zählerwert";
        }
    }
    String text() {
        switch (ampel()) {
            case GRUEN: return Math.abs(netz) >= 1500 ? "Guter Moment zum Waschen" : "Kleiner Überschuss";
            case ROT: return "Waschen besser später";
            case GELB:
                if (akku < -50) return akku <= -1500 && soc >= 50 ? "Waschen möglich, " + stand() : stand() + ", lädt mit " + watt(akku);
                return akku > 50 ? stand() + ", Waschen besser später" : "Kein Netzbezug";
            default: return "Smart Meter prüfen";
        }
    }
    private String stand() { return Double.isNaN(soc) ? "Akku" : "Akku " + Math.round(soc) + " %"; }
    static String watt(double w) {
        if (Double.isNaN(w)) return "–";
        w = Math.abs(w);
        return Math.round(w) >= 1000 ? String.format(java.util.Locale.GERMANY, "%.2f kW", w / 1000) : Math.round(w) + " W";
    }
    static String kwh(double wh) { return Double.isNaN(wh) ? "–" : String.format(java.util.Locale.GERMANY, "%.1f kWh", wh / 1000); }
}
