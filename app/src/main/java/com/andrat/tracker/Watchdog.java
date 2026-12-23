package com.andrat.tracker;

import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

/** Re-launches TrackerService every 5 minutes if it was killed. */
public final class Watchdog {
    public static final String ACTION = "com.andrat.tracker.WATCHDOG";
    private Watchdog() {}

    public static void schedule(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(ctx, BootReceiver.class).setAction(ACTION);
        android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(
            ctx, 42, i, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
        am.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + 60_000L, 5 * 60_000L, pi);
    }
}
