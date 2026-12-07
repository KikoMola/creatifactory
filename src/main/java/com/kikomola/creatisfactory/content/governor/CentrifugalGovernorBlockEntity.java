package com.kikomola.creatisfactory.content.governor;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Overclock: la máquina de salida gira al doble (y por tanto consume el doble de estrés según Create) y el propio
 * regulador añade su impacto, definido en {@link #STRESS_IMPACT}.
 */
public class CentrifugalGovernorBlockEntity extends SplitShaftBlockEntity {
    public static final float MULTIPLIER = 2;
    public static final double STRESS_IMPACT = 4;

    public CentrifugalGovernorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (hasSource() && face != getSourceFacing())
            return MULTIPLIER;
        return 1;
    }
}
