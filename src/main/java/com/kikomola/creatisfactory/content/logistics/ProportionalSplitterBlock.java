package com.kikomola.creatisfactory.content.logistics;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Divisor proporcional: entra por detrás y reparte entre izquierda, frente y derecha según sus pesos. */
public class ProportionalSplitterBlock extends RouterBlock<ProportionalSplitterBlockEntity> {
    public ProportionalSplitterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<ProportionalSplitterBlockEntity> getBlockEntityClass() {
        return ProportionalSplitterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ProportionalSplitterBlockEntity> getBlockEntityType() {
        return CSBlockEntities.PROPORTIONAL_SPLITTER.get();
    }
}
