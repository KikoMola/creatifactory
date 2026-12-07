package com.kikomola.creatisfactory.progress;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** Progreso de la partida, compartido por todo el mundo. Se guarda en {@code data/creatisfactory_progress.dat}. */
public class ProgressData extends SavedData {
    public static final String NAME = "creatisfactory_progress";
    private static final Factory<ProgressData> FACTORY = new Factory<>(ProgressData::new, ProgressData::load);

    int currentTier;
    int phase;
    final Map<Integer, Integer> delivered = new HashMap<>();
    /** Entregas de la fase del Astrolabio en curso, por índice. */
    final Map<Integer, Integer> phaseDelivered = new HashMap<>();
    /** Mejoras de cilindros de memoria elegidas. */
    final java.util.Set<net.minecraft.resources.ResourceLocation> upgrades = new java.util.LinkedHashSet<>();

    public static ProgressData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    private static ProgressData load(CompoundTag tag, HolderLookup.Provider registries) {
        ProgressData data = new ProgressData();
        data.currentTier = tag.getInt("Tier");
        data.phase = tag.getInt("Phase");
        readMap(tag.getCompound("Delivered"), data.delivered);
        readMap(tag.getCompound("PhaseDelivered"), data.phaseDelivered);
        for (net.minecraft.nbt.Tag id : tag.getList("Upgrades", net.minecraft.nbt.Tag.TAG_STRING)) {
            net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(id.getAsString());
            if (rl != null)
                data.upgrades.add(rl);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Tier", currentTier);
        tag.putInt("Phase", phase);
        tag.put("Delivered", writeMap(delivered));
        tag.put("PhaseDelivered", writeMap(phaseDelivered));
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (net.minecraft.resources.ResourceLocation id : upgrades)
            list.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
        tag.put("Upgrades", list);
        return tag;
    }

    private static void readMap(CompoundTag tag, Map<Integer, Integer> into) {
        for (String key : tag.getAllKeys()) {
            try {
                into.put(Integer.parseInt(key), tag.getInt(key));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static CompoundTag writeMap(Map<Integer, Integer> map) {
        CompoundTag tag = new CompoundTag();
        map.forEach((k, v) -> tag.putInt(String.valueOf(k), v));
        return tag;
    }

    public int currentTier() {
        return currentTier;
    }

    public int phase() {
        return phase;
    }

    public java.util.Set<net.minecraft.resources.ResourceLocation> upgrades() {
        return java.util.Set.copyOf(upgrades);
    }

    /** Devuelve false si ya estaba elegida. */
    public boolean addUpgrade(net.minecraft.resources.ResourceLocation id) {
        boolean added = upgrades.add(id);
        if (added)
            setDirty();
        return added;
    }

    /** Solo para pruebas y comandos. */
    public void removeUpgrade(net.minecraft.resources.ResourceLocation id) {
        if (upgrades.remove(id))
            setDirty();
    }

    public Map<Integer, Integer> phaseDelivered() {
        return Map.copyOf(phaseDelivered);
    }
}
