package com.poultrykhata.app.util;

import java.util.Locale;

/** Small formatting and parsing helpers shared by the screens. */
public final class Fmt {
    private Fmt() {}

    public static String pct(double value) {
        return String.format(Locale.US, "%.1f%%", value);
    }

    public static String count(long value) {
        return String.format(Locale.US, "%,d", value);
    }

    /**
     * Poisha to taka with Bangladeshi grouping (lakh, crore): 6150000 -> "\u09F361,500.00",
     * 32154000 -> "\u09F33,21,540.00". 100 poisha = 1 taka.
     */
    public static String money(long poisha) {
        long abs = Math.abs(poisha);
        String sign = poisha < 0 ? "-" : "";
        return String.format(Locale.US, "%s\u09F3%s.%02d", sign, lakhGroup(abs / 100), abs % 100);
    }

    /** 1234567 -> "12,34,567": the last three digits, then groups of two. */
    private static String lakhGroup(long n) {
        String s = Long.toString(n);
        if (s.length() <= 3) return s;
        String head = s.substring(0, s.length() - 3);
        String tail = s.substring(s.length() - 3);
        StringBuilder out = new StringBuilder();
        int first = head.length() % 2;
        if (first == 1) out.append(head.charAt(0));
        for (int i = first; i < head.length(); i += 2) {
            if (out.length() > 0) out.append(',');
            out.append(head, i, i + 2);
        }
        return out + "," + tail;
    }

    public static String kg(double value) {
        return String.format(Locale.US, "%,.1f kg", value);
    }

    public static String grams(double value) {
        return String.format(Locale.US, "%,.0f g", value);
    }

    /** Removes spaces and dashes so "98765 43210" and "98765-43210" are the same phone. */
    public static String phone(String raw) {
        return raw == null ? "" : raw.replaceAll("[\\s\\-]", "");
    }

    public static boolean validPhone(String phone) {
        return phone.matches("\\+?[0-9]{10,15}");
    }

    /** Blank gives def. Not a whole number gives null. */
    public static Integer intOr(String s, int def) {
        if (s == null || s.trim().isEmpty()) return def;
        try {
            return Integer.parseInt(s.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Blank gives def. Not a number gives null. */
    public static Double doubleOr(String s, double def) {
        if (s == null || s.trim().isEmpty()) return def;
        try {
            return Double.parseDouble(s.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static long takaToPoisha(double taka) {
        return Math.round(taka * 100.0);
    }

    /** Shows a number in a text box without a pointless ".0". */
    public static String plain(double v) {
        if (v == Math.rint(v)) return String.valueOf((long) v);
        return String.valueOf(v);
    }
}
