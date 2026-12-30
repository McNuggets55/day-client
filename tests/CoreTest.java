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

        // Default widgets must not overlap. Sizes are generous estimates in GUI pixels.
        int[][] size = {{50,14},{70,14},{70,14},{130,14},{62,76},{48,72},{100,44},{70,44},{60,14},{90,14}};
        int[][] screens = {{427,240},{480,270},{640,360},{960,540}};
        for (int[] s : screens) {
            Module[] m = Module.values();
            for (int i = 0; i < m.length; i++) for (int j = i + 1; j < m.length; j++) {
                int ax = Layout.toPixel(m[i].defaultX, s[0], size[i][0]), ay = Layout.toPixel(m[i].defaultY, s[1], size[i][1]);
                int bx = Layout.toPixel(m[j].defaultX, s[0], size[j][0]), by = Layout.toPixel(m[j].defaultY, s[1], size[j][1]);
                boolean overlap = ax < bx + size[j][0] && bx < ax + size[i][0] && ay < by + size[j][1] && by < ay + size[i][1];
                check(!overlap, m[i] + " overlaps " + m[j] + " at " + s[0] + "x" + s[1]);
            }
        }
        System.out.println("PASS " + checks + " checks");
    }
}
