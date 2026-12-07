package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlock;
import com.kikomola.creatisfactory.content.controldisplay.ControlDisplayBlock;
import com.kikomola.creatisfactory.content.analyzer.CylinderAnalyzerBlock;
import com.kikomola.creatisfactory.content.astrolabe.AstrolabeTerminalBlock;
import com.kikomola.creatisfactory.content.cardpunch.CardPunchBlock;
import com.kikomola.creatisfactory.content.meteor.MeteorDetectorBlock;
import com.kikomola.creatisfactory.content.logistics.PriorityMergerBlock;
import com.kikomola.creatisfactory.content.logistics.ProportionalSplitterBlock;
import com.kikomola.creatisfactory.content.fluidmeter.FluidMeterBlock;
import com.kikomola.creatisfactory.content.governor.CentrifugalGovernorBlock;
import com.kikomola.creatisfactory.content.governor.CentrifugalGovernorBlockEntity;
import com.kikomola.creatisfactory.content.flywheel.FlywheelBlock;
import com.kikomola.creatisfactory.content.priorityclutch.PriorityClutchBlock;
import com.kikomola.creatisfactory.content.springbattery.SpringBatteryBlock;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;
import com.kikomola.creatisfactory.content.milestone.MilestoneTableBlock;
import com.kikomola.creatisfactory.content.networkmonitor.NetworkMonitorBlock;
import com.kikomola.creatisfactory.content.storagesensor.StorageSensorBlock;
import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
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

    public static final BlockEntry<MilestoneTableBlock> MILESTONE_TABLE = Creatisfactory.REGISTRATE
            .block("milestone_table", MilestoneTableBlock::new)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.STONE).sound(SoundType.WOOD).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .blockstate((ctx, prov) -> prov.horizontalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/milestone_table"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern("BPB")
                    .pattern("ACA")
                    .define('B', Items.BOOK)
                    .define('P', Items.PAPER)
                    .define('A', AllItems.ANDESITE_ALLOY)
                    .define('C', AllBlocks.ANDESITE_CASING)
                    .unlockedBy("has_andesite_casing", RegistrateRecipeProvider.has(AllBlocks.ANDESITE_CASING))
                    .save(prov))
            .lang("Milestone Table")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/milestone_table")))
            .build()
            .register();

    public static final BlockEntry<FluidMeterBlock> FLUID_METER = Creatisfactory.REGISTRATE
            .block("fluid_meter", FluidMeterBlock::new)
            .initialProperties(SharedProperties::copperMetal)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).noOcclusion())
            .transform(TagGen.pickaxeOnly())
            .transform(DisplaySource.displaySource(CSDisplaySources.SENSOR))
            .blockstate((ctx, prov) -> axisBlock(ctx, prov, "fluid_meter"))
            .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ctx.get())
                    .requires(AllBlocks.FLUID_PIPE)
                    .requires(AllBlocks.COPPER_CASING)
                    .requires(CSItems.BALL_BEARING)
                    .requires(AllItems.ELECTRON_TUBE)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Fluid Meter")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/fluid_meter")))
            .build()
            .register();

    public static final BlockEntry<NetworkMonitorBlock> NETWORK_MONITOR = Creatisfactory.REGISTRATE
            .block("network_monitor", NetworkMonitorBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .transform(DisplaySource.displaySource(CSDisplaySources.SENSOR))
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> 0))
            .blockstate((ctx, prov) -> axisBlock(ctx, prov, "network_monitor"))
            .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ctx.get())
                    .requires(AllBlocks.BRASS_CASING)
                    .requires(AllBlocks.SHAFT)
                    .requires(CSItems.BALL_BEARING)
                    .requires(AllItems.ELECTRON_TUBE)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Network Monitor")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/network_monitor_item")))
            .build()
            .register();

    public static final BlockEntry<StorageSensorBlock> STORAGE_SENSOR = Creatisfactory.REGISTRATE
            .block("storage_sensor", StorageSensorBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .transform(DisplaySource.displaySource(CSDisplaySources.SENSOR))
            .blockstate((ctx, prov) -> prov.directionalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/storage_sensor"))))
            .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ctx.get())
                    .requires(AllItems.BRASS_SHEET)
                    .requires(Items.COMPARATOR)
                    .requires(CSItems.BALL_BEARING)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Storage Sensor")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/storage_sensor")))
            .build()
            .register();

    public static final BlockEntry<ControlDisplayBlock> CONTROL_DISPLAY = Creatisfactory.REGISTRATE
            .block("control_display", ControlDisplayBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).noOcclusion().lightLevel(s -> 4))
            .transform(TagGen.axeOrPickaxe())
            .blockstate((ctx, prov) -> prov.horizontalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/control_display"))))
            .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ctx.get(), 2)
                    .requires(AllBlocks.BRASS_CASING)
                    .requires(AllItems.ELECTRON_TUBE)
                    .requires(Items.GLASS_PANE)
                    .requires(Items.GLASS_PANE)
                    .requires(CSItems.BALL_BEARING)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Control Display")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/control_display")))
            .build()
            .register();

    public static final BlockEntry<FlywheelBlock> FLYWHEEL = Creatisfactory.REGISTRATE
            .block("flywheel", FlywheelBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.STONE).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .transform(DisplaySource.displaySource(CSDisplaySources.SENSOR))
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> 0))
            .blockstate((ctx, prov) -> axisBlock(ctx, prov, "flywheel"))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern(" I ")
                    .pattern("BCB")
                    .pattern(" S ")
                    .define('I', Items.IRON_BLOCK)
                    .define('B', CSItems.BALL_BEARING)
                    .define('C', AllBlocks.ANDESITE_CASING)
                    .define('S', AllBlocks.SHAFT)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Inertia Flywheel")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/flywheel_item")))
            .build()
            .register();

    public static final BlockEntry<SpringBatteryBlock> SPRING_BATTERY = Creatisfactory.REGISTRATE
            .block("spring_battery", SpringBatteryBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .transform(DisplaySource.displaySource(CSDisplaySources.SENSOR))
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> 0))
            .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/spring_battery"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern("TST")
                    .pattern("TCT")
                    .pattern("TST")
                    .define('T', CSItems.TEMPERED_SPRING)
                    .define('S', AllBlocks.SHAFT)
                    .define('C', AllBlocks.BRASS_CASING)
                    .unlockedBy("has_tempered_spring", RegistrateRecipeProvider.has(CSItems.TEMPERED_SPRING))
                    .save(prov))
            .lang("Spring Battery")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/spring_battery_item")))
            .build()
            .register();

    public static final BlockEntry<PriorityClutchBlock> PRIORITY_CLUTCH = Creatisfactory.REGISTRATE
            .block("priority_clutch", PriorityClutchBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.PODZOL).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> 0))
            .blockstate((ctx, prov) -> prov.getVariantBuilder(ctx.get()).forAllStates(state -> {
                Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
                String model = state.getValue(GearshiftBlock.POWERED) ? "block/priority_clutch_powered" : "block/priority_clutch";
                return ConfiguredModel.builder()
                        .modelFile(prov.models().getExistingFile(Creatisfactory.asResource(model)))
                        .rotationX(axis == Direction.Axis.Y ? 0 : 90)
                        .rotationY(axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0)
                        .build();
            }))
            .recipe((ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ctx.get())
                    .requires(AllBlocks.CLUTCH)
                    .requires(AllItems.ELECTRON_TUBE)
                    .requires(CSItems.BALL_BEARING)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Priority Clutch")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/priority_clutch_item")))
            .build()
            .register();

    public static final BlockEntry<CylinderAnalyzerBlock> CYLINDER_ANALYZER = Creatisfactory.REGISTRATE
            .block("cylinder_analyzer", CylinderAnalyzerBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> 8))
            .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/cylinder_analyzer"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern("GEG")
                    .pattern("BCB")
                    .pattern(" S ")
                    .define('G', Items.GLASS_PANE)
                    .define('E', AllItems.ELECTRON_TUBE)
                    .define('B', CSItems.BALL_BEARING)
                    .define('C', AllBlocks.BRASS_CASING)
                    .define('S', AllBlocks.SHAFT)
                    .unlockedBy("has_ball_bearing", RegistrateRecipeProvider.has(CSItems.BALL_BEARING))
                    .save(prov))
            .lang("Cylinder Analyzer")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/cylinder_analyzer")))
            .build()
            .register();

    public static final BlockEntry<CentrifugalGovernorBlock> CENTRIFUGAL_GOVERNOR = Creatisfactory.REGISTRATE
            .block("centrifugal_governor", CentrifugalGovernorBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> CentrifugalGovernorBlockEntity.STRESS_IMPACT))
            .blockstate((ctx, prov) -> prov.getVariantBuilder(ctx.get()).forAllStates(state -> {
                Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
                return ConfiguredModel.builder()
                        .modelFile(prov.models().getExistingFile(Creatisfactory.asResource("block/centrifugal_governor")))
                        .rotationX(axis == Direction.Axis.Y ? 0 : 90)
                        .rotationY(axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0)
                        .build();
            }))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern(" P ")
                    .pattern("GCG")
                    .pattern(" P ")
                    .define('P', CSItems.PRECISION_GEAR)
                    .define('G', Items.GOLD_INGOT)
                    .define('C', AllBlocks.BRASS_CASING)
                    .unlockedBy("has_precision_gear", RegistrateRecipeProvider.has(CSItems.PRECISION_GEAR))
                    .save(prov))
            .lang("Centrifugal Governor")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/centrifugal_governor_item")))
            .build()
            .register();

    public static final BlockEntry<AstrolabeTerminalBlock> ASTROLABE_TERMINAL = Creatisfactory.REGISTRATE
            .block("astrolabe_terminal", AstrolabeTerminalBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion().lightLevel(s -> 6))
            .transform(TagGen.axeOrPickaxe())
            .blockstate((ctx, prov) -> prov.horizontalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/astrolabe_terminal"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern("GKG")
                    .pattern("BCB")
                    .pattern("BBB")
                    .define('G', Items.GLASS_PANE)
                    .define('K', Items.CLOCK)
                    .define('C', Items.COMPASS)
                    .define('B', AllBlocks.BRASS_CASING)
                    .unlockedBy("has_brass_casing", RegistrateRecipeProvider.has(AllBlocks.BRASS_CASING))
                    .save(prov))
            .lang("Astrolabe Terminal")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/astrolabe_terminal")))
            .build()
            .register();

    public static final BlockEntry<CardPunchBlock> CARD_PUNCH = Creatisfactory.REGISTRATE
            .block("card_punch", CardPunchBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .onRegister(b -> BlockStressValues.IMPACTS.register(b, () -> 4))
            .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/card_punch"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern(" I ")
                    .pattern("MCM")
                    .pattern(" S ")
                    .define('I', AllItems.IRON_SHEET)
                    .define('M', AllItems.PRECISION_MECHANISM)
                    .define('C', AllBlocks.BRASS_CASING)
                    .define('S', AllBlocks.SHAFT)
                    .unlockedBy("has_precision_mechanism", RegistrateRecipeProvider.has(AllItems.PRECISION_MECHANISM))
                    .save(prov))
            .lang("Card Punch")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/card_punch")))
            .build()
            .register();

    /** Lo que deja un meteorito en el fondo del cráter: suelta 1-3 de hierro meteórico (fortuna y toque de seda). */
    public static final BlockEntry<Block> METEORITE_FRAGMENT = Creatisfactory.REGISTRATE
            .block("meteorite_fragment", Block::new)
            .initialProperties(() -> net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(5, 9).lightLevel(s -> 3).requiresCorrectToolForDrops())
            .transform(TagGen.pickaxeOnly())
            .tag(net.minecraft.tags.BlockTags.NEEDS_IRON_TOOL)
            .loot((lt, b) -> lt.add(b, lt.createSilkTouchDispatchTable(b, lt.applyExplosionDecay(b,
                    net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(CSItems.METEORIC_IRON.get())
                            .apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(
                                    net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(1, 3)))
                            .apply(net.minecraft.world.level.storage.loot.functions.ApplyBonusCount.addOreBonusCount(
                                    lt.getRegistries().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                                            .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE)))))))
            .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/meteorite_fragment"))))
            .lang("Meteorite Fragment")
            .simpleItem()
            .register();

    public static final BlockEntry<MeteorDetectorBlock> METEOR_DETECTOR = Creatisfactory.REGISTRATE
            .block("meteor_detector", MeteorDetectorBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).lightLevel(s -> 4))
            .transform(TagGen.axeOrPickaxe())
            .blockstate((ctx, prov) -> prov.horizontalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/meteor_detector"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ctx.get())
                    .pattern(" L ")
                    .pattern("BCB")
                    .pattern("BRB")
                    .define('L', CSItems.POLISHED_LENS)
                    .define('C', Items.COMPASS)
                    .define('R', Items.REDSTONE)
                    .define('B', AllBlocks.BRASS_CASING)
                    .unlockedBy("has_polished_lens", RegistrateRecipeProvider.has(CSItems.POLISHED_LENS))
                    .save(prov))
            .lang("Meteor Detector")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/meteor_detector")))
            .build()
            .register();

    public static final BlockEntry<ProportionalSplitterBlock> PROPORTIONAL_SPLITTER = Creatisfactory.REGISTRATE
            .block("proportional_splitter", ProportionalSplitterBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .blockstate((ctx, prov) -> prov.horizontalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/proportional_splitter"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern(" T ")
                    .pattern("TCT")
                    .pattern(" E ")
                    .define('T', AllBlocks.ANDESITE_TUNNEL)
                    .define('C', AllBlocks.BRASS_CASING)
                    .define('E', AllItems.ELECTRON_TUBE)
                    .unlockedBy("has_brass_casing", RegistrateRecipeProvider.has(AllBlocks.BRASS_CASING))
                    .save(prov))
            .lang("Proportional Splitter")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/proportional_splitter")))
            .build()
            .register();

    public static final BlockEntry<PriorityMergerBlock> PRIORITY_MERGER = Creatisfactory.REGISTRATE
            .block("priority_merger", PriorityMergerBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion())
            .transform(TagGen.axeOrPickaxe())
            .blockstate((ctx, prov) -> prov.horizontalBlock(ctx.get(),
                    prov.models().getExistingFile(Creatisfactory.asResource("block/priority_merger"))))
            .recipe((ctx, prov) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                    .pattern(" M ")
                    .pattern("TCT")
                    .pattern(" T ")
                    .define('M', AllItems.PRECISION_MECHANISM)
                    .define('T', AllBlocks.ANDESITE_TUNNEL)
                    .define('C', AllBlocks.BRASS_CASING)
                    .unlockedBy("has_precision_mechanism", RegistrateRecipeProvider.has(AllItems.PRECISION_MECHANISM))
                    .save(prov))
            .lang("Priority Merger")
            .item()
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), Creatisfactory.asResource("block/priority_merger")))
            .build()
            .register();

    /** Bloque con eje (X, Y, Z) cuyo modelo base va a lo largo de Z. */
    private static <T extends Block> void axisBlock(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, String model) {
        prov.getVariantBuilder(ctx.get()).forAllStates(state -> {
            Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
            return ConfiguredModel.builder()
                    .modelFile(prov.models().getExistingFile(Creatisfactory.asResource("block/" + model)))
                    .rotationX(axis == Direction.Axis.Y ? 90 : 0)
                    .rotationY(axis == Direction.Axis.X ? 90 : 0)
                    .build();
        });
    }

    public static void register() {
    }

    private CSBlocks() {
    }
}
