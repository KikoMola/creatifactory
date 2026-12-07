package com.kikomola.creatisfactory.data;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.data.recipe.MixingRecipeGen;
import com.simibubi.create.api.data.recipe.PolishingRecipeGen;
import com.simibubi.create.api.data.recipe.SequencedAssemblyRecipeGen;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.world.level.material.Fluids;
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
        generator.addProvider(run, new Mixing(output, lookup));
        generator.addProvider(run, new Assembly(output, lookup));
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

        GeneratedRecipe POLISHED_LENS = create("polished_lens", b -> b
                .require(CSItems.OPTICAL_GLASS.get())
                .output(CSItems.POLISHED_LENS.get()));

        Polishing(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, Creatisfactory.ID);
        }
    }

    static class Mixing extends MixingRecipeGen {
        GeneratedRecipe STEEL_INGOT = create("steel_ingot", b -> b
                .require(Items.IRON_INGOT)
                .require(Items.COAL)
                .require(Items.COAL)
                .output(CSItems.STEEL_INGOT.get())
                .requiresHeat(HeatCondition.HEATED));

        GeneratedRecipe OPTICAL_GLASS = create("optical_glass", b -> b
                .require(net.minecraft.tags.ItemTags.SAND)
                .require(net.minecraft.tags.ItemTags.SAND)
                .require(Items.QUARTZ)
                .output(CSItems.OPTICAL_GLASS.get(), 2)
                .requiresHeat(HeatCondition.HEATED));

        GeneratedRecipe CELESTIAL_ALLOY = create("celestial_alloy", b -> b
                .require(CSItems.METEORIC_IRON.get())
                .require(CSItems.METEORIC_IRON.get())
                .require(Items.GOLD_INGOT)
                .require(Items.AMETHYST_SHARD)
                .output(CSItems.CELESTIAL_ALLOY.get())
                .requiresHeat(HeatCondition.SUPERHEATED));

        Mixing(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, Creatisfactory.ID);
        }
    }

    static class Assembly extends SequencedAssemblyRecipeGen {
        /** Prensar dos veces el acero y templarlo en agua. */
        GeneratedRecipe TEMPERED_SPRING = create("tempered_spring", b -> b
                .require(CSItems.STEEL_INGOTS)
                .transitionTo(CSItems.INCOMPLETE_TEMPERED_SPRING.get())
                .addOutput(CSItems.TEMPERED_SPRING.get(), 1)
                .loops(2)
                .addStep(PressingRecipe::new, rb -> rb)
                .addStep(PressingRecipe::new, rb -> rb)
                .addStep(FillingRecipe::new, rb -> rb.require(Fluids.WATER, 250)));

        /** Un engranaje de Create recubierto de acero, tallado y prensado. */
        GeneratedRecipe PRECISION_GEAR = create("precision_gear", b -> b
                .require(AllBlocks.COGWHEEL.get())
                .transitionTo(CSItems.INCOMPLETE_PRECISION_GEAR.get())
                .addOutput(CSItems.PRECISION_GEAR.get(), 1)
                .loops(2)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.STEEL_INGOTS))
                .addStep(CuttingRecipe::new, rb -> rb)
                .addStep(PressingRecipe::new, rb -> rb));

        /** Engranajes del Astrolabio: el engranaje grande de Create forrado de acero o de latón y oro. */
        GeneratedRecipe LARGE_STEEL_COGWHEEL = create("large_steel_cogwheel", b -> b
                .require(AllBlocks.LARGE_COGWHEEL.get())
                .transitionTo(CSItems.INCOMPLETE_LARGE_STEEL_COGWHEEL.get())
                .addOutput(CSItems.LARGE_STEEL_COGWHEEL.get(), 1)
                .loops(1)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.STEEL_INGOTS))
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.PRECISION_GEAR.get()))
                .addStep(PressingRecipe::new, rb -> rb));

        GeneratedRecipe LARGE_BRASS_COGWHEEL = create("large_brass_cogwheel", b -> b
                .require(AllBlocks.LARGE_COGWHEEL.get())
                .transitionTo(CSItems.INCOMPLETE_LARGE_BRASS_COGWHEEL.get())
                .addOutput(CSItems.LARGE_BRASS_COGWHEEL.get(), 1)
                .loops(1)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(com.simibubi.create.AllItems.BRASS_SHEET.get()))
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(com.simibubi.create.AllItems.GOLDEN_SHEET.get()))
                .addStep(PressingRecipe::new, rb -> rb));

        /** La lente del telescopio: lentes pulidas montadas en un marco de latón. */
        GeneratedRecipe MAIN_LENS = create("main_lens", b -> b
                .require(CSItems.POLISHED_LENS.get())
                .transitionTo(CSItems.INCOMPLETE_MAIN_LENS.get())
                .addOutput(CSItems.MAIN_LENS.get(), 1)
                .loops(4)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.POLISHED_LENS.get()))
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(com.simibubi.create.AllItems.BRASS_SHEET.get()))
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.PRECISION_GEAR.get()))
                .addStep(PressingRecipe::new, rb -> rb));

        /** El núcleo que enciende el Astrolabio. */
        GeneratedRecipe CELESTIAL_CORE = create("celestial_core", b -> b
                .require(CSItems.CELESTIAL_ALLOY.get())
                .transitionTo(CSItems.INCOMPLETE_CELESTIAL_CORE.get())
                .addOutput(CSItems.CELESTIAL_CORE.get(), 1)
                .loops(6)
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.CELESTIAL_ALLOY.get()))
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(com.simibubi.create.AllItems.PRECISION_MECHANISM.get()))
                .addStep(DeployerApplicationRecipe::new, rb -> rb.require(CSItems.PUNCHED_CARD.get()))
                .addStep(FillingRecipe::new, rb -> rb.require(Fluids.LAVA, 250))
                .addStep(PressingRecipe::new, rb -> rb));

        Assembly(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup, Creatisfactory.ID);
        }
    }

    private CSRecipeProviders() {
    }
}
