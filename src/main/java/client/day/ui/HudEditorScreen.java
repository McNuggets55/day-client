package client.day.ui;

import client.day.DayClient;
import client.day.Hud;
import client.day.core.Layout;
import client.day.core.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.EnumMap;

public final class HudEditorScreen extends DayScreen {
    private final Screen parent;
    private final EnumMap<Module, Hud.Box> widgets = new EnumMap<>(Module.class);
    private Module dragging;
    private int grabX;
    private int grabY;

    public HudEditorScreen(Screen parent) {
        super("Edit HUD");
        this.parent = parent;
    }

    @Override
    protected void build() {
        button((width - 80) / 2, height / 2 + 12, 80, 20, "Done", this::onClose);
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.centeredText(font, "Drag any widget to move it", width / 2, height / 2 - 4, TEXT);
        widgets.clear();
        for (Module m : Module.values()) {
            if (!m.widget || !DayClient.CONFIG.enabled(m)) continue;
            Hud.Box box = Hud.draw(graphics, m, true);
            if (box != null) widgets.put(m, box);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (var entry : widgets.entrySet()) {
                Hud.Box box = entry.getValue();
                if (box.contains(event.x(), event.y())) {
                    dragging = entry.getKey();
                    grabX = (int) event.x() - box.x();
                    grabY = (int) event.y() - box.y();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        Hud.Box box = dragging == null ? null : widgets.get(dragging);
        if (box == null) return super.mouseDragged(event, deltaX, deltaY);
        DayClient.CONFIG.move(dragging,
                Layout.toFraction((int) event.x() - grabX, width, box.width()),
                Layout.toFraction((int) event.y() - grabY, height, box.height()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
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
