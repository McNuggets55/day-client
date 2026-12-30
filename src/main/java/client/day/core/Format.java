package client.day.core;

public final class Format {
    private Format() {}

    /** Game ticks (20 per second) to m:ss. */
    public static String ticks(int ticks) {
        int seconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /** Green when healthy, yellow when worn, red when nearly broken (ARGB). */
    public static int durabilityColor(int remaining, int max) {
        double left = max <= 0 ? 1 : (double) remaining / max;
        if (left > 0.5) return 0xFF6EE7A0;
        if (left > 0.2) return 0xFFFFD166;
        return 0xFFFF6B6B;
    }
}
