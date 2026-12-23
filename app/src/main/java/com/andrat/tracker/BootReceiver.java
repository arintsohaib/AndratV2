package com.andrat.tracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                || "android.intent.action.QUICKBOOT_POWERON".equals(intent.getAction())
                || Watchdog.ACTION.equals(intent.getAction())) {
            TrackerService.start(ctx);
            Watchdog.schedule(ctx);
        }
    }
}
