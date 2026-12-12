package de.banchecker;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BanParser {
    private static final Pattern UNIT = Pattern.compile(
        "(?i)(\\d+)\\s*(days?|d|tage?|tagen|hours?|hrs?|h|stunden?|minutes?|mins?|m|minuten|seconds?|secs?|s|sekunden?)"
    );

    private BanParser() {}

    // Returns expiry epoch millis, -1 for an explicitly permanent ban,
    // or null when the text does not contain a reliably readable ban duration.
    public static Long parse(String raw) {
        if (raw == null) return null;
        String text = raw.toLowerCase(Locale.ROOT);
        boolean ban = text.contains("banned") || text.contains("banished")
            || text.contains("gebannt") || text.contains("bann")
            || text.contains("suspended");
        if (!ban) return null;

        if (text.contains("permanent") || text.contains("forever")
            || text.contains("unbefristet") || text.contains("永久")) return -1L;

        long totalSeconds = 0L;
        Matcher matcher = UNIT.matcher(text);
        boolean found = false;
        while (matcher.find()) {
            found = true;
            long amount = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2).toLowerCase(Locale.ROOT);
            if (unit.startsWith("d") || unit.startsWith("tag")) totalSeconds += amount * 86400L;
            else if (unit.startsWith("h") || unit.startsWith("stund")) totalSeconds += amount * 3600L;
            else if (unit.startsWith("m") || unit.startsWith("minut")) totalSeconds += amount * 60L;
            else totalSeconds += amount;
        }
        if (!found || totalSeconds <= 0L) return null;
        return System.currentTimeMillis() + totalSeconds * 1000L;
    }
}
