package com.kikomola.creatisfactory.content.tablet;

import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.kikomola.creatisfactory.network.TabletPayloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Interfaz de la tablilla: las lecturas de su frecuencia, con barra y gráfica de 10 minutos. Rueda para desplazar. */
public class TabletScreen extends Screen {
    private static final int WIDTH = 260;
    private static final int HEIGHT = 200;
    private static final int ROW = 30;
    private static final int FRAME = 0xFF6B5A3A;
    private static final int PANEL = 0xF0101418;
    private static final int ROW_BG = 0xFF1A2026;
    private static final int ALERT_BG = 0xFF4A1414;
    private static final int TEXT = 0xFFDDE6EE;
    private static final int DIM = 0xFF7A8794;
    private static final int RED = 0xFFFF5A4A;
    private static final int BAR_BACK = 0xFF2C343C;

    private final InteractionHand hand;
    private List<SensorReading> readings = null;
    private int ticks;
    private int scroll;

    public TabletScreen(InteractionHand hand) {
        super(Component.translatable("item.creatisfactory.engineers_tablet"));
        this.hand = hand;
    }

    void setReadings(List<SensorReading> readings) {
        this.readings = readings;
    }

    @Override
    public void tick() {
        if (ticks++ % 20 == 0)
            PacketDistributor.sendToServer(new TabletPayloads.Request(hand == InteractionHand.OFF_HAND));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = readings == null ? 0 : Math.max(0, readings.size() - visibleRows());
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(scrollY)));
        return true;
    }

    private int visibleRows() {
        return (HEIGHT - 30) / ROW;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        g.fill(left - 3, top - 3, left + WIDTH + 3, top + HEIGHT + 3, FRAME);
        g.fill(left, top, left + WIDTH, top + HEIGHT, PANEL);
        g.drawString(font, title, left + 8, top + 7, 0xFFE3B341, false);

        if (readings == null) {
            g.drawString(font, Component.translatable("creatisfactory.tablet.loading"), left + 8, top + 24, DIM, false);
            return;
        }
        if (readings.isEmpty()) {
            g.drawWordWrap(font, Component.translatable("creatisfactory.tablet.empty"), left + 8, top + 24, WIDTH - 16, DIM);
            return;
        }
        long alerts = readings.stream().filter(SensorReading::alert).count();
        if (alerts > 0) {
            String text = "⚠ " + alerts;
            g.drawString(font, text, left + WIDTH - 8 - font.width(text), top + 7, RED, false);
        }

        int y = top + 22;
        int rows = visibleRows();
        for (int i = scroll; i < Math.min(readings.size(), scroll + rows); i++) {
            renderRow(g, readings.get(i), left + 6, y, WIDTH - 12, ROW - 3);
            y += ROW;
        }
        if (readings.size() > rows)
            g.drawString(font, (scroll + 1) + "-" + Math.min(readings.size(), scroll + rows) + " / " + readings.size(),
                    left + 8, top + HEIGHT - 10, DIM, false);
    }

    private void renderRow(GuiGraphics g, SensorReading reading, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, reading.alert() ? ALERT_BG : ROW_BG);
        g.fill(x, y, x + 2, y + h, reading.kind().color);
        int info = w / 2 - 4;
        String value = reading.valueText();
        int valueWidth = font.width(value);
        g.drawString(font, font.plainSubstrByWidth(reading.label().getString(), info - valueWidth - 6), x + 5, y + 3, TEXT, false);
        g.drawString(font, value, x + 4 + info - valueWidth, y + 3, reading.alert() ? RED : reading.kind().color, false);
        float fraction = reading.fraction();
        if (fraction >= 0) {
            g.fill(x + 5, y + h - 7, x + 5 + info - 3, y + h - 4, BAR_BACK);
            g.fill(x + 5, y + h - 7, x + 5 + (int) ((info - 3) * fraction), y + h - 4, reading.alert() ? RED : reading.kind().color);
        }

        // Gráfica de 10 minutos
        int gx = x + w / 2 + 2, gy = y + 2, gw = w / 2 - 4, gh = h - 4;
        g.fill(gx, gy, gx + gw, gy + gh, BAR_BACK);
        List<Float> history = reading.history();
        double max = reading.max();
        for (float v : history)
            max = Math.max(max, v);
        if (history.isEmpty() || max <= 0)
            return;
        float step = gw / 60f;
        float start = gx + gw - history.size() * step;
        for (int i = 0; i < history.size(); i++) {
            int bar = (int) Math.round(gh * Math.min(1, history.get(i) / max));
            int bx = (int) (start + i * step);
            if (bar > 0)
                g.fill(bx, gy + gh - bar, Math.max(bx + 1, (int) (start + (i + 1) * step) - 1), gy + gh, reading.kind().color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
