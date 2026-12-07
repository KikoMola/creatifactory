package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.tablet.EngineersTabletItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class CSItems {
    /** Paso intermedio: pepita de hierro prensada, antes de lijarla. */
    public static final ItemEntry<Item> UNPOLISHED_BALL_BEARING = Creatisfactory.REGISTRATE
            .item("unpolished_ball_bearing", Item::new)
            .lang("Unpolished Ball Bearing")
            .register();

    public static final ItemEntry<Item> BALL_BEARING = Creatisfactory.REGISTRATE
            .item("ball_bearing", Item::new)
            .lang("Ball Bearing")
            .register();

    public static final TagKey<Item> STEEL_INGOTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"));
    public static final TagKey<Item> INGOTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots"));

    public static final ItemEntry<Item> STEEL_INGOT = Creatisfactory.REGISTRATE
            .item("steel_ingot", Item::new)
            .tag(STEEL_INGOTS, INGOTS)
            .lang("Steel Ingot")
            .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_TEMPERED_SPRING = Creatisfactory.REGISTRATE
            .item("incomplete_tempered_spring", SequencedAssemblyItem::new)
            .lang("Incomplete Tempered Spring")
            .register();

    public static final ItemEntry<Item> TEMPERED_SPRING = Creatisfactory.REGISTRATE
            .item("tempered_spring", Item::new)
            .lang("Tempered Spring")
            .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_PRECISION_GEAR = Creatisfactory.REGISTRATE
            .item("incomplete_precision_gear", SequencedAssemblyItem::new)
            .lang("Incomplete Precision Gear")
            .register();

    public static final ItemEntry<Item> PRECISION_GEAR = Creatisfactory.REGISTRATE
            .item("precision_gear", Item::new)
            .lang("Precision Gear")
            .register();

    /** Engranajes del Astrolabio (fase 2): el engranaje grande de Create con otros materiales. */
    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_LARGE_STEEL_COGWHEEL = Creatisfactory.REGISTRATE
            .item("incomplete_large_steel_cogwheel", SequencedAssemblyItem::new)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), com.simibubi.create.Create.asResource("block/large_cogwheel")))
            .lang("Incomplete Large Steel Cogwheel")
            .register();

    public static final ItemEntry<Item> LARGE_STEEL_COGWHEEL = Creatisfactory.REGISTRATE
            .item("large_steel_cogwheel", Item::new)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), com.simibubi.create.Create.asResource("block/large_cogwheel"))
                    .texture("4", Creatisfactory.asResource("block/large_steel_cogwheel"))
                    .texture("particle", Creatisfactory.asResource("block/large_steel_cogwheel")))
            .lang("Large Steel Cogwheel")
            .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_LARGE_BRASS_COGWHEEL = Creatisfactory.REGISTRATE
            .item("incomplete_large_brass_cogwheel", SequencedAssemblyItem::new)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), com.simibubi.create.Create.asResource("block/large_cogwheel")))
            .lang("Incomplete Large Brass Cogwheel")
            .register();

    public static final ItemEntry<Item> LARGE_BRASS_COGWHEEL = Creatisfactory.REGISTRATE
            .item("large_brass_cogwheel", Item::new)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), com.simibubi.create.Create.asResource("block/large_cogwheel"))
                    .texture("4", Creatisfactory.asResource("block/large_brass_cogwheel"))
                    .texture("0", Creatisfactory.asResource("block/gold_cogwheel_axis"))
                    .texture("3", Creatisfactory.asResource("block/gold_axis_top"))
                    .texture("particle", Creatisfactory.asResource("block/large_brass_cogwheel")))
            .lang("Large Brass Cogwheel")
            .register();

    /** Se encuentra en estructuras; el Analizador de cilindros lo convierte en una mejora a elegir. */
    public static final ItemEntry<Item> MEMORY_CYLINDER = Creatisfactory.REGISTRATE
            .item("memory_cylinder", Item::new)
            .properties(p -> p.stacksTo(16).rarity(net.minecraft.world.item.Rarity.UNCOMMON))
            .lang("Memory Cylinder")
            .register();

    public static final ItemEntry<Item> PUNCHED_CARD = Creatisfactory.REGISTRATE
            .item("punched_card", Item::new)
            .lang("Punched Card")
            .register();

    public static final ItemEntry<Item> OPTICAL_GLASS = Creatisfactory.REGISTRATE
            .item("optical_glass", Item::new)
            .lang("Optical Glass")
            .register();

    public static final ItemEntry<Item> POLISHED_LENS = Creatisfactory.REGISTRATE
            .item("polished_lens", Item::new)
            .lang("Polished Lens")
            .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_MAIN_LENS = Creatisfactory.REGISTRATE
            .item("incomplete_main_lens", SequencedAssemblyItem::new)
            .lang("Incomplete Main Lens")
            .register();

    public static final ItemEntry<Item> MAIN_LENS = Creatisfactory.REGISTRATE
            .item("main_lens", Item::new)
            .properties(p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE))
            .lang("Main Lens")
            .register();

    public static final ItemEntry<Item> METEORIC_IRON = Creatisfactory.REGISTRATE
            .item("meteoric_iron", Item::new)
            .lang("Meteoric Iron")
            .register();

    public static final ItemEntry<Item> CELESTIAL_ALLOY = Creatisfactory.REGISTRATE
            .item("celestial_alloy", Item::new)
            .properties(p -> p.rarity(net.minecraft.world.item.Rarity.UNCOMMON))
            .lang("Celestial Alloy")
            .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_CELESTIAL_CORE = Creatisfactory.REGISTRATE
            .item("incomplete_celestial_core", SequencedAssemblyItem::new)
            .lang("Incomplete Celestial Core")
            .register();

    public static final ItemEntry<Item> CELESTIAL_CORE = Creatisfactory.REGISTRATE
            .item("celestial_core", Item::new)
            .properties(p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant())
            .lang("Celestial Core")
            .register();

    public static final ItemEntry<EngineersTabletItem> ENGINEERS_TABLET = Creatisfactory.REGISTRATE
            .item("engineers_tablet", EngineersTabletItem::new)
            .properties(p -> p.stacksTo(1))
            .lang("Engineer's Tablet")
            .register();

    public static void register() {
    }

    private CSItems() {
    }
}
