package com.kikomola.creatisfactory.content.networkmonitor;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Monitor de red: un eje dentro de una carcasa de latón que lee la red cinética a la que pertenece. */
public class NetworkMonitorBlock extends RotatedPillarKineticBlock implements IBE<NetworkMonitorBlockEntity> {
    public NetworkMonitorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Class<NetworkMonitorBlockEntity> getBlockEntityClass() {
        return NetworkMonitorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NetworkMonitorBlockEntity> getBlockEntityType() {
        return CSBlockEntities.NETWORK_MONITOR.get();
    }
}
