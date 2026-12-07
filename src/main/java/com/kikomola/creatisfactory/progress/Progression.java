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
import net.neoforged.neoforge.network.PacketDistributor;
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
        return new ProgressSnapshot(TierManager.tiers(), data.currentTier, data.phase, data.delivered);
    }

    /** Estado visto desde un nivel: el del servidor o la copia sincronizada del cliente. */
    public static ProgressSnapshot view(@Nullable Level level) {
        if (level != null && !level.isClientSide && level.getServer() != null)
            return snapshot(level.getServer());
        return ClientView.get();
    }

    public static boolean isLocked(@Nullable Level level, Item item) {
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
        com.kikomola.creatisfactory.network.CSPackets.sendToAll(server, new ProgressPayload(snapshot(server), ProgressData.get(server).phaseDelivered()));
    }

    public static void syncTo(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            com.kikomola.creatisfactory.network.CSPackets.send(player, new ProgressPayload(snapshot(server), ProgressData.get(server).phaseDelivered()));
            com.kikomola.creatisfactory.upgrade.Upgrades.syncTo(player);
        }
    }

    /** Copia del cliente, accesible sin cargar clases de cliente en el servidor dedicado. */
    public static final class ClientView {
        private static volatile ProgressSnapshot snapshot = ProgressSnapshot.EMPTY;
        private static volatile java.util.Map<Integer, Integer> phaseDelivered = java.util.Map.of();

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
