package exam;

public final class Html {
    /** Escapes text before it goes into a page, which blocks script injection (XSS). */
    public static String h(Object value) {
        if (value == null) return "";
        return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** 8.0 is shown as 8, and 7.75 stays 7.75. */
    public static String n(double value) {
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** Date and time for pages, for example "14 Dec 2026, 10:30". Empty when the value is missing. */
    public static String date(Object millis) {
        if (millis == null) return "";
        return java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm")
                .format(java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(((Number) millis).longValue()),
                        java.time.ZoneId.systemDefault()));
    }

    /** Time taken like "7 min 05 s". */
    public static String span(long ms) {
        long s = Math.max(0, ms / 1000);
        return (s / 60) + " min " + String.format("%02d", s % 60) + " s";
    }
}
