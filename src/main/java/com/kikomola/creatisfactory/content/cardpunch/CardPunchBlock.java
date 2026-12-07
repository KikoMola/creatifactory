package com.kikomola.creatisfactory.content.cardpunch;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Perforadora de tarjetas: con giro desde abajo convierte papel en tarjetas perforadas. */
public class CardPunchBlock extends KineticBlock implements IBE<CardPunchBlockEntity> {
    public CardPunchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!CardPunchBlockEntity.isInput(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return onBlockEntityUseItemOn(level, pos, be -> {
            if (!level.isClientSide) {
                ItemStack rest = be.getInventory().insertItem(CardPunchBlockEntity.INPUT, stack.copy(), false);
                if (!player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return onBlockEntityUse(level, pos, be -> {
            ItemStack out = be.getInventory().getStackInSlot(CardPunchBlockEntity.OUTPUT);
            if (out.isEmpty())
                return InteractionResult.PASS;
            if (!level.isClientSide)
                player.getInventory().placeItemBackInInventory(
                        be.getInventory().extractItem(CardPunchBlockEntity.OUTPUT, 64, false));
            return InteractionResult.sidedSuccess(level.isClientSide);
        });
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CardPunchBlockEntity be)
            for (int i = 0; i < 2; i++)
                Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                        be.getInventory().getStackInSlot(i).copy());
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<CardPunchBlockEntity> getBlockEntityClass() {
        return CardPunchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CardPunchBlockEntity> getBlockEntityType() {
        return CSBlockEntities.CARD_PUNCH.get();
    }
}
