package com.kikomola.creatisfactory.content.controldisplay;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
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
 * Pantalla de control: panel de pared que se une con los paneles vecinos de la misma orientación en un
 * rectángulo, como los Display Boards. {@link #FACING} es hacia donde mira la pantalla.
 */
public class ControlDisplayBlock extends Block implements IBE<ControlDisplayBlockEntity>, IWrenchable {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final int DEPTH = 3;
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        SHAPES.put(Direction.SOUTH, box(0, 0, 0, 16, 16, DEPTH));
        SHAPES.put(Direction.NORTH, box(0, 0, 16 - DEPTH, 16, 16, 16));
        SHAPES.put(Direction.EAST, box(0, 0, 0, DEPTH, 16, 16));
        SHAPES.put(Direction.WEST, box(16 - DEPTH, 0, 0, 16, 16, 16));
    }

    public ControlDisplayBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isHorizontal())
            return defaultBlockState().setValue(FACING, face);
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
        ControlDisplayBlockEntity be = getBlockEntity(level, pos);
        return be != null && be.isAlertActive() ? 15 : 0;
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
    public Class<ControlDisplayBlockEntity> getBlockEntityClass() {
        return ControlDisplayBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ControlDisplayBlockEntity> getBlockEntityType() {
        return CSBlockEntities.CONTROL_DISPLAY.get();
    }
}
