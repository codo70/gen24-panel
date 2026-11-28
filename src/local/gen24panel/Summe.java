package local.gen24panel;
import java.util.Locale;
/** Tagessummen in Wh. */
final class Summe {
    double pv, last, bezug, ein, laden;
    void plus(Summe s) { pv += s.pv; last += s.last; bezug += s.bezug; ein += s.ein; laden += s.laden; }
    double autarkie() { return last < 1 ? Double.NaN : Math.max(0, Math.min(100, 100 * (1 - bezug / last))); }
    String zeile(String tag) { return String.format(Locale.US, "%s;%.1f;%.1f;%.1f;%.1f;%.1f", tag, pv, last, bezug, ein, laden); }
    static Summe lies(String[] f) {
        Summe s = new Summe(); s.pv = Double.parseDouble(f[1]); s.last = Double.parseDouble(f[2]); s.bezug = Double.parseDouble(f[3]); s.ein = Double.parseDouble(f[4]); s.laden = Double.parseDouble(f[5]);
        return s;
    }
}
