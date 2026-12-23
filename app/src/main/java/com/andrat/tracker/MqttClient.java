package com.andrat.tracker;

import android.content.Context;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Minimal MQTT 3.1.1 client: CONNECT, SUBSCRIBE, PUBLISH (QoS 0), PINGREQ.
 *  Commands arrive instantly on topic andrat/<deviceId>/commands instead of polling. */
public class MqttClient {
    public interface Listener {
        void onMessage(String topic, String payload);
    }

    private final String host; private final int port;
    private final Listener listener;
    private volatile boolean running;
    private OutputStream out;

    public MqttClient(String host, int port, Listener listener) {
        this.host = host; this.port = port; this.listener = listener;
    }

    public static String host(Context c) { return Config.prefs(c).getString("mqtt_host", ""); }
    public static int port(Context c) { return Config.prefs(c).getInt("mqtt_port", 1883); }

    public void start() {
        running = true;
        android.util.Log.i("AndratMQTT", "starting client host=" + host + " port=" + port);
        new Thread(() -> {
            while (running) {
                try {
                    Socket sock = new Socket(host, port);
                    out = sock.getOutputStream();
                    in = sock.getInputStream();
                    connect("andrat-" + java.util.UUID.randomUUID());
                    android.util.Log.i("AndratMQTT", "connected to " + host + ":" + port);
                    subscribe("andrat/#"); // filtered by device id in the listener
                    android.util.Log.i("AndratMQTT", "subscribed andrat/#");
                    long lastPing = System.currentTimeMillis();
                    while (running) {
                        if (in.available() == 0 && System.currentTimeMillis() - lastPing > 20_000) {
                            ping(); lastPing = System.currentTimeMillis();
                        }
                        if (in.available() > 0) handle(in);
                        Thread.sleep(100);
                    }
                    sock.close();
                } catch (Exception e) {
                    android.util.Log.w("AndratMQTT", "connect failed", e);
                    try { Thread.sleep(5000); } catch (InterruptedException ie) { break; }
                }
            }
        }).start();
    }

    public void publish(String topic, String payload) {
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            writeString(b, topic);
            b.write(payload.getBytes(StandardCharsets.UTF_8));
            packet(0x30, b.toByteArray());
        } catch (Exception ignored) {}
    }

    // ---- protocol ----
    private void connect(String clientId) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        writeString(b, "MQTT");
        b.write(4); b.write(2); // level 4, clean session
        writeUint16(b, 30_000);
        writeString(b, clientId);
        packet(0x10, b.toByteArray());
        // read CONNACK
        int type = readByte(); readRemainingLength();
        readByte(); readByte();
    }

    private void subscribe(String topic) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        writeUint16(b, 1); // packet id
        writeString(b, topic);
        b.write(0); // QoS 0
        packet(0x82, b.toByteArray());
    }

    private void ping() throws IOException { packet(0xC0, new byte[0]); }

    private void handle(InputStream in) throws IOException {
        int first = readByte();
        int remaining = readRemainingLength();
        byte[] payload = in.readNBytes(remaining);
        int type = first & 0xF0;
        if (type == 0x30 && listener != null) { // PUBLISH
            android.util.Log.i("AndratMQTT", "PUBLISH received, bytes=" + payload.length);
            int pos = 0, len = ((payload[pos] & 0xFF) << 8) | (payload[pos + 1] & 0xFF); pos += 2;
            String topic = new String(payload, pos, len, StandardCharsets.UTF_8); pos += len;
            listener.onMessage(topic, new String(payload, pos, payload.length - pos, StandardCharsets.UTF_8));
        }
    }

    private void packet(int header, byte[] payload) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(header);
        int rem = payload.length;
        do { int digit = rem % 128; rem /= 128; if (rem > 0) digit |= 0x80; b.write(digit); } while (rem > 0);
        b.write(payload);
        out.write(b.toByteArray()); out.flush();
    }

    private int readByte() throws IOException { return in.read(); }
    private InputStream in;
    private int readRemainingLength() throws IOException {
        int mult = 1, value = 0;
        while (true) { int digit = in.read(); value += (digit & 127) * mult; if ((digit & 128) == 0) break; mult *= 128; }
        return value;
    }
    private static void writeString(ByteArrayOutputStream b, String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        writeUint16(b, bytes.length); b.write(bytes, 0, bytes.length);
    }
    private static void writeUint16(ByteArrayOutputStream b, int v) { b.write((v >> 8) & 0xFF); b.write(v & 0xFF); }
}
