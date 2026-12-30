package client.day.core;

/** Every mod in Day Client. Positions are a fraction (0..1) of the free screen space. */
public enum Module {
    FPS("FPS", Category.HUD, "Frames per second", true, 0.01, 0.02),
    CPS("CPS", Category.HUD, "Clicks per second", true, 0.01, 0.09),
    PING("Ping", Category.HUD, "Delay to the server", true, 0.01, 0.16),
    COORDS("Coordinates", Category.HUD, "Position and facing", true, 0.01, 0.23),
    SPEED("Speed", Category.HUD, "Blocks per second", false, 0.01, 0.30),
    CLOCK("Clock", Category.HUD, "Real time", false, 0.01, 0.37),
    SESSION("Session Time", Category.HUD, "Time since start", false, 0.01, 0.44),
    KEYSTROKES("Keystrokes", Category.HUD, "WASD, mouse, space", true, 0.01, 0.70),
    ARMOR("Armor Status", Category.HUD, "Armor durability", true, 0.99, 0.95),
    EFFECTS("Potion Timers", Category.HUD, "Active effects", true, 0.99, 0.30),

    SPRINT("Toggle Sprint", Category.PVP, "Always sprinting", true, 0.01, 0.95),
    SNEAK("Toggle Sneak", Category.PVP, "Always sneaking", false, 0.01, 0.86),
    ZOOM("Zoom", Category.PVP, "Hold C to zoom", true),
    REACH("Reach Display", Category.PVP, "Distance of last hit", true, 0.50, 0.09),
    COMBO("Combo Counter", Category.PVP, "Hits without being hit", true, 0.50, 0.02),
    CROSSHAIR("Day Crosshair", Category.PVP, "Small colored crosshair", false),
    LOW_HEALTH("Low Health Alert", Category.PVP, "Warns under 4 hearts", true),
    HELD("Held Item", Category.PVP, "Count or durability", false, 0.50, 0.16),

    RESOURCES("Resources", Category.BEDWARS, "Iron, gold, gems", true, 0.99, 0.55),
    BLOCKS("Block Counter", Category.BEDWARS, "Blocks you carry", true, 0.99, 0.14),
    ITEMS("Bedwars Items", Category.BEDWARS, "Pearls, TNT, gapples", false, 0.75, 0.95);

    public enum Category {
        HUD("HUD"), PVP("PvP"), BEDWARS("Bedwars");

        public final String title;

        Category(String title) {
            this.title = title;
        }
    }

    public final String title;
    public final Category category;
    public final String description;
    public final boolean defaultEnabled;
    /** False for mods that have nothing to drag around. */
    public final boolean widget;
    public final double defaultX;
    public final double defaultY;

    Module(String title, Category category, String description, boolean on) {
        this(title, category, description, on, false, 0, 0);
    }

    Module(String title, Category category, String description, boolean on, double x, double y) {
        this(title, category, description, on, true, x, y);
    }

    Module(String title, Category category, String description, boolean on, boolean widget, double x, double y) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.defaultEnabled = on;
        this.widget = widget;
        this.defaultX = x;
        this.defaultY = y;
    }
}
