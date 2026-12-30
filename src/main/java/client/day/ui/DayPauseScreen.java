package client.day.ui;

import client.day.DayClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ClientLevel;

public final class DayPauseScreen extends DayScreen {
    private static final int W = 196;
    private static final int H = 178;

    public DayPauseScreen() {
        super("Game Menu");
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    protected void build() {
        int x = (width - 180) / 2;
        int y = top() + 36;
        button(x, y, 180, 22, "Back to Game", this::onClose);
        button(x, y + 26, 180, 22, "Day Client Mods", () -> minecraft.gui.setScreen(new ModMenuScreen(this)));
        button(x, y + 52, 88, 20, "Advancements", () -> {
            if (minecraft.getConnection() != null) {
                minecraft.gui.setScreen(new AdvancementsScreen(minecraft.getConnection().getAdvancements(), this));
            }
        });
        button(x + 92, y + 52, 88, 20, "Statistics", () -> {
            if (minecraft.player != null) {
                minecraft.gui.setScreen(new StatsScreen(this, minecraft.player.getStats()));
            }
        });
        button(x, y + 76, 88, 20, "Options",
                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, true)));
        // Everything else (Open to LAN, reporting, server links) lives in the vanilla menu.
        button(x + 92, y + 76, 88, 20, "More...", () -> DayClient.showVanilla(new PauseScreen(true)));
        button(x, y + 106, 180, 22, minecraft.isLocalServer() ? "Save and Quit" : "Disconnect",
                () -> minecraft.getReportingContext().draftReportHandled(minecraft, this,
                        () -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE), true));
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = (width - W) / 2;
        int accent = DayClient.CONFIG.accent();
        round(graphics, x, top(), W, H, PANEL);
        graphics.fill(x + 8, top(), x + W - 8, top() + 2, accent);
        heading(graphics, "DAY CLIENT", width / 2, top() + 11, 2f, TEXT);
    }
}
