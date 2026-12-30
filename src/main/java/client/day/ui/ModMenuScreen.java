package client.day.ui;

import client.day.DayClient;
import client.day.core.Config;
import client.day.core.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** Right Shift menu: tabs of mod cards, plus a settings tab. */
public final class ModMenuScreen extends DayScreen {
    private static final int W = 340;
    private static final int H = 224;

    private final Screen parent;
    /** Null means the settings tab. */
    private Module.Category tab = Module.Category.HUD;

    public ModMenuScreen(Screen parent) {
        super("Day Client Mods");
        this.parent = parent;
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    protected void build() {
        int x = left() + 8;
        int y = top() + 30;
        for (Module.Category category : Module.Category.values()) {
            tabButton(x, y, category, category.title);
            x += 82;
        }
        tabButton(x, y, null, "Settings");

        if (tab == null) {
            buildSettings();
            return;
        }
        int index = 0;
        for (Module module : Module.values()) {
            if (module.category != tab) continue;
            Button card = button(left() + 8 + index % 2 * 164, top() + 52 + index / 2 * 33, 160, 29,
                    module.title, module.description, () -> {
                        DayClient.CONFIG.toggle(module);
                        refresh();
                    });
            card.state = DayClient.CONFIG.enabled(module);
            index++;
        }
    }

    private void tabButton(int x, int y, Module.Category category, String label) {
        button(x, y, 78, 17, label, () -> {
            tab = category;
            refresh();
        }).selected = tab == category;
    }

    private void buildSettings() {
        int x = left() + 8;
        int y = top() + 52;
        Button menus = button(x, y, 324, 29, "Day menus", "Custom title and pause screens", () -> {
            DayClient.CONFIG.setMenus(!DayClient.CONFIG.menus());
            refresh();
        });
        menus.state = DayClient.CONFIG.menus();

        for (int i = 0; i < Config.ACCENTS.length; i++) {
            int index = i;
            Button swatch = button(x + 84 + i * 30, y + 40, 24, 20, "Color " + (i + 1), () -> {
                DayClient.CONFIG.setAccent(index);
                refresh();
            });
            swatch.swatch = Config.ACCENTS[i];
            swatch.selected = DayClient.CONFIG.accentIndex() == i;
        }

        Button edit = button(x, y + 70, 324, 29, "Edit HUD layout",
                minecraft.player == null ? "Join a world first" : "Drag widgets where you want them", () -> {
                    if (minecraft.player != null) minecraft.gui.setScreen(new HudEditorScreen(this));
                });
        edit.selected = false;
        button(x, y + 103, 324, 29, "Reset everything", "Default mods, layout and color", () -> {
            DayClient.CONFIG.reset();
            refresh();
        });
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int accent = DayClient.CONFIG.accent();
        round(graphics, left(), top(), W, H, PANEL);
        graphics.fill(left() + 8, top(), left() + W - 8, top() + 2, accent);
        heading(graphics, "DAY CLIENT", width / 2, top() + 9, 2f, TEXT);
        if (tab == null) graphics.text(font, "Accent color", left() + 16, top() + 98, TEXT, true);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        DayClient.save();
    }
}
