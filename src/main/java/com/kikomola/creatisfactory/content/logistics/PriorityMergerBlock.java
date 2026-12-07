package com.kikomola.creatisfactory.content.logistics;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Fusionador con prioridad: entrada principal por detrás, secundarias por los lados, salida por delante. */
public class PriorityMergerBlock extends RouterBlock<PriorityMergerBlockEntity> {
    public PriorityMergerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<PriorityMergerBlockEntity> getBlockEntityClass() {
        return PriorityMergerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PriorityMergerBlockEntity> getBlockEntityType() {
        return CSBlockEntities.PRIORITY_MERGER.get();
    }
}
