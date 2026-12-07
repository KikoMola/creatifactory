package com.kikomola.creatisfactory.progress;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.kikomola.creatisfactory.Creatisfactory;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Carga las fases del Astrolabio de {@code creatisfactory/phases}. */
public class PhaseManager extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = Creatisfactory.ID + "/phases";
    private static final Gson GSON = new Gson();

    private static volatile List<PhaseDefinition> phases = List.of();

    public PhaseManager() {
        super(GSON, DIRECTORY);
    }

    public static List<PhaseDefinition> phases() {
        return phases;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        TreeMap<Integer, PhaseDefinition> byNumber = new TreeMap<>();
        files.forEach((id, json) -> PhaseDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> Creatisfactory.LOGGER.error("Fase {} no es válida: {}", id, error))
                .ifPresent(phase -> byNumber.put(phase.phase(), phase)));
        phases = List.copyOf(byNumber.values());
        Creatisfactory.LOGGER.info("Cargadas {} fases del Astrolabio", phases.size());
    }
}
