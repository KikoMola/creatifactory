package com.kikomola.creatisfactory.content.analyzer;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

/** Analizador de cilindros: se mueve con un eje desde abajo y descifra Cilindros de memoria. */
public class CylinderAnalyzerBlock extends KineticBlock implements IBE<CylinderAnalyzerBlockEntity> {
    public CylinderAnalyzerBlock(Properties properties) {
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
        if (!stack.is(CSItems.MEMORY_CYLINDER.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return onBlockEntityUseItemOn(level, pos, be -> {
            if (!be.canInsert())
                return ItemInteractionResult.FAIL;
            if (!level.isClientSide) {
                be.insert(stack.copyWithCount(1));
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return onBlockEntityUse(level, pos, be -> {
            if (be.hasChoices()) {
                if (level.isClientSide)
                    AnalyzerClientHooks.openScreen(pos, be.getChoices());
                return InteractionResult.SUCCESS;
            }
            if (player.isShiftKeyDown() && be.hasCylinder()) {
                if (!level.isClientSide)
                    player.getInventory().placeItemBackInInventory(be.takeCylinder());
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        });
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CylinderAnalyzerBlockEntity be
                && be.hasCylinder())
            net.minecraft.world.Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                    be.takeCylinder());
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<CylinderAnalyzerBlockEntity> getBlockEntityClass() {
        return CylinderAnalyzerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CylinderAnalyzerBlockEntity> getBlockEntityType() {
        return CSBlockEntities.CYLINDER_ANALYZER.get();
    }
}
