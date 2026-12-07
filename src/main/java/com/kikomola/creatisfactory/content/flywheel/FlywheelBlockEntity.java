package com.kikomola.creatisfactory.content.flywheel;

import com.kikomola.creatisfactory.content.energy.StressBufferBlockEntity;
import com.kikomola.creatisfactory.content.monitor.SensorFrequencySlot;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class FlywheelBlockEntity extends StressBufferBlockEntity {
    public static final float CAPACITY = 16_000;
    public static final float MAX_CHARGE = 1024;
    public static final float MAX_DISCHARGE = 2048;

    public FlywheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float maxCharge() {
        return MAX_CHARGE;
    }

    @Override
    protected float maxDischarge() {
        return MAX_DISCHARGE;
    }

    @Override
    public float getEnergyCapacity() {
        return CAPACITY * com.kikomola.creatisfactory.upgrade.Upgrades.modifier(level, "buffer_capacity");
    }

    @Override
    protected ValueBoxTransform.Dual linkSlot(boolean first) {
        return new SensorFrequencySlot(first, FlywheelBlockEntity::slotFace,
                state -> state.getValue(RotatedPillarKineticBlock.AXIS), 3f, .35f);
    }

    private static Direction slotFace(BlockState state) {
        return state.getValue(RotatedPillarKineticBlock.AXIS) == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }
}
