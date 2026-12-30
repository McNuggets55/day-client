package client.day.core;

import java.util.ArrayDeque;

/** Counts events in the last second. Used for CPS and FPS. */
public final class RateCounter {
    private final ArrayDeque<Long> times = new ArrayDeque<>();

    public void add(long nowMillis) {
        prune(nowMillis);
        times.addLast(nowMillis);
    }

    public int get(long nowMillis) {
        prune(nowMillis);
        return times.size();
    }

    private void prune(long nowMillis) {
        while (!times.isEmpty() && nowMillis - times.peekFirst() >= 1000) {
            times.removeFirst();
        }
    }
}
