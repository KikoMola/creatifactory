package com.kikomola.creatisfactory.progress;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Estado de la progresión en un momento dado: los tiers definidos por datapack, el tier en curso,
 * lo entregado para él y la fase del Astrolabio construida. Lo usan igual el servidor y el cliente.
 *
 * @param tiers        tiers ordenados por número
 * @param currentTier  número del tier en curso; si es mayor que todos, la progresión está completa
 * @param phase        fases del Astrolabio completadas (0 = ninguna)
 * @param delivered    cantidad entregada por índice de entrega del tier en curso
 */
public record ProgressSnapshot(List<TierDefinition> tiers, int currentTier, int phase, Map<Integer, Integer> delivered) {
    public static final ProgressSnapshot EMPTY = new ProgressSnapshot(List.of(), 0, 0, Map.of());

    public static final StreamCodec<RegistryFriendlyByteBuf, ProgressSnapshot> STREAM_CODEC = StreamCodec.composite(
            TierDefinition.STREAM_CODEC.apply(ByteBufCodecs.list()), ProgressSnapshot::tiers,
            ByteBufCodecs.VAR_INT, ProgressSnapshot::currentTier,
            ByteBufCodecs.VAR_INT, ProgressSnapshot::phase,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.VAR_INT, ByteBufCodecs.VAR_INT), ProgressSnapshot::delivered,
            ProgressSnapshot::new);

    public ProgressSnapshot {
        tiers = tiers.stream().sorted(Comparator.comparingInt(TierDefinition::tier)).toList();
        delivered = Map.copyOf(delivered);
    }

    /** Tier en curso, o {@code null} si ya se completaron todos. */
    @Nullable
    public TierDefinition current() {
        for (TierDefinition tier : tiers)
            if (tier.tier() >= currentTier)
                return tier;
        return null;
    }

    /** El tier que viene después del actual, o {@code null}. */
    @Nullable
    public TierDefinition next() {
        TierDefinition current = current();
        if (current == null)
            return null;
        for (TierDefinition tier : tiers)
            if (tier.tier() > current.tier())
                return tier;
        return null;
    }

    public boolean isFinished() {
        return current() == null;
    }

    /** El tier en curso pide una fase del Astrolabio que aún no se ha construido. */
    public boolean isWaitingForPhase() {
        TierDefinition current = current();
        return current != null && current.requiresPhase() > phase;
    }

    public int delivered(int index) {
        return delivered.getOrDefault(index, 0);
    }

    /** Fracción entregada del tier en curso (0–1), sumando todas las entregas. */
    public float completion() {
        TierDefinition current = current();
        if (current == null)
            return 1;
        long need = 0, have = 0;
        for (int i = 0; i < current.deliveries().size(); i++) {
            int count = current.deliveries().get(i).count();
            need += count;
            have += Math.min(count, delivered(i));
        }
        return need == 0 ? 1 : (float) have / need;
    }

    /** Un tier ya completado: su número es menor que el del tier en curso. */
    public boolean isCompleted(TierDefinition tier) {
        TierDefinition current = current();
        return current == null || tier.tier() < current.tier();
    }

    /** El item lo desbloquea un tier que aún no se ha completado. */
    public boolean isLocked(Item item) {
        for (TierDefinition tier : tiers)
            if (!isCompleted(tier) && tier.unlockedItems().contains(item))
                return true;
        return false;
    }

    /** El tier cuyo final desbloquea el item, si está bloqueado. */
    @Nullable
    public TierDefinition unlockingTier(Item item) {
        for (TierDefinition tier : tiers)
            if (!isCompleted(tier) && tier.unlockedItems().contains(item))
                return tier;
        return null;
    }

    /** Índice de la entrega que acepta este stack y cuántos items le faltan, o {@code null}. */
    @Nullable
    public Slot slotFor(ItemStack stack) {
        TierDefinition current = current();
        if (current == null || stack.isEmpty() || isWaitingForPhase())
            return null;
        for (int i = 0; i < current.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = current.deliveries().get(i);
            int missing = delivery.count() - delivered(i);
            if (missing > 0 && delivery.ingredient().test(stack))
                return new Slot(i, missing);
        }
        return null;
    }

    /** Cuántos items de este stack aceptaría ahora la Mesa de hitos. */
    public int acceptable(ItemStack stack) {
        Slot slot = slotFor(stack);
        return slot == null ? 0 : Math.min(slot.missing(), stack.getCount());
    }

    public record Slot(int index, int missing) {
    }
}
