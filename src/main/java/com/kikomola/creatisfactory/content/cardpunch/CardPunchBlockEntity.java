package com.kikomola.creatisfactory.content.cardpunch;

import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Hueco 0: papel. Hueco 1: tarjetas. Cada tarjeta cuesta {@link #WORK} RPM·tick (2 s a 64 RPM). */
public class CardPunchBlockEntity extends KineticBlockEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final float WORK = 64 * 40;

    private float progress;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == INPUT && isInput(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };

    /** Lo que ven embudos y tuberías: meten papel, sacan tarjetas. */
    private final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == INPUT ? inventory.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == OUTPUT ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && isInput(stack);
        }
    };

    public CardPunchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isInput(ItemStack stack) {
        return stack.is(Items.PAPER);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getAutomationHandler() {
        return automation;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new DirectBeltInputBehaviour(this).setInsertionHandler((transported, side, simulate) ->
                inventory.insertItem(INPUT, transported.stack, simulate)));
    }

    public float getProgress() {
        return progress / WORK;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        ItemStack input = inventory.getStackInSlot(INPUT);
        ItemStack output = inventory.getStackInSlot(OUTPUT);
        float speed = Math.abs(getSpeed());
        if (input.isEmpty() || speed == 0 || output.getCount() >= 64) {
            if (input.isEmpty())
                progress = 0;
            return;
        }
        progress += speed;
        if (progress < WORK)
            return;
        progress = 0;
        inventory.extractItem(INPUT, 1, false);
        ItemStack out = inventory.getStackInSlot(OUTPUT);
        inventory.setStackInSlot(OUTPUT, out.isEmpty() ? CSItems.PUNCHED_CARD.asStack() : out.copyWithCount(out.getCount() + 1));
        level.playSound(null, worldPosition, SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS, .4f, 1.4f);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.card_punch.status",
                inventory.getStackInSlot(INPUT).getCount(), inventory.getStackInSlot(OUTPUT).getCount())).withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        progress = tag.getFloat("Progress");
    }
}
