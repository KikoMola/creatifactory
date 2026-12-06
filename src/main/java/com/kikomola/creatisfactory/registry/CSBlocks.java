package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.data.TagGen;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.core.Direction;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class CSBlocks {
    public static final BlockEntry<BeltCounterBlock> BELT_COUNTER = Creatisfactory.REGISTRATE
            .block("belt_counter", BeltCounterBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.STONE).sound(SoundType.STONE).noOcclusion())
            .transform(TagGen.pickaxeOnly())
            .transform(DisplaySource.displaySource(CSDisplaySources.BELT_COUNTER))
            .blockstate((ctx, prov) -> prov.getVariantBuilder(ctx.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(prov.models().getExistingFile(Creatisfactory.asResource("block/belt_counter")))
                    .rotationY(state.getValue(BeltCounterBlock.HORIZONTAL_AXIS) == Direction.Axis.X ? 0 : 90)
                    .build()))
            .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ctx.get())
                    .requires(AllBlocks.ANDESITE_TUNNEL)
                    .requires(CSItems.BALL_BEARING)
                    .requires(AllItems.ELECTRON_TUBE)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Belt Counter")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/belt_counter")))
            .build()
            .register();

    public static void register() {
    }

    private CSBlocks() {
    }
}
