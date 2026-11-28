package local.gen24panel;
import org.json.JSONException;
import org.json.JSONObject;
/** Zustand der vier Lastmanagement-Regeln (interne Schnittstelle /api/status/emrs). */
final class Lasten {
    final boolean[] ein = new boolean[4]; final int[] grund = {-1, -1, -1, -1};
    private static final String[] TEXT = {"Regel nicht eingerichtet", "Leistungswert unbekannt", "Maximale Laufzeit je Tag überschritten", "Mindest-Laufzeit noch nicht abgelaufen", "Leistung unter Schwellwert", "Leistung über Schwellwert", "Soll-Laufzeit nicht erreicht"};
    static Lasten lies(String json) throws JSONException {
        JSONObject o = new JSONObject(json); Lasten l = new Lasten(); boolean da = false;
        for (int i = 0; i < 4; i++) {
            JSONObject p = o.optJSONObject("pin" + (i + 1)); if (p == null) continue;
            da = true; l.ein[i] = p.optBoolean("state", false);
            String r = p.optString("reason", ""); int k = r.lastIndexOf('_');
            try { l.grund[i] = Integer.parseInt(r.substring(k + 1)); } catch (NumberFormatException x) { l.grund[i] = -1; }
        }
        if (!da) throw new JSONException("keine Regeln");
        return l;
    }
    String text(int i) { int g = grund[i]; return g >= 0 && g < TEXT.length ? TEXT[g] : "Grund unbekannt"; }
    /** Vorschlag beim Einrichten: alles ausser nicht eingerichtet (0) und fehlend (-1). */
    boolean eingerichtet(int i) { return grund[i] > 0; }
}
