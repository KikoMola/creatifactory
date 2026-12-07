package com.kikomola.creatisfactory.progress;

import com.kikomola.creatisfactory.network.ProgressPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Lógica de progresión en el servidor: entregas, paso de tier y sincronización con los clientes.
 * En el cliente se usa la copia sincronizada de {@link ClientView}; {@link #view(Level)}
 * elige la fuente correcta según el lado.
 */
public final class Progression {
    private static boolean syncPending;

    /** Estado actual en el servidor. */
    public static ProgressSnapshot snapshot(MinecraftServer server) {
        ProgressData data = ProgressData.get(server);
        return new ProgressSnapshot(scaledTiers(), data.currentTier, data.phase, data.delivered);
    }

    /** Estado visto desde un nivel: el del servidor o la copia sincronizada del cliente. */
    public static ProgressSnapshot view(@Nullable Level level) {
        if (level != null && !level.isClientSide && level.getServer() != null)
            return snapshot(level.getServer());
        return ClientView.get();
    }

    public static boolean isLocked(@Nullable Level level, Item item) {
        if (!configBool(com.kikomola.creatisfactory.CSConfig.LOCK_UNREACHED_TIERS, true))
            return false;
        return view(level).isLocked(item);
    }

    /**
     * Entrega items a la Mesa de hitos. Devuelve cuántos se han aceptado (y consumido si no es simulado).
     * Completa el tier cuando se cubren todas sus entregas.
     */
    public static int deliver(MinecraftServer server, ItemStack stack, boolean simulate) {
        ProgressSnapshot snapshot = snapshot(server);
        ProgressSnapshot.Slot slot = snapshot.slotFor(stack);
        if (slot == null)
            return 0;
        int accepted = Math.min(slot.missing(), stack.getCount());
        if (simulate || accepted <= 0)
            return accepted;

        ProgressData data = ProgressData.get(server);
        // El tier en curso puede no coincidir con el guardado si un datapack quitó tiers
        TierDefinition current = snapshot.current();
        data.currentTier = current.tier();
        data.delivered.merge(slot.index(), accepted, Integer::sum);
        data.setDirty();

        if (snapshot(server).completion() >= 1)
            completeTier(server);
        requestSync();
        return accepted;
    }

    /** Da por completado el tier en curso y pasa al siguiente. */
    public static void completeTier(MinecraftServer server) {
        ProgressSnapshot snapshot = snapshot(server);
        TierDefinition completed = snapshot.current();
        if (completed == null)
            return;
        TierDefinition next = snapshot.next();

        ProgressData data = ProgressData.get(server);
        data.currentTier = next == null ? completed.tier() + 1 : next.tier();
        data.delivered.clear();
        data.setDirty();
        requestSync();

        Component message = Component.translatable("creatisfactory.progress.tier_completed", completed.name())
                .withStyle(ChatFormatting.GOLD);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
            for (Item item : completed.unlockedItems())
                player.sendSystemMessage(Component.literal(" + ")
                        .append(item.getDefaultInstance().getHoverName())
                        .withStyle(ChatFormatting.GREEN));
            player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS, 0.6f, 1);
        }
        if (next != null && next.requiresPhase() > data.phase)
            server.getPlayerList().broadcastSystemMessage(Component.translatable(
                    "creatisfactory.progress.needs_phase", next.requiresPhase()).withStyle(ChatFormatting.YELLOW), false);
    }

    /** Multiplicador de cantidades de la configuración (1 si aún no se ha cargado). */
    public static double deliveryMultiplier() {
        try {
            return com.kikomola.creatisfactory.CSConfig.DELIVERY_MULTIPLIER.get();
        } catch (IllegalStateException e) {
            return 1;
        }
    }

    static boolean configBool(net.neoforged.neoforge.common.ModConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    private static java.util.List<TierDefinition.Delivery> scale(java.util.List<TierDefinition.Delivery> deliveries) {
        double m = deliveryMultiplier();
        if (m == 1)
            return deliveries;
        return deliveries.stream().map(d -> new TierDefinition.Delivery(d.ingredient(),
                (int) Math.max(1, Math.round(d.count() * m)))).toList();
    }

    public static java.util.List<TierDefinition> scaledTiers() {
        if (deliveryMultiplier() == 1)
            return TierManager.tiers();
        return TierManager.tiers().stream().map(t -> new TierDefinition(t.tier(), t.name(), t.requiresPhase(),
                scale(t.deliveries()), t.unlocks())).toList();
    }

    public static java.util.List<PhaseDefinition> scaledPhases() {
        if (deliveryMultiplier() == 1)
            return PhaseManager.phases();
        return PhaseManager.phases().stream().map(p -> new PhaseDefinition(p.phase(), p.name(), p.description(),
                p.requiresTier(), scale(p.deliveries()))).toList();
    }

    /** Fases del Astrolabio vistas desde el servidor. */
    public static PhaseView phases(MinecraftServer server) {
        ProgressData data = ProgressData.get(server);
        return new PhaseView(data.phase, data.currentTier, scaledPhases(), Map.copyOf(data.phaseDelivered));
    }

    /** Fases vistas desde un nivel: las del servidor o la copia del cliente. */
    public static PhaseView phases(@Nullable Level level) {
        if (level != null && !level.isClientSide && level.getServer() != null)
            return phases(level.getServer());
        return new PhaseView(ClientView.get().phase(), ClientView.get().currentTier(), ClientView.phases(),
                ClientView.phaseDelivered());
    }

    /** Entrega items a la Terminal del Astrolabio para la siguiente fase. */
    public static int deliverPhase(MinecraftServer server, ItemStack stack, boolean simulate) {
        PhaseView view = phases(server);
        int slot = view.slotFor(stack);
        if (slot < 0)
            return 0;
        int accepted = Math.min(view.missing(slot), stack.getCount());
        if (simulate || accepted <= 0)
            return accepted;
        ProgressData data = ProgressData.get(server);
        data.phaseDelivered.merge(slot, accepted, Integer::sum);
        data.setDirty();
        if (phases(server).completion() >= 1)
            completePhase(server);
        requestSync();
        return accepted;
    }

    /** Termina la fase en curso: el Astrolabio crece y se abren los tiers que la esperaban. */
    public static void completePhase(MinecraftServer server) {
        PhaseDefinition next = phases(server).next();
        if (next == null)
            return;
        ProgressData data = ProgressData.get(server);
        data.phase = next.phase();
        data.phaseDelivered.clear();
        data.setDirty();
        requestSync();
        Component message = Component.translatable("creatisfactory.astrolabe.phase_completed", next.phase(), next.name())
                .withStyle(ChatFormatting.LIGHT_PURPLE);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
            player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, 1);
        }
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PhaseCompletedEvent(server, next.phase()));
    }

    /** Fija el tier en curso y borra lo entregado (comando de administración). */
    public static void setTier(MinecraftServer server, int tier) {
        ProgressData data = ProgressData.get(server);
        data.currentTier = tier;
        data.delivered.clear();
        data.setDirty();
        requestSync();
    }

    public static void setPhase(MinecraftServer server, int phase) {
        ProgressData data = ProgressData.get(server);
        data.phase = phase;
        data.phaseDelivered.clear();
        data.setDirty();
        requestSync();
    }

    /** Pide sincronizar al final del tick, para no mandar un paquete por cada item. */
    public static void requestSync() {
        syncPending = true;
    }

    public static void flushSync(MinecraftServer server) {
        if (!syncPending)
            return;
        syncPending = false;
        com.kikomola.creatisfactory.network.CSPackets.sendToAll(server, new ProgressPayload(snapshot(server), ProgressData.get(server).phaseDelivered(), scaledPhases()));
    }

    public static void syncTo(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            com.kikomola.creatisfactory.network.CSPackets.send(player, new ProgressPayload(snapshot(server), ProgressData.get(server).phaseDelivered(), scaledPhases()));
            com.kikomola.creatisfactory.upgrade.Upgrades.syncTo(player);
        }
    }

    /** Copia del cliente, accesible sin cargar clases de cliente en el servidor dedicado. */
    public static final class ClientView {
        private static volatile ProgressSnapshot snapshot = ProgressSnapshot.EMPTY;
        private static volatile java.util.Map<Integer, Integer> phaseDelivered = java.util.Map.of();
        private static volatile java.util.List<PhaseDefinition> phases = java.util.List.of();

        public static java.util.List<PhaseDefinition> phases() {
            return phases;
        }

        public static void setPhases(java.util.List<PhaseDefinition> value) {
            phases = value;
        }

        public static ProgressSnapshot get() {
            return snapshot;
        }

        public static java.util.Map<Integer, Integer> phaseDelivered() {
            return phaseDelivered;
        }

        public static void set(ProgressSnapshot value, java.util.Map<Integer, Integer> phase) {
            snapshot = value;
            phaseDelivered = phase;
        }

        private ClientView() {
        }
    }

    private Progression() {
    }
}
