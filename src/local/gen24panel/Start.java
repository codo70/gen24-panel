package local.gen24panel;
import android.app.*;
import android.content.*;
import android.os.SystemClock;
/** Oeffnet die App nach dem Hochfahren, verzoegert, damit die Panel-Oberflaeche zuerst fertig ist. */
public final class Start extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) return;
        Dienst.start(c);
        if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || !c.getSharedPreferences("e", 0).getBoolean("auto", false)) return;
        Intent a = new Intent(c, Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent p = PendingIntent.getActivity(c, 1, a, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + 25000, p);
    }
}
