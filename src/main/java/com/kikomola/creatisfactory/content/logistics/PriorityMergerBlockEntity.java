package com.kikomola.creatisfactory.content.logistics;

import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Junta dos o tres líneas en una. Lo que llega por detrás (principal) sale siempre antes; lo de los lados
 * (secundaria) solo sale cuando la principal no tiene nada esperando. Si la salida va sobrada salen las dos;
 * cuando la salida es el cuello de botella, la principal se lleva todo el hueco que necesite.
 */
public class PriorityMergerBlockEntity extends RouterBlockEntity {
    private final ItemStack[] primary = {ItemStack.EMPTY};
    private final ItemStack[] secondary = {ItemStack.EMPTY};
    private final IItemHandler primaryHandler = inputOnly((stack, simulate) -> accept(primary, stack, simulate));
    private final IItemHandler secondaryHandler = inputOnly((stack, simulate) -> accept(secondary, stack, simulate));
    private long sentPrimary, sentSecondary;

    public PriorityMergerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // "side" es hacia donde se mueve el item: desde detrás se mueve hacia FACING
        behaviours.add(new DirectBeltInputBehaviour(this)
                .onlyInsertWhen(side -> side.getAxis().isHorizontal() && side != facing().getOpposite())
                .setInsertionHandler((transported, side, simulate) ->
                        accept(side == facing() ? primary : secondary, transported.stack, simulate)));
    }

    private ItemStack accept(ItemStack[] buffer, ItemStack stack, boolean simulate) {
        ItemStack rest = ItemRouting.merge(buffer, stack, simulate);
        if (!simulate && rest.getCount() != stack.getCount())
            setChanged();
        return rest;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        boolean fromPrimary = !primary[0].isEmpty();
        ItemStack[] source = fromPrimary ? primary : secondary;
        if (source[0].isEmpty())
            return;
        ItemStack rest = ItemRouting.insert(level, worldPosition, facing(), source[0], false);
        int moved = source[0].getCount() - rest.getCount();
        if (moved <= 0)
            return;
        source[0] = rest.isEmpty() ? ItemStack.EMPTY : rest;
        if (fromPrimary)
            sentPrimary += moved;
        else
            sentSecondary += moved;
        setChanged();
    }

    public ItemStack getPrimary() {
        return primary[0];
    }

    public ItemStack getSecondary() {
        return secondary[0];
    }

    public long getSentPrimary() {
        return sentPrimary;
    }

    public long getSentSecondary() {
        return sentSecondary;
    }

    @Override
    public List<ItemStack> getBuffers() {
        return List.of(primary[0], secondary[0]);
    }

    @Override
    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        if (side == null || side == facing().getOpposite())
            return primaryHandler;
        if (side == Direction.UP || side == left() || side == right())
            return secondaryHandler;
        return null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.priority_merger")));
        line(tooltip, "creatisfactory.merger.primary", primary[0], sentPrimary);
        line(tooltip, "creatisfactory.merger.secondary", secondary[0], sentSecondary);
        return true;
    }

    private static void line(List<Component> tooltip, String key, ItemStack waiting, long sent) {
        Component content = waiting.isEmpty() ? Component.translatable("creatisfactory.merger.empty")
                : waiting.getHoverName().copy().append(" x" + waiting.getCount());
        tooltip.add(Component.literal("     ").append(Component.translatable(key).withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ")).append(content.copy().withStyle(ChatFormatting.AQUA)));
        tooltip.add(Component.literal("       ").append(Component.translatable("creatisfactory.merger.sent", sent)
                .withStyle(ChatFormatting.DARK_GRAY)));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!primary[0].isEmpty())
            tag.put("Primary", primary[0].save(registries));
        if (!secondary[0].isEmpty())
            tag.put("Secondary", secondary[0].save(registries));
        tag.putLong("SentPrimary", sentPrimary);
        tag.putLong("SentSecondary", sentSecondary);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        primary[0] = tag.contains("Primary") ? ItemStack.parseOptional(registries, tag.getCompound("Primary")) : ItemStack.EMPTY;
        secondary[0] = tag.contains("Secondary") ? ItemStack.parseOptional(registries, tag.getCompound("Secondary")) : ItemStack.EMPTY;
        sentPrimary = tag.getLong("SentPrimary");
        sentSecondary = tag.getLong("SentSecondary");
    }
}
