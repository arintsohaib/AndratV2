package com.andrat.tracker;

import android.content.Context;
import android.util.Base64;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Blocking HTTP helpers. Always call from a background thread. */
public final class HttpClient {
    private HttpClient() {}

    public static String postJson(Context ctx, String path, String body) throws IOException {
        return request(ctx, "POST", path, body);
    }

    public static String get(Context ctx, String path) throws IOException {
        return request(ctx, "GET", path, null);
    }

    private static String request(Context ctx, String method, String path, String body) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(Config.serverUrl(ctx) + path).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        if (body != null) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = conn.getResponseCode();
        InputStream in = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        if (in == null) throw new IOException("HTTP " + code);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        } finally { conn.disconnect(); }
    }

    public static void upload(Context ctx, String kind, String name, byte[] data) throws IOException {
        String payload = "{"
            + "\"deviceId\":" + Json.q(Config.deviceId(ctx))
            + ",\"kind\":" + Json.q(kind)
            + ",\"name\":" + Json.q(name)
            + ",\"ts\":" + System.currentTimeMillis()
            + ",\"dataBase64\":" + Json.q(Base64.encodeToString(data, Base64.NO_WRAP))
            + "}";
        postJson(ctx, "/api/upload", payload);
    }
}
