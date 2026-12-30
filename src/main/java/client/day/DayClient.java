package client.day;

import client.day.core.Config;
import client.day.core.Module;
import client.day.core.RateCounter;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public final class DayClient implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("dayclient");

    public static final Config CONFIG = new Config();
    public static final RateCounter LEFT_CLICKS = new RateCounter();
    public static final RateCounter RIGHT_CLICKS = new RateCounter();
    public static final RateCounter FRAMES = new RateCounter();

    private static Path configFile;
    private static boolean forcingSprint;

    @Override
    public void onInitializeClient() {
        configFile = FabricLoader.getInstance().getConfigDir().resolve("dayclient.properties");
        CONFIG.load(configFile);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("dayclient", "main"));
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.dayclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.START_CLIENT_TICK.register(DayClient::sprint);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new MenuScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("dayclient", "hud"),
                (graphics, delta) -> Hud.render(graphics));
    }

    private static void sprint(Minecraft client) {
        // Vanilla's own "Sprint: Toggle" option already does this, and pressing its key again would flip it off.
        boolean wanted = CONFIG.enabled(Module.SPRINT)
                && client.player != null
                && !client.options.toggleSprint().get();
        if (wanted) {
            client.options.keySprint.setDown(true);
            forcingSprint = true;
        } else if (forcingSprint) {
            client.options.keySprint.setDown(false);
            forcingSprint = false;
        }
    }

    public static void save() {
        try {
            CONFIG.save(configFile);
        } catch (IOException e) {
            LOG.warn("Could not save Day Client settings", e);
        }
    }
}
