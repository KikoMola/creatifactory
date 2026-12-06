package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlockEntity;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterRenderer;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public final class CSBlockEntities {
    public static final BlockEntityEntry<BeltCounterBlockEntity> BELT_COUNTER = Creatisfactory.REGISTRATE
            .blockEntity("belt_counter", BeltCounterBlockEntity::new)
            .validBlocks(CSBlocks.BELT_COUNTER)
            .renderer(() -> BeltCounterRenderer::new)
            .register();

    public static void register() {
    }

    private CSBlockEntities() {
    }
}
