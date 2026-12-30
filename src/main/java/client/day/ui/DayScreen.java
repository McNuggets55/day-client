package client.day.ui;

import client.day.DayClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Shared look for every Day Client menu: rounded panels and buttons that light up under the mouse. */
public abstract class DayScreen extends Screen {
    static final int TEXT = 0xFFF2F4FA;
    static final int MUTED = 0xFF9AA0B8;
    static final int PANEL = 0xE612121C;

    private final List<Button> buttons = new ArrayList<>();
    private long lastFrame;

    protected DayScreen(String title) {
        super(Component.literal(title));
    }

    /** A clickable area. {@code detail} is a smaller second line and may be null. */
    final class Button {
        final int x, y, width, height;
        final String label, detail;
        final Runnable action;
        boolean selected;
        Boolean state;
        int swatch;
        private float hover;

        private Button(int x, int y, int width, int height, String label, String detail, Runnable action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.label = label;
            this.detail = detail;
            this.action = action;
        }

        boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    /** Subclasses add their buttons here. */
    protected abstract void build();

    /** Draws everything behind the buttons. */
    protected abstract void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    @Override
    protected void init() {
        refresh();
    }

    final void refresh() {
        buttons.clear();
        build();
    }

    final Button button(int x, int y, int width, int height, String label, Runnable action) {
        return button(x, y, width, height, label, null, action);
    }

    final Button button(int x, int y, int width, int height, String label, String detail, Runnable action) {
        Button button = new Button(x, y, width, height, label, detail, action);
        buttons.add(button);
        return button;
    }

    /** Clicks the button with this label, if there is one. Used by the mouse and by the automated test. */
    public boolean press(String label) {
        for (Button button : buttons) {
            if (button.label.equals(label)) {
                button.action.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        long now = System.currentTimeMillis();
        float step = lastFrame == 0 ? 0 : Math.min(1f, (now - lastFrame) / 110f);
        lastFrame = now;

        draw(graphics, mouseX, mouseY);
        for (Button button : buttons) {
            float target = button.contains(mouseX, mouseY) ? 1f : 0f;
            button.hover += Math.max(-step, Math.min(step, target - button.hover));
            drawButton(graphics, button);
        }
    }

    private void drawButton(GuiGraphicsExtractor graphics, Button b) {
        int accent = DayClient.CONFIG.accent();
        int base = b.selected ? mix(0xF0222233, accent, 0.28f) : 0xE01C1C2A;
        round(graphics, b.x, b.y, b.width, b.height, mix(base, 0xF0404060, b.hover * 0.6f));
        int bar = Math.round((b.height - 8) * Math.max(b.hover, b.selected ? 1f : 0f));
        if (bar > 0) graphics.fill(b.x + 1, b.y + (b.height - bar) / 2, b.x + 3, b.y + (b.height + bar) / 2, accent);
        if (b.swatch != 0) round(graphics, b.x + 3, b.y + 3, b.width - 6, b.height - 6, b.swatch);

        if (b.detail != null) {
            graphics.text(font, b.label, b.x + 8, b.y + 5, TEXT, true);
            graphics.text(font, b.detail, b.x + 8, b.y + 16, MUTED, false);
        } else if (b.swatch == 0) {
            graphics.centeredText(font, b.label, b.x + b.width / 2, b.y + (b.height - 8) / 2, TEXT);
        }
        if (b.state != null) {
            int x = b.x + b.width - 22;
            int y = b.y + 5;
            round(graphics, x, y, 16, 9, b.state ? accent : 0xFF4A4A5C);
            graphics.fill(b.state ? x + 9 : x + 2, y + 2, b.state ? x + 14 : x + 7, y + 7, 0xFFFFFFFF);
        }
    }

    /** A rectangle with the corners cut off. */
    static void round(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x + 2, y, x + width - 2, y + 1, color);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, color);
        graphics.fill(x, y + 2, x + width, y + height - 2, color);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, color);
        graphics.fill(x + 2, y + height - 1, x + width - 2, y + height, color);
    }

    /** Large centred text. */
    final void heading(GuiGraphicsExtractor graphics, String text, int centerX, int y, float scale, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, y);
        graphics.pose().scale(scale, scale);
        graphics.centeredText(font, text, 0, 0, color);
        graphics.pose().popMatrix();
    }

    static int mix(int from, int to, float amount) {
        int result = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = from >>> shift & 0xFF;
            int b = to >>> shift & 0xFF;
            result |= Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Button button : buttons) {
                if (button.contains(event.x(), event.y())) {
                    button.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
