package com.kikomola.creatisfactory.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

/**
 * Proveedores de datagen propios. Registrate ya genera por su cuenta modelos, blockstates,
 * loot tables, el lang en_us y las recetas declaradas en los builders.
 */
public final class CSDatagen {
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new CSSpanishLangProvider(output));
        CSRecipeProviders.addAll(generator, output, lookup, event.includeServer());
    }

    private CSDatagen() {
    }
}
