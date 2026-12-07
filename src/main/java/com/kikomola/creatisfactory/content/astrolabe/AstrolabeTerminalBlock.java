package com.kikomola.creatisfactory.content.astrolabe;

import com.kikomola.creatisfactory.progress.PhaseDefinition;
import com.kikomola.creatisfactory.progress.PhaseView;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
 * Terminal del Gran Astrolabio: recibe las entregas de cada fase (a mano, por cinta, embudo o paquetes de Create)
 * y el Astrolabio crece encima de ella al completar cada una.
 */
public class AstrolabeTerminalBlock extends Block implements IBE<AstrolabeTerminalBlockEntity>, IWrenchable {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 0, 16, 4, 16), box(2, 4, 2, 14, 14, 14), box(1, 14, 1, 15, 16, 15));

    public AstrolabeTerminalBlock(Properties properties) {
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || Progression.phases(level).slotFor(stack) < 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        MinecraftServer server = level.getServer();
        int total = deliverFrom(server, stack, player);
        if (player.isShiftKeyDown())
            for (ItemStack other : player.getInventory().items)
                if (other != stack && ItemStack.isSameItemSameComponents(other, stack))
                    total += deliverFrom(server, other, player);
        if (total > 0)
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 0.7f);
        return ItemInteractionResult.SUCCESS;
    }

    private static int deliverFrom(MinecraftServer server, ItemStack stack, Player player) {
        int accepted = Progression.deliverPhase(server, stack, false);
        if (!player.getAbilities().instabuild)
            stack.shrink(accepted);
        return accepted;
    }

    /** Sin item: escribe en el chat el estado de la fase siguiente. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        PhaseView view = Progression.phases(level);
        PhaseDefinition next = view.next();
        if (next == null) {
            player.sendSystemMessage(Component.translatable("creatisfactory.astrolabe.complete").withStyle(ChatFormatting.LIGHT_PURPLE));
            return InteractionResult.SUCCESS;
        }
        player.sendSystemMessage(Component.translatable("creatisfactory.astrolabe.phase_title", next.phase(), next.name())
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (!next.description().getString().isEmpty())
            player.sendSystemMessage(next.description().copy().withStyle(ChatFormatting.GRAY));
        if (!view.isAvailable()) {
            player.sendSystemMessage(Component.translatable("creatisfactory.astrolabe.needs_tier", next.requiresTier())
                    .withStyle(ChatFormatting.YELLOW));
            return InteractionResult.SUCCESS;
        }
        for (int i = 0; i < next.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = next.deliveries().get(i);
            int have = Math.min(delivery.count(), view.delivered(i));
            player.sendSystemMessage(Component.literal(" - ").append(delivery.icon().getHoverName())
                    .append(Component.literal(" " + have + "/" + delivery.count())
                            .withStyle(have >= delivery.count() ? ChatFormatting.GREEN : ChatFormatting.GOLD)));
        }
        return InteractionResult.SUCCESS;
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
    public Class<AstrolabeTerminalBlockEntity> getBlockEntityClass() {
        return AstrolabeTerminalBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AstrolabeTerminalBlockEntity> getBlockEntityType() {
        return CSBlockEntities.ASTROLABE_TERMINAL.get();
    }
}
