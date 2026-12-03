package local.gen24panel;
import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
/** Zeichenflaeche 750 breit, hoehe() hoch (Standard 1334), ins Display eingepasst und gegen Einbrennen leicht verschoben. */
abstract class Flaeche extends View {
    static final int BG = 0xFF0F1418, K = 0xFF1A2229, T = 0xFFEEF2F5, G = 0xFF8FA0AD, O = 0xFF2B363F, PV = 0xFFF4B731, GR = 0xFF4CC38A, RO = 0xFFEF6B5A, BL = 0xFF5AA9F0;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    boolean dunkel; private int dx, dy;
    Flaeche(Context c) { super(c); setBackgroundColor(BG); }
    void t(Canvas c, String s, float x, float y, float gr, int f, boolean fett, Paint.Align a, float max) {
        p.setStyle(Paint.Style.FILL); p.setColor(f); p.setTextAlign(a); p.setTextSize(gr);
        p.setTypeface(fett ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        float b = p.measureText(s); if (b > max) p.setTextSize(gr * max / b);
        c.drawText(s, x, y, p);
    }
    void box(Canvas c, float l, float o, float r, float u, int f) { p.setStyle(Paint.Style.FILL); p.setColor(f); c.drawRoundRect(l, o, r, u, 26, 26, p); }
    void knopf(Canvas c, float l, float r, String s) { box(c, l, 1214, r, 1310, K); t(c, s, (l + r) / 2, 1272, 28, T, false, Paint.Align.CENTER, r - l - 20); }
    float hoehe() { return 1334; }
    abstract void male(Canvas c);
    abstract void tipp(float x, float y);
    @Override protected void onDraw(Canvas c) {
        float H = hoehe(), m = Math.min(getWidth() / 750f, getHeight() / H);
        c.save(); c.translate((getWidth() - 750 * m) / 2, (getHeight() - H * m) / 2); c.scale(m, m);
        int[] vs = Nacht.versatz(android.os.SystemClock.elapsedRealtime()); dx = vs[0]; dy = vs[1]; c.translate(dx, dy);
        male(c); c.restore();
        if (dunkel) c.drawColor(0xD0000000);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP && e.getEventTime() - e.getDownTime() < 400) {
            float H = hoehe(), m = Math.min(getWidth() / 750f, getHeight() / H);
            tipp((e.getX() - (getWidth() - 750 * m) / 2) / m - dx, (e.getY() - (getHeight() - H * m) / 2) / m - dy);
        }
        return super.onTouchEvent(e);
    }
}
