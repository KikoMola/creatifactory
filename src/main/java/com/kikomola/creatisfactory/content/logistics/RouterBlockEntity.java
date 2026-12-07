package com.kikomola.creatisfactory.content.logistics;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Base del divisor y del fusionador: dirección del flujo, buffers y acceso de automatización por caras. */
public abstract class RouterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    protected RouterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(RouterBlock.FACING);
    }

    public Direction left() {
        return facing().getCounterClockWise();
    }

    public Direction right() {
        return facing().getClockWise();
    }

    /** Lo que hay dentro, para soltarlo al romper el bloque. */
    public abstract List<ItemStack> getBuffers();

    /** Manejador para embudos, tolvas y conductos en la cara {@code side} (null si esa cara no admite entrada). */
    @Nullable
    public abstract IItemHandler getItemHandler(@Nullable Direction side);

    /** Manejador de un solo hueco que solo admite meter items. */
    protected static IItemHandler inputOnly(InsertFunction insert) {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return 1;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return insert.insert(stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 64;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return true;
            }
        };
    }

    @FunctionalInterface
    protected interface InsertFunction {
        ItemStack insert(ItemStack stack, boolean simulate);
    }
}
