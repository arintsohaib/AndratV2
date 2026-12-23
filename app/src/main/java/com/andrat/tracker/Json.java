package com.andrat.tracker;

/** Minimal JSON string escaper / number extraction — no external deps. */
public final class Json {
    private Json() {}

    public static String esc(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                case '\b': b.append("\\b"); break;
                case '\f': b.append("\\f"); break;
                default:
                    if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch));
                    else b.append(ch);
            }
        }
        return b.toString();
    }

    public static String q(String s) { return "\"" + esc(s) + "\""; }

    /** Extract a top-level string value, or null. Handles escaped quotes. */
    public static String getString(String json, String key) {
        if (json == null) return null;
        String pat = "\"" + key + "\"";
        int i = json.indexOf(pat);
        if (i < 0) return null;
        int colon = json.indexOf(':', i + pat.length());
        if (colon < 0) return null;
        int j = colon + 1;
        while (j < json.length() && Character.isWhitespace(json.charAt(j))) j++;
        if (j >= json.length()) return null;
        if (json.charAt(j) == '"') {
            StringBuilder b = new StringBuilder();
            for (int k = j + 1; k < json.length(); k++) {
                char ch = json.charAt(k);
                if (ch == '\\' && k + 1 < json.length()) { b.append(json.charAt(++k)); continue; }
                if (ch == '"') return b.toString();
                b.append(ch);
            }
            return b.toString();
        }
        int end = j;
        while (end < json.length() && ",}] \t\r\n".indexOf(json.charAt(end)) < 0) end++;
        return json.substring(j, end);
    }

    /** All occurrences of a simple key's string value (for command lists). */
    public static java.util.List<String> getAllStrings(String json, String key) {
        java.util.List<String> out = new java.util.ArrayList<>();
        String pat = "\"" + key + "\"";
        int from = 0;
        while (true) {
            int i = json.indexOf(pat, from);
            if (i < 0) break;
            int colon = json.indexOf(':', i + pat.length());
            if (colon < 0) break;
            int j = colon + 1;
            while (j < json.length() && Character.isWhitespace(json.charAt(j))) j++;
            if (j < json.length() && json.charAt(j) == '"') {
                StringBuilder b = new StringBuilder();
                int k = j + 1;
                while (k < json.length()) {
                    char ch = json.charAt(k);
                    if (ch == '\\' && k + 1 < json.length()) { b.append(json.charAt(++k)); k++; continue; }
                    if (ch == '"') break;
                    b.append(ch); k++;
                }
                out.add(b.toString());
                from = k + 1;
            } else from = colon + 1;
        }
        return out;
    }
}
