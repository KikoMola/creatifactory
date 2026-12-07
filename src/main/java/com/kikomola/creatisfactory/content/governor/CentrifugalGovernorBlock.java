package com.kikomola.creatisfactory.content.governor;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Regulador centrífugo: duplica la velocidad hacia el lado que no trae la fuerza, a cambio de estrés extra. */
public class CentrifugalGovernorBlock extends AbstractEncasedShaftBlock implements IBE<CentrifugalGovernorBlockEntity> {
    public CentrifugalGovernorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<CentrifugalGovernorBlockEntity> getBlockEntityClass() {
        return CentrifugalGovernorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CentrifugalGovernorBlockEntity> getBlockEntityType() {
        return CSBlockEntities.CENTRIFUGAL_GOVERNOR.get();
    }
}
