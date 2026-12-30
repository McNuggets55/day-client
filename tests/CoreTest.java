import client.day.core.*;
import client.day.core.Module;
import java.nio.file.*;

public class CoreTest {
    static int checks;
    static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
    }

    public static void main(String[] args) throws Exception {
        RateCounter c = new RateCounter();
        c.add(0); c.add(500); c.add(999);
        check(c.get(999) == 3, "three in window");
        check(c.get(1000) == 2, "first expires at 1s");
        check(c.get(5000) == 0, "all expire");

        check(Layout.toPixel(1, 480, 60) == 420, "right edge");
        check(Layout.toPixel(0.5, 40, 60) == 0, "widget bigger than screen");
        check(Layout.toFraction(-20, 480, 60) == 0, "clamp low");
        check(Layout.toFraction(999, 480, 60) == 1, "clamp high");

        check(Format.ticks(0).equals("0:00"), "zero");
        check(Format.ticks(1210).equals("1:00"), "minute");
        check(Format.ticks(-5).equals("0:00"), "negative");

        Path dir = Files.createTempDirectory("day");
        Path f = dir.resolve("sub/c.properties");
        Config a = new Config();
        a.toggle(Module.FPS);
        a.move(Module.CPS, 0.4, 0.7);
        a.save(f);
        Config b = new Config();
        b.load(f);
        check(!b.enabled(Module.FPS) && b.x(Module.CPS) == 0.4 && b.y(Module.CPS) == 0.7, "round trip");
        Files.writeString(f, "FPS.enabled=banana\nCPS.x=NaN\nCPS.y=abc\nPING.x=50\n");
        b.load(f);
        check(b.enabled(Module.FPS), "bad boolean");
        check(b.x(Module.CPS) == Module.CPS.defaultX && b.y(Module.CPS) == Module.CPS.defaultY, "bad number");
        check(b.x(Module.PING) == 1, "out of range");
        Files.writeString(f, "x=\\uZZZZ");
        b.load(f);
        check(b.enabled(Module.FPS), "damaged file");

        a.setAccent(3);
        a.setMenus(false);
        a.save(f);
        b.load(f);
        check(b.accentIndex() == 3 && !b.menus(), "ui settings saved");
        Files.writeString(f, "ui.accent=99\n");
        b.load(f);
        check(b.accentIndex() == Config.ACCENTS.length - 1 && b.menus(), "accent clamped");
        Files.writeString(f, "ui.accent=abc\n");
        b.load(f);
        check(b.accentIndex() == 0, "bad accent");

        ComboTracker combo = new ComboTracker();
        check(combo.get(10_000) == 0, "no combo yet");
        combo.hit(10_000); combo.hit(11_000);
        check(combo.get(11_500) == 2, "two hits");
        check(combo.get(14_000) == 0, "times out");
        combo.hit(20_000);
        check(combo.get(20_000) == 1, "restarts");
        combo.hurt();
        check(combo.get(20_001) == 0, "damage resets");

        // Default widgets must not overlap, even with every one switched on. Sizes are generous GUI pixels.
        java.util.Map<Module, int[]> size = new java.util.EnumMap<>(Module.class);
        for (Module m : Module.values()) if (m.widget) size.put(m, new int[] {75, 14});
        size.put(Module.COORDS, new int[] {130, 14});
        size.put(Module.KEYSTROKES, new int[] {62, 76});
        size.put(Module.ARMOR, new int[] {48, 72});
        size.put(Module.RESOURCES, new int[] {75, 44});
        size.put(Module.EFFECTS, new int[] {100, 44});
        size.put(Module.SPRINT, new int[] {95, 14});
        size.put(Module.SNEAK, new int[] {95, 14});
        size.put(Module.ITEMS, new int[] {75, 54});
        int[][] screens = {{427,240},{480,270},{640,360},{960,540}};
        for (int[] s : screens) {
            for (var i : size.entrySet()) for (var j : size.entrySet()) {
                if (i.getKey().ordinal() >= j.getKey().ordinal()) continue;
                Module m = i.getKey(), n = j.getKey();
                int ax = Layout.toPixel(m.defaultX, s[0], i.getValue()[0]), ay = Layout.toPixel(m.defaultY, s[1], i.getValue()[1]);
                int bx = Layout.toPixel(n.defaultX, s[0], j.getValue()[0]), by = Layout.toPixel(n.defaultY, s[1], j.getValue()[1]);
                boolean overlap = ax < bx + j.getValue()[0] && bx < ax + i.getValue()[0]
                        && ay < by + j.getValue()[1] && by < ay + i.getValue()[1];
                check(!overlap, m + " overlaps " + n + " at " + s[0] + "x" + s[1]);
            }
        }
        System.out.println("PASS " + checks + " checks");
    }
}
