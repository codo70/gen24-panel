package local.gen24panel;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;
/** Tag, Woche, Monat oder Jahr um einen Bezugstag. */
final class Zeitraum {
    int art; LocalDate d;
    Zeitraum(int art, LocalDate d) { this.art = art; this.d = d; }
    LocalDate von() { return art == 0 ? d : art == 1 ? d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) : art == 2 ? d.withDayOfMonth(1) : d.withDayOfYear(1); }
    LocalDate bis() { LocalDate v = von(); return art == 0 ? v : art == 1 ? v.plusDays(6) : art == 2 ? v.plusMonths(1).minusDays(1) : v.plusYears(1).minusDays(1); }
    void schritt(int s, LocalDate heute) {
        LocalDate x = von(); x = art == 0 ? x.plusDays(s) : art == 1 ? x.plusWeeks(s) : art == 2 ? x.plusMonths(s) : x.plusYears(s);
        if (!x.isAfter(heute)) d = x;
    }
    int balken() { return art == 1 ? 7 : art == 2 ? d.lengthOfMonth() : 12; }
    LocalDate[] balken(int i) { if (art == 3) { LocalDate a = von().plusMonths(i); return new LocalDate[]{a, a.plusMonths(1).minusDays(1)}; } LocalDate a = von().plusDays(i); return new LocalDate[]{a, a}; }
    String unten(int i) { return art == 1 ? new String[]{"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"}[i] : art == 2 ? (i % 5 == 4 || i == 0 ? "" + (i + 1) : "") : "JFMAMJJASOND".substring(i, i + 1); }
    private static String f(LocalDate x, String m) { return x.format(DateTimeFormatter.ofPattern(m, Locale.GERMANY)); }
    String titel() { return art == 0 ? f(d, "EEE d. MMMM yyyy") : art == 1 ? f(von(), "d. MMM") + " bis " + f(bis(), "d. MMM yyyy") : art == 2 ? f(d, "MMMM yyyy") : f(d, "yyyy"); }
    String name(int i) { LocalDate a = balken(i)[0]; return art == 3 ? f(a, "MMMM") : f(a, "EEE d. MMM"); }
    /** Runde Obergrenze der Achse, durch 4 teilbar. */
    static double grenze(double max) { for (double z = 0.4; ; z *= 10) for (double k : new double[]{1, 2, 3, 5}) if (max <= z * k) return z * k; }
}
