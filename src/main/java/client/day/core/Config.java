package client.day.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Properties;

public final class Config {
    private static final class State {
        boolean enabled;
        double x;
        double y;
    }

    private final EnumMap<Module, State> states = new EnumMap<>(Module.class);

    /** ARGB accent colors the player can pick from. */
    public static final int[] ACCENTS = {0xFFFFC857, 0xFF55C7F5, 0xFF6EE7A0, 0xFFFF6B8B, 0xFFB794F6};

    private int accent;
    private boolean menus;

    public Config() {
        reset();
    }

    public int accent() { return ACCENTS[accent]; }
    public int accentIndex() { return accent; }
    public void setAccent(int index) { accent = Math.max(0, Math.min(ACCENTS.length - 1, index)); }
    /** Whether Day Client replaces the title and pause menus. */
    public boolean menus() { return menus; }
    public void setMenus(boolean on) { menus = on; }

    public void reset() {
        accent = 0;
        menus = true;
        for (Module m : Module.values()) {
            State s = new State();
            s.enabled = m.defaultEnabled;
            s.x = m.defaultX;
            s.y = m.defaultY;
            states.put(m, s);
        }
    }

    public boolean enabled(Module m) { return states.get(m).enabled; }
    public double x(Module m) { return states.get(m).x; }
    public double y(Module m) { return states.get(m).y; }
    public void toggle(Module m) { states.get(m).enabled ^= true; }

    public void move(Module m, double x, double y) {
        states.get(m).x = Layout.clamp(x);
        states.get(m).y = Layout.clamp(y);
    }

    /** A missing or damaged file leaves the defaults in place. */
    public void load(Path file) {
        reset();
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException | IllegalArgumentException e) {
            return;
        }
        setAccent((int) Math.round(integer(p.getProperty("ui.accent"), 0)));
        menus = !"false".equals(p.getProperty("ui.menus"));
        for (Module m : Module.values()) {
            State s = states.get(m);
            String on = p.getProperty(m.name() + ".enabled");
            if ("true".equals(on) || "false".equals(on)) s.enabled = on.equals("true");
            s.x = number(p.getProperty(m.name() + ".x"), s.x);
            s.y = number(p.getProperty(m.name() + ".y"), s.y);
        }
    }

    public void save(Path file) throws IOException {
        Properties p = new Properties();
        for (Module m : Module.values()) {
            p.setProperty(m.name() + ".enabled", Boolean.toString(enabled(m)));
            p.setProperty(m.name() + ".x", Double.toString(x(m)));
            p.setProperty(m.name() + ".y", Double.toString(y(m)));
        }
        p.setProperty("ui.accent", Integer.toString(accent));
        p.setProperty("ui.menus", Boolean.toString(menus));
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            p.store(w, "Day Client");
        }
    }

    private static int integer(String text, int fallback) {
        if (text == null) return fallback;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double number(String text, double fallback) {
        if (text == null) return fallback;
        try {
            double v = Double.parseDouble(text);
            return Double.isFinite(v) ? Layout.clamp(v) : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
