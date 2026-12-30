package client.daytest;

import client.day.DayClient;
import client.day.core.Module;
import client.day.ui.DayPauseScreen;
import client.day.ui.DayScreen;
import client.day.ui.DayTitleScreen;
import client.day.ui.HudEditorScreen;
import client.day.ui.ModMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;

/** Runs the real game, opens every Day Client screen and photographs it. */
public final class DayClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitForScreen(DayTitleScreen.class);
        context.waitTicks(20);
        context.takeScreenshot("01-title");

        context.runOnClient(client -> DayClient.CONFIG.setMenus(false));
        context.setScreen(TitleScreen::new);
        TestSingleplayerContext world = context.worldBuilder().create();
        context.runOnClient(client -> {
            DayClient.CONFIG.setMenus(true);
            for (Module m : Module.values()) {
                if (!DayClient.CONFIG.enabled(m) && m != Module.SNEAK) DayClient.CONFIG.toggle(m);
            }
        });
        for (String command : new String[] {
                "gamemode survival @p",
                "item replace entity @p armor.head with diamond_helmet",
                "item replace entity @p armor.chest with iron_chestplate",
                "item replace entity @p armor.legs with iron_leggings",
                "item replace entity @p armor.feet with leather_boots",
                "give @p iron_sword", "give @p white_wool 64", "give @p iron_ingot 32",
                "give @p gold_ingot 8", "give @p diamond 3", "give @p ender_pearl 2", "give @p tnt 4",
                "effect give @p speed 120 1"}) {
            world.getServer().runCommand(command);
        }
        context.waitTicks(40);
        context.takeScreenshot("02-hud");

        context.setScreen(() -> new ModMenuScreen(null));
        context.waitTicks(5);
        context.takeScreenshot("03-mods-hud");
        for (String tab : new String[] {"PvP", "Bedwars", "Settings"}) {
            press(context, tab);
            context.waitTicks(5);
            context.takeScreenshot("04-mods-" + tab);
        }
        press(context, "Edit HUD layout");
        context.waitForScreen(HudEditorScreen.class);
        context.waitTicks(5);
        context.takeScreenshot("05-editor");

        context.setScreen(() -> new PauseScreen(true));
        context.waitForScreen(DayPauseScreen.class);
        context.waitTicks(10);
        context.takeScreenshot("06-pause");
        press(context, "Options");
        context.waitTicks(5);
        context.setScreen(() -> new PauseScreen(true));
        context.waitForScreen(DayPauseScreen.class);
        press(context, "Save and Quit");
        for (int i = 0; i < 10; i++) {
            context.waitTicks(20);
            context.runOnClient(client -> System.out.println("DAYTEST screen="
                    + (client.gui.screen() == null ? "none" : client.gui.screen().getClass().getName())
                    + " level=" + (client.level != null) + " overlay=" + (client.gui.overlay() != null)));
        }
        context.waitForScreen(DayTitleScreen.class);
        context.takeScreenshot("07-title-after-quit");
    }

    private static void press(ClientGameTestContext context, String label) {
        context.runOnClient(client -> {
            if (!(client.gui.screen() instanceof DayScreen screen) || !screen.press(label)) {
                throw new AssertionError("No button called " + label);
            }
        });
    }
}
