package com.kikomola.creatisfactory.content.milestone;

import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mesa de hitos: recibe las entregas del tier en curso por mano, embudo, tolva o cinta.
 * Clic derecho con un item entrega el stack (con mayúsculas, todos los del inventario);
 * con la mano vacía abre la pantalla de progreso.
 */
public class MilestoneTableBlock extends Block implements IBE<MilestoneTableBlockEntity>, IWrenchable {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE = Shapes.or(
            box(1, 0, 1, 15, 12, 15),
            box(0, 12, 0, 16, 15, 16));

    public MilestoneTableBlock(Properties properties) {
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || Progression.view(level).acceptable(stack) <= 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        MinecraftServer server = level.getServer();
        int total = deliverFrom(server, stack, player);
        if (player.isShiftKeyDown()) {
            for (ItemStack other : player.getInventory().items)
                if (other != stack && ItemStack.isSameItemSameComponents(other, stack))
                    total += deliverFrom(server, other, player);
        }
        if (total > 0)
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 0.8f);
        return ItemInteractionResult.SUCCESS;
    }

    private static int deliverFrom(MinecraftServer server, ItemStack stack, Player player) {
        int accepted = Progression.deliver(server, stack, false);
        if (!player.getAbilities().instabuild)
            stack.shrink(accepted);
        return accepted;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide)
            MilestoneClientHooks.openScreen();
        return InteractionResult.sidedSuccess(level.isClientSide);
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
    public Class<MilestoneTableBlockEntity> getBlockEntityClass() {
        return MilestoneTableBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MilestoneTableBlockEntity> getBlockEntityType() {
        return CSBlockEntities.MILESTONE_TABLE.get();
    }
}
