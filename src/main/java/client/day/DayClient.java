package client.day;

import client.day.core.ComboTracker;
import client.day.core.Config;
import client.day.core.Module;
import client.day.core.RateCounter;
import client.day.ui.DayPauseScreen;
import client.day.ui.DayTitleScreen;
import client.day.ui.ModMenuScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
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
    public static final ComboTracker COMBO = new ComboTracker();
    public static final long STARTED = System.currentTimeMillis();

    private static Path configFile;
    private static KeyMapping zoomKey;
    private static boolean forcingSprint;
    private static boolean forcingSneak;
    private static int lastHurtTime;
    private static double lastReach;
    private static long lastReachTime;
    /** A vanilla menu the player asked for, which must not be swapped out again. */
    private static Screen vanillaScreen;

    @Override
    public void onInitializeClient() {
        configFile = FabricLoader.getInstance().getConfigDir().resolve("dayclient.properties");
        CONFIG.load(configFile);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("dayclient", "main"));
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.dayclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.dayclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.START_CLIENT_TICK.register(DayClient::holdKeys);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new ModMenuScreen(null));
            }
            watchDamage(client);
            swapMenus(client);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player) onAttack(player.getEyePosition(), target);
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("dayclient", "hud"),
                (graphics, delta) -> Hud.render(graphics));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
            if (!Hud.crosshair(graphics)) vanilla.extractRenderState(graphics, delta);
        });
    }

    public static boolean zooming() {
        return zoomKey != null && zoomKey.isDown() && CONFIG.enabled(Module.ZOOM);
    }

    /** Distance of the last hit, or a negative number when there was none in the last three seconds. */
    public static double reach() {
        return System.currentTimeMillis() - lastReachTime < 3000 ? lastReach : -1;
    }

    private static void onAttack(Vec3 eye, Entity target) {
        if (!(target instanceof LivingEntity living)) return;
        long now = System.currentTimeMillis();
        lastReach = Math.sqrt(target.getBoundingBox().distanceToSqr(eye));
        lastReachTime = now;
        // A target that is still flashing red from the previous hit takes no damage from this one.
        if (living.hurtTime == 0) COMBO.hit(now);
    }

    private static void watchDamage(Minecraft client) {
        int hurtTime = client.player == null ? 0 : client.player.hurtTime;
        if (hurtTime > lastHurtTime) COMBO.hurt();
        lastHurtTime = hurtTime;
    }

    private static void holdKeys(Minecraft client) {
        // Vanilla's own toggle options already do this, and pressing the key again would flip them off.
        forcingSprint = hold(client.options.keySprint, client.player != null
                && CONFIG.enabled(Module.SPRINT) && !client.options.toggleSprint().get(), forcingSprint);
        forcingSneak = hold(client.options.keyShift, client.player != null && client.gui.screen() == null
                && CONFIG.enabled(Module.SNEAK) && !client.options.toggleCrouch().get(), forcingSneak);
    }

    private static boolean hold(KeyMapping key, boolean wanted, boolean holding) {
        if (wanted) key.setDown(true);
        else if (holding) key.setDown(false);
        return wanted;
    }

    private static void swapMenus(Minecraft client) {
        Screen screen = client.gui.screen();
        if (screen == null || screen == vanillaScreen || !CONFIG.menus() || client.gui.overlay() != null) return;
        if (screen.getClass() == TitleScreen.class) {
            client.gui.setScreen(new DayTitleScreen());
        } else if (screen.getClass() == PauseScreen.class && ((PauseScreen) screen).showsPauseMenu()) {
            client.gui.setScreen(new DayPauseScreen());
        }
    }

    public static void showVanilla(Screen screen) {
        vanillaScreen = screen;
        Minecraft.getInstance().gui.setScreen(screen);
    }

    public static void save() {
        try {
            CONFIG.save(configFile);
        } catch (IOException e) {
            LOG.warn("Could not save Day Client settings", e);
        }
    }
}
