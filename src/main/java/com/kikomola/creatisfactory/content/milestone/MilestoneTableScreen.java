package com.kikomola.creatisfactory.content.milestone;

import com.kikomola.creatisfactory.progress.ProgressSnapshot;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de la Mesa de hitos: lista de tiers a la izquierda y, a la derecha, las entregas del tier
 * en curso con su barra, el siguiente tier y lo que desbloquea completar el actual.
 * Lee el estado sincronizado en cada frame, así se actualiza sola mientras entran items.
 */
public class MilestoneTableScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 196;
    private static final int LIST_WIDTH = 96;
    private static final int FRAME = 0xFF8B7B5A;
    private static final int PANEL = 0xF0202428;
    private static final int PANEL_DARK = 0xFF15181B;
    private static final int GOLD = 0xFFE3B341;
    private static final int GREEN = 0xFF6CC24A;
    private static final int GREY = 0xFF9AA0A6;

    private final List<Hover> hovers = new ArrayList<>();

    public MilestoneTableScreen() {
        super(Component.translatable("block.creatisfactory.milestone_table"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        hovers.clear();
        ProgressSnapshot snapshot = Progression.ClientView.get();
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;

        g.fill(left - 2, top - 2, left + WIDTH + 2, top + HEIGHT + 2, FRAME);
        g.fill(left, top, left + WIDTH, top + HEIGHT, PANEL);
        g.drawString(font, title, left + 8, top + 7, GOLD, false);

        renderTierList(g, snapshot, left + 6, top + 22);
        renderCurrent(g, snapshot, left + LIST_WIDTH + 12, top + 22);

        for (Hover hover : hovers)
            if (mouseX >= hover.x && mouseX < hover.x + 16 && mouseY >= hover.y && mouseY < hover.y + 16)
                g.renderTooltip(font, hover.stack, mouseX, mouseY);
    }

    private void renderTierList(GuiGraphics g, ProgressSnapshot snapshot, int x, int y) {
        g.fill(x, y, x + LIST_WIDTH, y + HEIGHT - 28, PANEL_DARK);
        TierDefinition current = snapshot.current();
        int rowY = y + 4;
        for (TierDefinition tier : snapshot.tiers()) {
            boolean done = snapshot.isCompleted(tier);
            boolean active = tier == current;
            int color = done ? GREEN : active ? GOLD : GREY;
            String mark = done ? "✔ " : active ? "▶ " : "  ";
            Component line = Component.literal(mark + tier.tier() + " ").append(tier.name());
            g.drawString(font, font.plainSubstrByWidth(line.getString(), LIST_WIDTH - 6), x + 4, rowY, color, false);
            rowY += 11;
        }
        if (snapshot.tiers().isEmpty())
            g.drawWordWrap(font, Component.translatable("creatisfactory.milestone.no_tiers"), x + 4, rowY, LIST_WIDTH - 8, GREY);
    }

    private void renderCurrent(GuiGraphics g, ProgressSnapshot snapshot, int x, int y) {
        int right = (width + WIDTH) / 2 - 8;
        int maxWidth = right - x;
        TierDefinition current = snapshot.current();
        if (current == null) {
            g.drawWordWrap(font, Component.translatable("creatisfactory.progress.all_done").withStyle(ChatFormatting.GOLD),
                    x, y, maxWidth, GOLD);
            return;
        }

        g.drawString(font, Component.translatable("creatisfactory.milestone.tier_title", current.tier(), current.name()),
                x, y, 0xFFFFFFFF, false);
        y += 14;

        if (snapshot.isWaitingForPhase()) {
            g.drawWordWrap(font, Component.translatable("creatisfactory.progress.needs_phase", current.requiresPhase()),
                    x, y, maxWidth, GOLD);
            y += 22;
        }

        g.drawString(font, Component.translatable("creatisfactory.milestone.deliveries"), x, y, GREY, false);
        y += 11;
        for (int i = 0; i < current.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = current.deliveries().get(i);
            int have = Math.min(delivery.count(), snapshot.delivered(i));
            boolean done = have >= delivery.count();
            ItemStack icon = delivery.icon();
            g.renderItem(icon, x, y);
            hovers.add(new Hover(x, y, icon));

            int barX = x + 20;
            int barW = maxWidth - 20 - 52;
            g.fill(barX, y + 5, barX + barW, y + 11, 0xFF3A3F44);
            g.fill(barX, y + 5, barX + barW * have / delivery.count(), y + 11, done ? GREEN : GOLD);
            g.drawString(font, have + "/" + delivery.count(), barX + barW + 4, y + 4, done ? GREEN : 0xFFDDDDDD, false);
            y += 19;
        }

        y += 4;
        List<Item> unlocks = current.unlockedItems();
        g.drawString(font, Component.translatable("creatisfactory.milestone.unlocks"), x, y, GREY, false);
        y += 11;
        if (unlocks.isEmpty()) {
            g.drawString(font, Component.translatable("creatisfactory.milestone.unlocks_nothing"), x + 2, y + 4, GREY, false);
        } else {
            int iconX = x;
            for (Item item : unlocks) {
                ItemStack stack = item.getDefaultInstance();
                g.renderItem(stack, iconX, y);
                hovers.add(new Hover(iconX, y, stack));
                iconX += 18;
                if (iconX > right - 16) {
                    iconX = x;
                    y += 18;
                }
            }
        }
        y += 22;

        TierDefinition next = snapshot.next();
        Component nextText = next == null
                ? Component.translatable("creatisfactory.milestone.last_tier")
                : Component.translatable("creatisfactory.milestone.next", next.tier(), next.name());
        g.drawWordWrap(font, nextText, x, y, maxWidth, GREY);
        if (next != null && next.requiresPhase() > snapshot.phase())
            g.drawWordWrap(font, Component.translatable("creatisfactory.progress.needs_phase", next.requiresPhase()),
                    x, y + 11, maxWidth, GOLD);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Hover(int x, int y, ItemStack stack) {
    }
}
