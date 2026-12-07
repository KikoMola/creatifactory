package com.kikomola.creatisfactory.content.analyzer;

import com.kikomola.creatisfactory.network.ChooseUpgradePayload;
import com.kikomola.creatisfactory.upgrade.UpgradeDefinition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Tres tarjetas con las mejoras sacadas del cilindro; un clic elige una. */
public class UpgradeChoiceScreen extends Screen {
    private static final int CARD_W = 120;
    private static final int CARD_H = 150;
    private static final int GAP = 10;
    private static final int FRAME = 0xFF6B5A3A;
    private static final int CARD = 0xF0141A20;
    private static final int HOVER = 0xF0222C36;

    private final BlockPos pos;
    private final List<UpgradeDefinition.Choice> choices;

    public UpgradeChoiceScreen(BlockPos pos, List<UpgradeDefinition.Choice> choices) {
        super(Component.translatable("creatisfactory.analyzer.choose"));
        this.pos = pos;
        this.choices = choices;
    }

    private int left(int i) {
        int total = choices.size() * CARD_W + (choices.size() - 1) * GAP;
        return (width - total) / 2 + i * (CARD_W + GAP);
    }

    private int top() {
        return (height - CARD_H) / 2 + 8;
    }

    private int hovered(double mouseX, double mouseY) {
        for (int i = 0; i < choices.size(); i++) {
            int x = left(i), y = top();
            if (mouseX >= x && mouseX < x + CARD_W && mouseY >= y && mouseY < y + CARD_H)
                return i;
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, top() - 20, 0xFFE3B341);
        int hover = hovered(mouseX, mouseY);
        for (int i = 0; i < choices.size(); i++) {
            UpgradeDefinition.Choice choice = choices.get(i);
            int x = left(i), y = top();
            g.fill(x - 2, y - 2, x + CARD_W + 2, y + CARD_H + 2, i == hover ? 0xFFE3B341 : FRAME);
            g.fill(x, y, x + CARD_W, y + CARD_H, i == hover ? HOVER : CARD);

            g.pose().pushPose();
            g.pose().translate(x + CARD_W / 2f - 16, y + 10, 0);
            g.pose().scale(2, 2, 1);
            g.renderItem(choice.icon().getDefaultInstance(), 0, 0);
            g.pose().popPose();

            int ty = y + 48;
            for (FormattedCharSequence line : font.split(choice.name(), CARD_W - 12)) {
                g.drawCenteredString(font, line, x + CARD_W / 2, ty, 0xFFFFFFFF);
                ty += 10;
            }
            g.drawCenteredString(font, Component.translatable("creatisfactory.upgrade.type." + choice.type().getSerializedName()),
                    x + CARD_W / 2, ty + 2, 0xFF7FD8EE);
            ty += 16;
            for (FormattedCharSequence line : font.split(choice.description(), CARD_W - 12)) {
                if (ty > y + CARD_H - 10)
                    break;
                g.drawString(font, line, x + 6, ty, 0xFFB8C2CC, false);
                ty += 10;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = hovered(mouseX, mouseY);
        if (i >= 0 && button == 0) {
            PacketDistributor.sendToServer(new ChooseUpgradePayload(pos, i));
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
