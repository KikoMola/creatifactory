package com.kikomola.creatisfactory.content.fluidmeter;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;

/**
 * Caudalímetro: un tramo recto de tubería que mide cuánto fluido pasa por él (mB/min).
 * Se conecta con las tuberías de Create por sus dos extremos, como una tubería de cristal.
 */
public class FluidMeterBlock extends RotatedPillarBlock implements IBE<FluidMeterBlockEntity>, IAxisPipe, IWrenchable {
    private static final VoxelShape BODY = box(2, 2, 2, 14, 14, 14);

    public FluidMeterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.or(BODY, AllShapes.EIGHT_VOXEL_POLE.get(state.getValue(AXIS)));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && state != oldState)
            level.scheduleTick(pos, this, 1, TickPriority.HIGH);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block otherBlock, BlockPos neighborPos,
                                   boolean isMoving) {
        Direction d = FluidPropagator.validateNeighbourChange(state, level, pos, otherBlock, neighborPos, isMoving);
        if (d == null || d.getAxis() != state.getValue(AXIS))
            return;
        level.scheduleTick(pos, this, 1, TickPriority.HIGH);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        FluidPropagator.propagateChangedPipe(level, pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        boolean typeChanged = state.getBlock() != newState.getBlock();
        if (typeChanged && !level.isClientSide)
            FluidPropagator.propagateChangedPipe(level, pos, state);
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<FluidMeterBlockEntity> getBlockEntityClass() {
        return FluidMeterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FluidMeterBlockEntity> getBlockEntityType() {
        return CSBlockEntities.FLUID_METER.get();
    }
}
