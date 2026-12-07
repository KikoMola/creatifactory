package com.kikomola.creatisfactory.content.astrolabe;

import com.kikomola.creatisfactory.progress.PhaseDefinition;
import com.kikomola.creatisfactory.progress.PhaseView;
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
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

public class AstrolabeTerminalBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private final IItemHandler itemHandler = new DeliveryHandler();

    public AstrolabeTerminalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this).setInsertionHandler((transported, side, simulate) -> {
            ItemStack stack = transported.stack;
            int accepted = accept(stack, simulate);
            return stack.copyWithCount(stack.getCount() - accepted);
        }));
    }

    int accept(ItemStack stack, boolean simulate) {
        MinecraftServer server = level == null ? null : level.getServer();
        if (server == null || level.isClientSide)
            return 0;
        return Progression.deliverPhase(server, stack, simulate);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(4, 0, 4).expandTowards(0, 10, 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PhaseView view = Progression.phases(level);
        PhaseDefinition next = view.next();
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.astrolabe_terminal")));
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.astrolabe.built", view.phase())
                .withStyle(ChatFormatting.GRAY)));
        if (next == null) {
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.astrolabe.complete")
                    .withStyle(ChatFormatting.LIGHT_PURPLE)));
            return true;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.astrolabe.phase_title",
                next.phase(), next.name()).withStyle(ChatFormatting.LIGHT_PURPLE)));
        if (!view.isAvailable()) {
            tooltip.add(Component.literal("     ").append(Component.translatable("creatisfactory.astrolabe.needs_tier",
                    next.requiresTier()).withStyle(ChatFormatting.YELLOW)));
            return true;
        }
        for (int i = 0; i < next.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = next.deliveries().get(i);
            int have = Math.min(delivery.count(), view.delivered(i));
            tooltip.add(Component.literal("     ").append(delivery.icon().getHoverName().copy().withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" " + have + "/" + delivery.count())
                            .withStyle(have >= delivery.count() ? ChatFormatting.GREEN : ChatFormatting.GOLD)));
        }
        return true;
    }

    /** Hueco que solo acepta lo que pide la fase siguiente y lo consume al momento. */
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
            return Progression.phases(level).slotFor(stack) >= 0;
        }
    }
}
