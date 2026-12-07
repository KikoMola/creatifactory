package com.kikomola.creatisfactory.content.ending;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Créditos que suben despacio sobre fondo de estrellas. Esc o clic para cerrar; se cierran solos al acabar. */
public class CreditsScreen extends Screen {
    private static final int LINES = 14;
    private static final float SPEED = 0.6f;

    private final List<FormattedCharSequence> rendered = new ArrayList<>();
    private final List<Integer> colors = new ArrayList<>();
    private float scroll;
    private long seed = 1337;

    public CreditsScreen() {
        super(Component.translatable("creatisfactory.ending.title"));
    }

    @Override
    protected void init() {
        rendered.clear();
        colors.clear();
        for (int i = 0; i < LINES; i++) {
            Component line = Component.translatable("creatisfactory.credits." + i);
            List<FormattedCharSequence> split = font.split(line, Math.min(width - 40, 320));
            int color = i == 0 ? 0xFFE3B341 : line.getString().startsWith("—") ? 0xFF7FD8EE : 0xFFDDE6EE;
            for (FormattedCharSequence part : split) {
                rendered.add(part);
                colors.add(color);
            }
            rendered.add(FormattedCharSequence.EMPTY);
            colors.add(0);
        }
    }

    @Override
    public void tick() {
        scroll += SPEED * 20 / 20f;
        if (scroll > height + rendered.size() * 12 + 40)
            onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xFF05060C);
        java.util.Random random = new java.util.Random(seed);
        for (int i = 0; i < 160; i++) {
            int x = random.nextInt(Math.max(1, width)), y = random.nextInt(Math.max(1, height));
            int b = 120 + random.nextInt(135);
            g.fill(x, y, x + 1, y + 1, 0xFF000000 | b << 16 | b << 8 | b);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        float offset = scroll + partialTick * SPEED;
        int y = (int) (height - offset);
        for (int i = 0; i < rendered.size(); i++, y += 12) {
            if (y < -12 || y > height)
                continue;
            if (i == 0) {
                g.pose().pushPose();
                g.pose().translate(width / 2f, y, 0);
                g.pose().scale(2, 2, 1);
                g.drawCenteredString(font, rendered.get(i), 0, -4, colors.get(i));
                g.pose().popPose();
            } else {
                g.drawCenteredString(font, rendered.get(i), width / 2, y, colors.get(i));
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        onClose();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
