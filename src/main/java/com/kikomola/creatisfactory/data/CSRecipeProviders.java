package com.kikomola.creatisfactory.data;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.api.data.recipe.PolishingRecipeGen;
import com.simibubi.create.api.data.recipe.PressingRecipeGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/** Recetas de máquinas de Create (prensado, lijado...) generadas con la API de datagen de Create. */
public final class CSRecipeProviders {
    public static void addAll(DataGenerator generator, PackOutput output,
                              CompletableFuture<HolderLookup.Provider> lookup, boolean run) {
        generator.addProvider(run, new Pressing(output, lookup));
        generator.addProvider(run, new Polishing(output, lookup));
    }

    static class Pressing extends PressingRecipeGen {
        GeneratedRecipe UNPOLISHED_BALL_BEARING = create("unpolished_ball_bearing", b -> b
                .require(Items.IRON_NUGGET)
                .output(CSItems.UNPOLISHED_BALL_BEARING.get()));

        Pressing(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, Creatisfactory.ID);
        }
    }

    static class Polishing extends PolishingRecipeGen {
        GeneratedRecipe BALL_BEARING = create("ball_bearing", b -> b
                .require(CSItems.UNPOLISHED_BALL_BEARING.get())
                .output(CSItems.BALL_BEARING.get()));

        Polishing(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, Creatisfactory.ID);
        }
    }

    private CSRecipeProviders() {
    }
}
