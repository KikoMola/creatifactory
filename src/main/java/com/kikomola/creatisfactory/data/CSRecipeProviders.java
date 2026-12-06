package com.kikomola.creatisfactory.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

/** Recetas de máquinas de Create (prensado, lijado...) generadas con la API de datagen de Create. */
public final class CSRecipeProviders {
    public static void addAll(DataGenerator generator, PackOutput output,
                              CompletableFuture<HolderLookup.Provider> lookup, boolean run) {
    }

    private CSRecipeProviders() {
    }
}
