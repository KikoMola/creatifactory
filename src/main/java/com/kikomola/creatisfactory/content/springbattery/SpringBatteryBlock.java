package com.kikomola.creatisfactory.content.springbattery;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Batería de muelle: se apila en columna (eje vertical) y la columna entera actúa como una sola batería.
 * El bloque de abajo es el que carga y descarga.
 */
public class SpringBatteryBlock extends KineticBlock implements IBE<SpringBatteryBlockEntity> {
    public SpringBatteryBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == Direction.Axis.Y;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        // Si se rompe el bloque de abajo, la energía pasa al siguiente de la columna
        if (!level.isClientSide && !state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof SpringBatteryBlockEntity be && be.isActiveBuffer()
                && level.getBlockEntity(pos.above()) instanceof SpringBatteryBlockEntity above)
            above.inheritEnergy(be.getStoredEnergy(), be.getHeight() - 1);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<SpringBatteryBlockEntity> getBlockEntityClass() {
        return SpringBatteryBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SpringBatteryBlockEntity> getBlockEntityType() {
        return CSBlockEntities.SPRING_BATTERY.get();
    }
}
