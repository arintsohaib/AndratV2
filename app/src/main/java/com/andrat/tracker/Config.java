package com.andrat.tracker;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.UUID;

public final class Config {
    public static final String PREFS = "andrat";
    public static final String DEFAULT_SERVER = "http://10.0.2.2:8765";
    public static final int DEFAULT_POLL_MS = 15000;

    private Config() {}

    public static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String deviceId(Context c) {
        SharedPreferences p = prefs(c);
        String id = p.getString("device_id", null);
        if (id == null) {
            id = UUID.randomUUID().toString();
            p.edit().putString("device_id", id).apply();
        }
        return id;
    }

    public static String serverUrl(Context c) {
        String u = prefs(c).getString("server_url", DEFAULT_SERVER);
        if (u == null || u.trim().isEmpty()) return DEFAULT_SERVER;
        return u.trim().replaceAll("/+$", "");
    }

    public static int pollMs(Context c) {
        return Math.max(5000, prefs(c).getInt("poll_ms", DEFAULT_POLL_MS));
    }
}
