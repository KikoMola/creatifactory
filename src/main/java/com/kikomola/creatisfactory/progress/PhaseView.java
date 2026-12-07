package com.kikomola.creatisfactory.progress;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/** Estado de las fases visto desde un lado: fase construida, fases definidas y lo entregado de la siguiente. */
public record PhaseView(int phase, int currentTier, List<PhaseDefinition> phases, Map<Integer, Integer> delivered) {

    @Nullable
    public PhaseDefinition next() {
        for (PhaseDefinition def : phases)
            if (def.phase() == phase + 1)
                return def;
        return null;
    }

    /** La siguiente fase existe y el tier en curso ya la permite. */
    public boolean isAvailable() {
        PhaseDefinition next = next();
        return next != null && currentTier >= next.requiresTier();
    }

    public int delivered(int index) {
        return delivered.getOrDefault(index, 0);
    }

    public float completion() {
        PhaseDefinition next = next();
        if (next == null || next.deliveries().isEmpty())
            return 0;
        float sum = 0;
        for (int i = 0; i < next.deliveries().size(); i++)
            sum += Math.min(1f, delivered(i) / (float) next.deliveries().get(i).count());
        return sum / next.deliveries().size();
    }

    /** Índice de la entrega que acepta este item y cuánto falta, o -1. */
    public int slotFor(ItemStack stack) {
        PhaseDefinition next = next();
        if (next == null || stack.isEmpty() || !isAvailable())
            return -1;
        for (int i = 0; i < next.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = next.deliveries().get(i);
            if (delivery.ingredient().test(stack) && delivered(i) < delivery.count())
                return i;
        }
        return -1;
    }

    public int missing(int index) {
        PhaseDefinition next = next();
        if (next == null || index < 0)
            return 0;
        return Math.max(0, next.deliveries().get(index).count() - delivered(index));
    }
}
