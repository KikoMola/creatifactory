package com.kikomola.creatisfactory.progress;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.kikomola.creatisfactory.Creatisfactory;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Carga los tiers de {@code data/<namespace>/creatisfactory/tiers/*.json}. Si dos archivos definen el
 * mismo número de tier gana el último en cargarse, así un datapack puede reemplazar uno sin tocar el resto.
 */
public class TierManager extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = Creatisfactory.ID + "/tiers";
    private static final Gson GSON = new Gson();

    private static volatile List<TierDefinition> tiers = List.of();

    public TierManager() {
        super(GSON, DIRECTORY);
    }

    /** Tiers cargados en el servidor, ordenados por número. */
    public static List<TierDefinition> tiers() {
        return tiers;
    }

    /** Solo para pruebas: reemplaza los tiers cargados. */
    public static void setForTesting(List<TierDefinition> definitions) {
        tiers = definitions.stream().sorted(Comparator.comparingInt(TierDefinition::tier)).toList();
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        TreeMap<Integer, TierDefinition> byNumber = new TreeMap<>();
        files.forEach((id, json) -> TierDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> Creatisfactory.LOGGER.error("Tier {} no es válido: {}", id, error))
                .ifPresent(tier -> {
                    TierDefinition previous = byNumber.put(tier.tier(), tier);
                    if (previous != null)
                        Creatisfactory.LOGGER.info("El tier {} de {} reemplaza a otro con el mismo número", tier.tier(), id);
                }));
        tiers = List.copyOf(byNumber.values());
        Creatisfactory.LOGGER.info("Cargados {} tiers de progresión", tiers.size());
    }
}
