package client.day;

import client.day.core.Format;
import client.day.core.Layout;
import client.day.core.Module;
import client.day.ui.ModMenuScreen;
import client.day.ui.HudEditorScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

/** Draws every HUD widget. In preview mode (the menu) empty widgets show a placeholder so they can be dragged. */
public final class Hud {
    private static final int BG = 0x90101018;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final int WHITE = 0xFFFFFFFF;

    private Hud() {}

    public record Box(int x, int y, int width, int height) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    private static boolean leftWasDown;
    private static boolean rightWasDown;

    public static void render(GuiGraphicsExtractor context) {
        Minecraft client = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        DayClient.FRAMES.add(now);
        countClicks(client, now);
        if (client.player == null || client.gui.hud.isHidden()
                || client.gui.hud.getDebugOverlay().showDebugScreen()
                || client.gui.screen() instanceof ModMenuScreen
                || client.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        for (Module m : Module.values()) {
            if (m.widget && DayClient.CONFIG.enabled(m)) draw(context, m, false);
        }
        if (DayClient.CONFIG.enabled(Module.LOW_HEALTH)) lowHealth(context, client, now);
    }

    /** Draws the custom crosshair. Returns false when the vanilla one should be drawn instead. */
    static boolean crosshair(GuiGraphicsExtractor context) {
        Minecraft client = Minecraft.getInstance();
        if (!DayClient.CONFIG.enabled(Module.CROSSHAIR) || !client.options.getCameraType().isFirstPerson()
                || client.player == null || client.player.isSpectator()
                || client.gui.hud.getDebugOverlay().showDebugScreen()) {
            return false;
        }
        int x = context.guiWidth() / 2;
        int y = context.guiHeight() / 2;
        int color = DayClient.CONFIG.accent();
        context.fill(x - 5, y, x - 2, y + 1, color);
        context.fill(x + 3, y, x + 6, y + 1, color);
        context.fill(x, y - 5, x + 1, y - 2, color);
        context.fill(x, y + 3, x + 1, y + 6, color);
        context.fill(x, y, x + 1, y + 1, color);
        return true;
    }

    private static void lowHealth(GuiGraphicsExtractor context, Minecraft client, long now) {
        LocalPlayer player = client.player;
        if (!player.isAlive() || player.isCreative() || player.isSpectator()
                || player.getHealth() + player.getAbsorptionAmount() >= 8) {
            return;
        }
        int color = (now / 400) % 2 == 0 ? 0xFFFF5555 : 0xFFFFAAAA;
        context.centeredText(client.font, "LOW HEALTH", context.guiWidth() / 2, context.guiHeight() / 2 + 16, color);
    }

    /** Checked every frame: a click is the moment a button goes from up to down. */
    private static void countClicks(Minecraft client, long now) {
        boolean left = client.options.keyAttack.isDown();
        boolean right = client.options.keyUse.isDown();
        if (client.gui.screen() == null) {
            if (left && !leftWasDown) DayClient.LEFT_CLICKS.add(now);
            if (right && !rightWasDown) DayClient.RIGHT_CLICKS.add(now);
        }
        leftWasDown = left;
        rightWasDown = right;
    }

    /** Draws one widget and returns where it ended up, or null if there was nothing to show. */
    public static Box draw(GuiGraphicsExtractor context, Module module, boolean preview) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return null;
        long now = System.currentTimeMillis();
        return switch (module) {
            case FPS -> text(context, module, List.of("FPS " + DayClient.FRAMES.get(now)));
            case CPS -> text(context, module, List.of(
                    "CPS " + DayClient.LEFT_CLICKS.get(now) + " | " + DayClient.RIGHT_CLICKS.get(now)));
            case PING -> text(context, module, List.of("Ping " + ping(client, player)));
            case COORDS -> text(context, module, List.of(player.getBlockX() + " " + player.getBlockY() + " "
                    + player.getBlockZ() + "  " + player.getDirection().getSerializedName()));
            case SPRINT -> text(context, module, List.of("Sprint: Toggled"));
            case SNEAK -> text(context, module, List.of("Sneak: Toggled"));
            case SPEED -> text(context, module, List.of(speed(player)));
            case CLOCK -> text(context, module, List.of(LocalTime.now().format(CLOCK)));
            case SESSION -> text(context, module, List.of("Session " + Format.ticks(
                    (int) ((now - DayClient.STARTED) / 50))));
            case REACH -> {
                double reach = DayClient.reach();
                if (reach < 0 && !preview) yield null;
                yield text(context, module, List.of(reach < 0 ? "Reach"
                        : String.format(Locale.ROOT, "Reach %.2f", reach)));
            }
            case COMBO -> {
                int combo = DayClient.COMBO.get(now);
                if (combo == 0 && !preview) yield null;
                yield text(context, module, List.of("Combo " + combo));
            }
            case HELD -> held(context, module, player, preview);
            case ITEMS -> text(context, module, List.of(
                    "Pearls " + count(player, Items.ENDER_PEARL),
                    "Fireballs " + count(player, Items.FIRE_CHARGE),
                    "TNT " + count(player, Items.TNT),
                    "Gapples " + count(player, Items.GOLDEN_APPLE),
                    "Arrows " + count(player, Items.ARROW)));
            case ZOOM, CROSSHAIR, LOW_HEALTH -> null;
            case BLOCKS -> text(context, module, List.of("Blocks " + countBlocks(player)));
            case RESOURCES -> text(context, module, List.of(
                    "Iron " + count(player, Items.IRON_INGOT),
                    "Gold " + count(player, Items.GOLD_INGOT),
                    "Diamond " + count(player, Items.DIAMOND),
                    "Emerald " + count(player, Items.EMERALD)));
            case EFFECTS -> effects(context, module, player, preview);
            case KEYSTROKES -> keystrokes(context, module, client);
            case ARMOR -> armor(context, module, client, player, preview);
        };
    }

    private static String speed(LocalPlayer player) {
        double x = player.getX() - player.xo;
        double z = player.getZ() - player.zo;
        return String.format(Locale.ROOT, "%.1f b/s", Math.sqrt(x * x + z * z) * 20);
    }

    private static Box held(GuiGraphicsExtractor context, Module module, LocalPlayer player, boolean preview) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.MAINHAND);
        if (stack.isEmpty()) return preview ? text(context, module, List.of("Held Item")) : null;
        String value = stack.isDamageableItem()
                ? "Uses " + (stack.getMaxDamage() - stack.getDamageValue())
                : "Held x" + count(player, stack.getItem());
        return text(context, module, List.of(value));
    }

    private static Box place(Module module, int width, int height) {
        Minecraft client = Minecraft.getInstance();
        int x = Layout.toPixel(DayClient.CONFIG.x(module), client.getWindow().getGuiScaledWidth(), width);
        int y = Layout.toPixel(DayClient.CONFIG.y(module), client.getWindow().getGuiScaledHeight(), height);
        return new Box(x, y, width, height);
    }

    private static Box text(GuiGraphicsExtractor context, Module module, List<String> lines) {
        Minecraft client = Minecraft.getInstance();
        int width = 0;
        for (String line : lines) width = Math.max(width, client.font.width(line));
        Box box = place(module, width + 10, lines.size() * 10 + 4);
        context.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), BG);
        context.fill(box.x(), box.y(), box.x() + 2, box.y() + box.height(), DayClient.CONFIG.accent());
        for (int i = 0; i < lines.size(); i++) {
            context.text(client.font, lines.get(i), box.x() + 6, box.y() + 3 + i * 10, WHITE, true);
        }
        return box;
    }

    private static Box effects(GuiGraphicsExtractor context, Module module, LocalPlayer player, boolean preview) {
        List<String> lines = new ArrayList<>();
        for (MobEffectInstance effect : player.getActiveEffects()) {
            String time = effect.isInfiniteDuration() ? "inf" : Format.ticks(effect.getDuration());
            lines.add(effect.getEffect().value().getDisplayName().getString() + " " + (effect.getAmplifier() + 1) + "  " + time);
        }
        if (lines.isEmpty()) {
            if (!preview) return null;
            lines.add("Potion Timers");
        }
        return text(context, module, lines);
    }

    private static Box keystrokes(GuiGraphicsExtractor context, Module module, Minecraft client) {
        Box box = place(module, 62, 76);
        int x = box.x();
        int y = box.y();
        key(context, client.options.keyUp, "W", x + 21, y, 20);
        key(context, client.options.keyLeft, "A", x, y + 19, 20);
        key(context, client.options.keyDown, "S", x + 21, y + 19, 20);
        key(context, client.options.keyRight, "D", x + 42, y + 19, 20);
        key(context, client.options.keyAttack, "LMB", x, y + 38, 30);
        key(context, client.options.keyUse, "RMB", x + 32, y + 38, 30);
        key(context, client.options.keyJump, "SPACE", x, y + 57, 62);
        return box;
    }

    private static void key(GuiGraphicsExtractor context, KeyMapping binding, String label, int x, int y, int width) {
        Minecraft client = Minecraft.getInstance();
        boolean down = binding.isDown();
        context.fill(x, y, x + width, y + 18, down ? (DayClient.CONFIG.accent() & 0x00FFFFFF) | 0xD0000000 : BG);
        int textX = x + (width - client.font.width(label)) / 2;
        context.text(client.font, label, textX, y + 5, down ? 0xFF101018 : WHITE, false);
    }

    private static Box armor(GuiGraphicsExtractor context, Module module, Minecraft client,
                             LocalPlayer player, boolean preview) {
        List<ItemStack> pieces = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) pieces.add(stack);
        }
        if (pieces.isEmpty()) return preview ? text(context, module, List.of("Armor Status")) : null;

        Box box = place(module, 48, pieces.size() * 18);
        for (int i = 0; i < pieces.size(); i++) {
            ItemStack stack = pieces.get(i);
            int y = box.y() + i * 18;
            context.item(stack, box.x(), y);
            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                context.text(client.font, Integer.toString(left), box.x() + 20, y + 4,
                        Format.durabilityColor(left, stack.getMaxDamage()), true);
            }
        }
        return box;
    }

    private static String ping(Minecraft client, LocalPlayer player) {
        if (client.getConnection() == null) return "-";
        PlayerInfo entry = client.getConnection().getPlayerInfo(player.getUUID());
        return entry == null ? "-" : entry.getLatency() + " ms";
    }

    private static int count(LocalPlayer player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == item) total += stack.getCount();
        }
        return total;
    }

    private static int countBlocks(LocalPlayer player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof BlockItem) total += stack.getCount();
        }
        return total;
    }
}
