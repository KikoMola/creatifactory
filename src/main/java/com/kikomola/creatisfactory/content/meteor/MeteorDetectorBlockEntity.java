package com.kikomola.creatisfactory.content.meteor;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MeteorDetectorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private boolean active;
    @Nullable
    private BlockPos target;
    private long ticksLeft = -1;

    public MeteorDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % 20 != 0)
            return;
        MinecraftServer server = level.getServer();
        if (server == null)
            return;
        boolean newActive = Meteors.isActive(server);
        long left = newActive ? Meteors.ticksUntilImpact(server) : -1;
        BlockPos newTarget = left >= 0 ? MeteorData.get(server).target() : null;
        boolean wasIncoming = isIncoming();
        active = newActive;
        target = newTarget;
        ticksLeft = left;
        if (wasIncoming != isIncoming())
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        sendData();
    }

    public boolean isIncoming() {
        return target != null && ticksLeft >= 0;
    }

    public boolean isActive() {
        return active;
    }

    @Nullable
    public BlockPos getTarget() {
        return target;
    }

    public long getTicksLeft() {
        return ticksLeft;
    }

    public static String time(long ticks) {
        long seconds = Math.max(0, ticks / 20);
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public Component describe() {
        if (!active)
            return Component.translatable("creatisfactory.meteor_detector.inactive").withStyle(ChatFormatting.GRAY);
        if (!isIncoming())
            return Component.translatable("creatisfactory.meteor_detector.quiet").withStyle(ChatFormatting.GRAY);
        int distance = (int) Math.sqrt(target.distSqr(worldPosition));
        return Component.translatable("creatisfactory.meteor_detector.incoming", target.getX(), target.getY(), target.getZ(),
                distance, time(ticksLeft)).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.meteor_detector")));
        tooltip.add(Component.literal("    ").append(describe()));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Active", active);
        tag.putLong("TicksLeft", ticksLeft);
        if (target != null)
            tag.put("Target", NbtUtils.writeBlockPos(target));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        active = tag.getBoolean("Active");
        ticksLeft = tag.getLong("TicksLeft");
        target = NbtUtils.readBlockPos(tag, "Target").orElse(null);
    }
}
