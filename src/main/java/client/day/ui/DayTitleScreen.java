package client.day.ui;

import client.day.DayClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public final class DayTitleScreen extends DayScreen {
    private boolean multiplayerBlocked;

    public DayTitleScreen() {
        super("Day Client");
    }

    @Override
    protected void build() {
        int w = 180;
        int x = (width - w) / 2;
        int y = Math.max(78, height / 2 - 30);
        button(x, y, w, 22, "Singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        // Same restrictions as the vanilla title screen: child accounts and bans stay blocked.
        multiplayerBlocked = !minecraft.allowsMultiplayer() || minecraft.isNameBanned()
                || minecraft.multiplayerBan() != null;
        button(x, y + 26, w, 22, "Multiplayer", () -> {
            if (multiplayerBlocked) {
                DayClient.showVanilla(new TitleScreen());
            } else {
                minecraft.gui.setScreen(minecraft.options.skipMultiplayerWarning
                        ? new JoinMultiplayerScreen(this) : new SafetyScreen(this));
            }
        });
        button(x, y + 52, w, 22, "Day Client Mods", () -> minecraft.gui.setScreen(new ModMenuScreen(this)));
        button(x, y + 78, 88, 20, "Options",
                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false)));
        button(x + 92, y + 78, 88, 20, "Quit", () -> minecraft.stop());
        button(width - 90, height - 22, 84, 16, "Vanilla menu", () -> DayClient.showVanilla(new TitleScreen()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int accent = DayClient.CONFIG.accent();
        graphics.fillGradient(0, 0, width, height, 0xFF0B0B14, mix(0xFF141426, accent, 0.16f));
        // Slow drifting sparks, placed from the clock so they need no stored state.
        long now = System.currentTimeMillis();
        for (int i = 0; i < 48; i++) {
            int x = Math.floorMod(i * 97 + (int) (now / (90 + i % 5 * 20)), width);
            int y = height - Math.floorMod(i * 53 + (int) (now / (40 + i % 7 * 9)), height);
            int size = i % 9 == 0 ? 2 : 1;
            graphics.fill(x, y, x + size, y + size, (accent & 0x00FFFFFF) | (0x30 + i % 4 * 0x22) << 24);
        }
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int accent = DayClient.CONFIG.accent();
        heading(graphics, "DAY CLIENT", width / 2, 24, 4f, TEXT);
        graphics.fill(width / 2 - 40, 62, width / 2 + 40, 64, accent);
        graphics.centeredText(font, "PvP  |  Bedwars", width / 2, 68, MUTED);
        graphics.text(font, "Minecraft 26.2", 6, height - 12, MUTED, false);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
