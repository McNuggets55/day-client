package client.day.core;

/** Positions are stored as a fraction of free space, so widgets stay on screen at any resolution. */
public final class Layout {
    private Layout() {}

    public static int toPixel(double fraction, int screen, int size) {
        int free = Math.max(0, screen - size);
        return (int) Math.round(clamp(fraction) * free);
    }

    public static double toFraction(int pixel, int screen, int size) {
        int free = screen - size;
        return free <= 0 ? 0 : clamp((double) pixel / free);
    }

    public static double clamp(double v) {
        return Double.isNaN(v) ? 0 : Math.max(0, Math.min(1, v));
    }
}
