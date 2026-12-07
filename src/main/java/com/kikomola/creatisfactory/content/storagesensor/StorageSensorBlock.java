package com.kikomola.creatisfactory.content.storagesensor;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Sensor de almacén: un panel que se pega a un almacén (bóveda, depósito, cofre, Stock Keeper...) y lee
 * cuánto contiene. {@link #FACING} apunta hacia fuera; el almacén está detrás.
 */
public class StorageSensorBlock extends Block implements IBE<StorageSensorBlockEntity>, IWrenchable {
    public static final DirectionProperty FACING = DirectionalBlock.FACING;
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        SHAPES.put(Direction.SOUTH, box(2, 2, 0, 14, 14, 8));
        SHAPES.put(Direction.NORTH, box(2, 2, 8, 14, 14, 16));
        SHAPES.put(Direction.EAST, box(0, 2, 2, 8, 14, 14));
        SHAPES.put(Direction.WEST, box(8, 2, 2, 16, 14, 14));
        SHAPES.put(Direction.UP, box(2, 0, 2, 14, 8, 14));
        SHAPES.put(Direction.DOWN, box(2, 8, 2, 14, 16, 14));
    }

    public StorageSensorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    public static BlockPos targetPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        StorageSensorBlockEntity be = getBlockEntity(level, pos);
        return be != null && be.isAlert() ? 15 : 0;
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
    public Class<StorageSensorBlockEntity> getBlockEntityClass() {
        return StorageSensorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StorageSensorBlockEntity> getBlockEntityType() {
        return CSBlockEntities.STORAGE_SENSOR.get();
    }
}
