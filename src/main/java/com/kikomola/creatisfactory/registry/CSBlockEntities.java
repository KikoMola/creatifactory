package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlockEntity;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterRenderer;
import com.kikomola.creatisfactory.content.milestone.MilestoneTableBlockEntity;
import com.kikomola.creatisfactory.content.milestone.MilestoneTableRenderer;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public final class CSBlockEntities {
    public static final BlockEntityEntry<BeltCounterBlockEntity> BELT_COUNTER = Creatisfactory.REGISTRATE
            .blockEntity("belt_counter", BeltCounterBlockEntity::new)
            .validBlocks(CSBlocks.BELT_COUNTER)
            .renderer(() -> BeltCounterRenderer::new)
            .register();

    public static final BlockEntityEntry<MilestoneTableBlockEntity> MILESTONE_TABLE = Creatisfactory.REGISTRATE
            .blockEntity("milestone_table", MilestoneTableBlockEntity::new)
            .validBlocks(CSBlocks.MILESTONE_TABLE)
            .renderer(() -> MilestoneTableRenderer::new)
            .register();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(CSBlockEntities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MILESTONE_TABLE.get(),
                (be, side) -> be.getItemHandler());
    }

    private CSBlockEntities() {
    }
}
