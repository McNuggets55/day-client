package client.day.core;

/** Counts hits in a row. Taking damage, or three seconds without a hit, ends the combo. */
public final class ComboTracker {
    private static final long TIMEOUT_MILLIS = 3000;
    private int combo;
    private long lastHit;

    public void hit(long now) {
        combo = get(now) + 1;
        lastHit = now;
    }

    public void hurt() {
        combo = 0;
    }

    public int get(long now) {
        return now - lastHit >= TIMEOUT_MILLIS ? 0 : combo;
    }
}
