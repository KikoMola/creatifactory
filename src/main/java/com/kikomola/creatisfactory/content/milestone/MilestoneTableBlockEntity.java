package com.kikomola.creatisfactory.content.milestone;

import com.kikomola.creatisfactory.progress.ProgressSnapshot;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/** Recibe entregas por cinta (comportamiento de Create) y por embudo o tolva (capacidad de items). */
public class MilestoneTableBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private final DeliveryHandler itemHandler = new DeliveryHandler();

    public MilestoneTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this)
                .setInsertionHandler((transported, side, simulate) -> {
                    ItemStack stack = transported.stack;
                    int accepted = accept(stack, simulate);
                    return stack.copyWithCount(stack.getCount() - accepted);
                }));
    }

    /** Acepta los items que necesita el tier en curso y devuelve cuántos. */
    int accept(ItemStack stack, boolean simulate) {
        MinecraftServer server = level == null ? null : level.getServer();
        if (server == null || level.isClientSide)
            return 0;
        return Progression.deliver(server, stack, simulate);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        ProgressSnapshot snapshot = Progression.view(level);
        TierDefinition current = snapshot.current();
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.milestone_table")));
        if (current == null) {
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.progress.all_done")
                    .withStyle(ChatFormatting.GOLD)));
            return true;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.milestone.tier_title",
                current.tier(), current.name()).withStyle(ChatFormatting.GRAY)));
        if (snapshot.isWaitingForPhase()) {
            tooltip.add(Component.literal("     ").append(Component.translatable("creatisfactory.progress.needs_phase",
                    current.requiresPhase()).withStyle(ChatFormatting.YELLOW)));
            return true;
        }
        for (int i = 0; i < current.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = current.deliveries().get(i);
            int have = Math.min(delivery.count(), snapshot.delivered(i));
            ChatFormatting color = have >= delivery.count() ? ChatFormatting.GREEN : ChatFormatting.GOLD;
            tooltip.add(Component.literal("     ")
                    .append(delivery.icon().getHoverName().copy().withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" " + have + "/" + delivery.count()).withStyle(color)));
        }
        return true;
    }

    /** Un hueco vacío que solo acepta lo que pide el tier en curso. Lo aceptado se consume al momento. */
    private class DeliveryHandler implements IItemHandler {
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
            if (stack.isEmpty())
                return stack;
            int accepted = accept(stack, simulate);
            return accepted == 0 ? stack : stack.copyWithCount(stack.getCount() - accepted);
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
            return Progression.view(level).acceptable(stack) > 0;
        }
    }
}
