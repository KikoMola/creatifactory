package com.kikomola.creatisfactory.content.meteor;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Detector de meteoritos: cuenta atrás, coordenadas del impacto y redstone mientras hay uno en camino. */
public class MeteorDetectorBlock extends Block implements IBE<MeteorDetectorBlockEntity>, IWrenchable {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public MeteorDetectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        MeteorDetectorBlockEntity be = getBlockEntity(level, pos);
        return be != null && be.isIncoming() ? 15 : 0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return onBlockEntityUse(level, pos, be -> {
            if (!level.isClientSide)
                player.sendSystemMessage(be.describe());
            return InteractionResult.SUCCESS;
        });
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<MeteorDetectorBlockEntity> getBlockEntityClass() {
        return MeteorDetectorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MeteorDetectorBlockEntity> getBlockEntityType() {
        return CSBlockEntities.METEOR_DETECTOR.get();
    }
}
