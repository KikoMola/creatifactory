package com.kikomola.creatisfactory.content.beltcounter;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Contador de cinta: se coloca sobre una cinta horizontal, como un túnel, y mide cuántos items
 * pasan por su segmento. {@link #HORIZONTAL_AXIS} es el eje de la cinta.
 */
public class BeltCounterBlock extends Block implements IBE<BeltCounterBlockEntity>, IWrenchable {
    public static final EnumProperty<Direction.Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    private static final VoxelShape SHAPE_X = Shapes.or(
            box(0, 0, 0, 16, 13, 2),
            box(0, 0, 14, 16, 13, 16),
            box(0, 13, 0, 16, 16, 16));
    private static final VoxelShape SHAPE_Z = Shapes.or(
            box(0, 0, 0, 2, 13, 16),
            box(14, 0, 0, 16, 13, 16),
            box(0, 13, 0, 16, 16, 16));

    public BeltCounterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_AXIS);
    }

    /** Cinta plana sobre la que se puede colocar un contador. */
    public static boolean isValidBelt(BlockState state) {
        return AllBlocks.BELT.has(state) && state.getValue(BeltBlock.SLOPE) == BeltSlope.HORIZONTAL;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        if (!isValidBelt(below))
            return null;
        Direction.Axis axis = below.getValue(BeltBlock.HORIZONTAL_FACING).getAxis();
        return defaultBlockState().setValue(HORIZONTAL_AXIS, axis);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return isValidBelt(below)
                && below.getValue(BeltBlock.HORIZONTAL_FACING).getAxis() == state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide && neighborPos.equals(pos.below()) && !canSurvive(state, level, pos))
            level.destroyBlock(pos, true);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HORIZONTAL_AXIS) == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90)
            return state.cycle(HORIZONTAL_AXIS);
        return state;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        // El eje lo marca la cinta: no se puede girar.
        return InteractionResult.PASS;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BeltCounterBlockEntity be = getBlockEntity(level, pos);
        return be == null ? 0 : be.getSignal();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<BeltCounterBlockEntity> getBlockEntityClass() {
        return BeltCounterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BeltCounterBlockEntity> getBlockEntityType() {
        return CSBlockEntities.BELT_COUNTER.get();
    }
}
