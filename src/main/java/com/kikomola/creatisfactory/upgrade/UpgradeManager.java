package com.kikomola.creatisfactory.upgrade;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.kikomola.creatisfactory.Creatisfactory;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Carga el pool de mejoras de {@code creatisfactory/upgrades}. */
public class UpgradeManager extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = Creatisfactory.ID + "/upgrades";
    private static final Gson GSON = new Gson();

    private static volatile Map<ResourceLocation, UpgradeDefinition> upgrades = Map.of();

    public UpgradeManager() {
        super(GSON, DIRECTORY);
    }

    public static Map<ResourceLocation, UpgradeDefinition> all() {
        return upgrades;
    }

    public static UpgradeDefinition get(ResourceLocation id) {
        return upgrades.get(id);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, UpgradeDefinition> loaded = new TreeMap<>();
        files.forEach((id, json) -> UpgradeDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> Creatisfactory.LOGGER.error("Mejora {} no es válida: {}", id, error))
                .ifPresent(def -> loaded.put(id, def)));
        upgrades = new LinkedHashMap<>(loaded);
        Creatisfactory.LOGGER.info("Cargadas {} mejoras de cilindros de memoria", upgrades.size());
    }
}
