package client.day;

import client.day.core.Layout;
import client.day.core.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;

/** Right Shift menu: click a mod to switch it on or off, drag a widget to move it. */
public final class MenuScreen extends Screen {
    private static final int PANEL_W = 230;
    private static final int PANEL_H = 148;

    private final EnumMap<Module, Hud.Box> widgets = new EnumMap<>(Module.class);
    private Module dragging;
    private int grabX;
    private int grabY;

    public MenuScreen() {
        super(Component.literal("Day Client"));
    }

    private Hud.Box panel() {
        return new Hud.Box((width - PANEL_W) / 2, (height - PANEL_H) / 2, PANEL_W, PANEL_H);
    }

    private Hud.Box button(int index) {
        Hud.Box p = panel();
        return new Hud.Box(p.x() + 8 + (index % 2) * 109, p.y() + 26 + (index / 2) * 20, 105, 17);
    }

    private Hud.Box resetButton() {
        Hud.Box p = panel();
        return new Hud.Box(p.x() + 8, p.y() + 128, 214, 14);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);

        widgets.clear();
        for (Module m : Module.values()) {
            if (!DayClient.CONFIG.enabled(m)) continue;
            Hud.Box box = Hud.draw(context, m, true);
            if (box != null) widgets.put(m, box);
        }

        // Lift the panel above widget item icons.
        context.nextStratum();
        Hud.Box p = panel();
        context.fill(p.x(), p.y(), p.x() + p.width(), p.y() + p.height(), 0xF0141420);
        context.fill(p.x(), p.y(), p.x() + p.width(), p.y() + 2, 0xFFFFC857);
        context.centeredText(font, "DAY CLIENT", width / 2, p.y() + 10, 0xFFFFC857);

        Module[] modules = Module.values();
        for (int i = 0; i < modules.length; i++) {
            Hud.Box b = button(i);
            boolean on = DayClient.CONFIG.enabled(modules[i]);
            int color = on ? 0xFF2F6B4F : 0xFF2A2A38;
            if (b.contains(mouseX, mouseY)) color = on ? 0xFF3C8663 : 0xFF3A3A4C;
            context.fill(b.x(), b.y(), b.x() + b.width(), b.y() + b.height(), color);
            context.centeredText(font, modules[i].title,
                    b.x() + b.width() / 2, b.y() + 5, 0xFFFFFFFF);
        }

        Hud.Box r = resetButton();
        context.fill(r.x(), r.y(), r.x() + r.width(), r.y() + r.height(),
                r.contains(mouseX, mouseY) ? 0xFF6B2F3A : 0xFF2A2A38);
        context.centeredText(font, "Reset layout and mods", width / 2, r.y() + 3, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mouseX = event.x();
        double mouseY = event.y();

        if (panel().contains(mouseX, mouseY)) {
            Module[] modules = Module.values();
            for (int i = 0; i < modules.length; i++) {
                if (button(i).contains(mouseX, mouseY)) {
                    DayClient.CONFIG.toggle(modules[i]);
                    return true;
                }
            }
            if (resetButton().contains(mouseX, mouseY)) DayClient.CONFIG.reset();
            return true;
        }

        for (var entry : widgets.entrySet()) {
            Hud.Box box = entry.getValue();
            if (box.contains(mouseX, mouseY)) {
                dragging = entry.getKey();
                grabX = (int) mouseX - box.x();
                grabY = (int) mouseY - box.y();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        Hud.Box box = dragging == null ? null : widgets.get(dragging);
        if (box == null) return super.mouseDragged(event, deltaX, deltaY);
        double mouseX = event.x();
        double mouseY = event.y();
        DayClient.CONFIG.move(dragging,
                Layout.toFraction((int) mouseX - grabX, width, box.width()),
                Layout.toFraction((int) mouseY - grabY, height, box.height()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        DayClient.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
