package com.kikomola.creatisfactory.upgrade;

import com.kikomola.creatisfactory.network.CSPackets;
import com.kikomola.creatisfactory.network.UpgradesPayload;
import com.kikomola.creatisfactory.progress.ProgressData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Mejoras elegidas en el mundo (guardadas con el progreso) y su efecto. */
public final class Upgrades {
    public static final int CHOICES = 3;

    public static Set<ResourceLocation> unlocked(MinecraftServer server) {
        return ProgressData.get(server).upgrades();
    }

    public static Set<ResourceLocation> unlocked(@Nullable Level level) {
        if (level != null && !level.isClientSide && level.getServer() != null)
            return unlocked(level.getServer());
        return ClientView.get();
    }

    public static boolean isUnlocked(@Nullable Level level, ResourceLocation id) {
        return unlocked(level).contains(id);
    }

    /** Producto de los valores de todas las mejoras elegidas con este modificador (1 si no hay ninguna). */
    public static float modifier(@Nullable Level level, String key) {
        float value = 1;
        Map<ResourceLocation, UpgradeDefinition> all = UpgradeManager.all();
        for (ResourceLocation id : unlocked(level)) {
            UpgradeDefinition def = all.get(id);
            if (def != null && def.type() == UpgradeDefinition.Type.MODIFIER && def.modifier().filter(key::equals).isPresent())
                value *= def.value();
        }
        return value;
    }

    /** Hasta tres mejoras distintas aún no elegidas y disponibles en el tier actual, al azar según su peso. */
    public static List<ResourceLocation> roll(MinecraftServer server, RandomSource random) {
        Set<ResourceLocation> taken = unlocked(server);
        int tier = ProgressData.get(server).currentTier();
        List<Map.Entry<ResourceLocation, UpgradeDefinition>> pool = new ArrayList<>();
        for (Map.Entry<ResourceLocation, UpgradeDefinition> entry : UpgradeManager.all().entrySet())
            if (!taken.contains(entry.getKey()) && entry.getValue().requiresTier() <= tier)
                pool.add(entry);
        List<ResourceLocation> result = new ArrayList<>();
        while (result.size() < CHOICES && !pool.isEmpty()) {
            int total = pool.stream().mapToInt(e -> e.getValue().weight()).sum();
            int pick = random.nextInt(total);
            for (int i = 0; i < pool.size(); i++) {
                pick -= pool.get(i).getValue().weight();
                if (pick < 0) {
                    result.add(pool.remove(i).getKey());
                    break;
                }
            }
        }
        return result;
    }

    /** Elige una mejora: la guarda en el mundo, entrega sus items y avisa a todos. */
    public static boolean unlock(MinecraftServer server, ResourceLocation id, @Nullable ServerPlayer player) {
        UpgradeDefinition def = UpgradeManager.get(id);
        if (def == null || !ProgressData.get(server).addUpgrade(id))
            return false;
        if (def.type() == UpgradeDefinition.Type.ITEM && player != null)
            for (ItemStack stack : def.items())
                if (!player.getInventory().add(stack.copy()))
                    player.drop(stack.copy(), false);
        server.getPlayerList().broadcastSystemMessage(Component.translatable("creatisfactory.upgrade.unlocked",
                def.name().copy().withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GOLD), false);
        sync(server);
        return true;
    }

    public static void sync(MinecraftServer server) {
        CSPackets.sendToAll(server, new UpgradesPayload(List.copyOf(unlocked(server))));
    }

    public static void syncTo(ServerPlayer player) {
        if (player.getServer() != null)
            CSPackets.send(player, new UpgradesPayload(List.copyOf(unlocked(player.getServer()))));
    }

    public static final class ClientView {
        private static volatile Set<ResourceLocation> unlocked = Set.of();

        public static Set<ResourceLocation> get() {
            return unlocked;
        }

        public static void set(Set<ResourceLocation> value) {
            unlocked = value;
        }

        private ClientView() {
        }
    }

    private Upgrades() {
    }
}
