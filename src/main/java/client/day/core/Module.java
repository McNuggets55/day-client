package client.day.core;

/** Every feature in Day Client, with its default state and HUD position (0..1 of free screen space). */
public enum Module {
    FPS("FPS", true, 0.01, 0.02),
    CPS("CPS", true, 0.01, 0.09),
    PING("Ping", true, 0.01, 0.16),
    COORDS("Coordinates", true, 0.01, 0.23),
    KEYSTROKES("Keystrokes", true, 0.01, 0.52),
    ARMOR("Armor Status", true, 0.99, 0.95),
    EFFECTS("Potion Timers", true, 0.99, 0.30),
    RESOURCES("Bedwars Resources", true, 0.99, 0.55),
    BLOCKS("Block Counter", true, 0.99, 0.14),
    SPRINT("Toggle Sprint", true, 0.01, 0.95);

    public final String title;
    public final boolean defaultEnabled;
    public final double defaultX;
    public final double defaultY;

    Module(String title, boolean defaultEnabled, double defaultX, double defaultY) {
        this.title = title;
        this.defaultEnabled = defaultEnabled;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
    }
}
