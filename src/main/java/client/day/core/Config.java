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

    public Config() {
        reset();
    }

    public void reset() {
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
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            p.store(w, "Day Client");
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
