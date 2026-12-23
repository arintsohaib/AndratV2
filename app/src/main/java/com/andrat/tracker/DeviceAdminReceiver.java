package com.andrat.tracker;

import android.content.Context;
import android.content.Intent;

public class DeviceAdminReceiver extends android.app.admin.DeviceAdminReceiver {
    @Override public void onEnabled(Context ctx, Intent intent) { super.onEnabled(ctx, intent); }
    @Override public void onDisabled(Context ctx, Intent intent) { super.onDisabled(ctx, intent); }
}
