package com.kikomola.creatisfactory.content.priorityclutch;

import com.kikomola.creatisfactory.content.energy.IStressBuffer;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

/**
 * Corta su rama cuando la red lleva un segundo sobrecargada y la vuelve a conectar cuando sobra fuerza
 * suficiente para lo que consumía esa rama (más un margen), tras una espera mínima.
 */
public class PriorityClutchBlockEntity extends SplitShaftBlockEntity {
    public static final int OVERSTRESS_DELAY = 20;
    public static final int MIN_DISCONNECTED = 100;
    private static final float MARGIN = 1.1f;

    private int overstressedTicks;
    private long disconnectedAt = -1;
    private float stressBefore;
    private float branchStress = -1;

    public PriorityClutchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (hasSource() && face != getSourceFacing() && isDisconnected())
            return 0;
        return 1;
    }

    public boolean isDisconnected() {
        return getBlockState().getValue(BlockStateProperties.POWERED);
    }

    public float getBranchStress() {
        return branchStress;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !(getBlockState().getBlock() instanceof PriorityClutchBlock block))
            return;
        long now = level.getGameTime();

        if (!isDisconnected()) {
            overstressedTicks = overStressed ? overstressedTicks + 1 : 0;
            if (overstressedTicks >= OVERSTRESS_DELAY && hasSource()) {
                stressBefore = stress;
                disconnectedAt = now;
                branchStress = -1;
                overstressedTicks = 0;
                block.setDisconnected(level, worldPosition, getBlockState(), true);
            }
            return;
        }

        // Medir cuánto consumía la rama cuando la red ya se ha recalculado sin ella
        if (branchStress < 0 && disconnectedAt >= 0 && now - disconnectedAt >= 5) {
            branchStress = Math.max(0, stressBefore - stress);
            sendData();
        }
        if (branchStress < 0 || now - disconnectedAt < MIN_DISCONNECTED || now % 20 != 0)
            return;
        if (!overStressed && spare() >= branchStress * MARGIN && getSpeed() != 0) {
            disconnectedAt = -1;
            branchStress = -1;
            block.setDisconnected(level, worldPosition, getBlockState(), false);
            sendData();
        }
    }

    /** Fuerza libre en la red, contando como libre lo que las baterías están usando para cargar. */
    private float spare() {
        float spare = capacity - stress;
        if (hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            for (KineticBlockEntity member : network.members.keySet())
                if (member instanceof IStressBuffer buffer)
                    spare += buffer.getElasticStress();
        }
        return spare;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(isDisconnected()
                ? Component.translatable("creatisfactory.priority_clutch.disconnected").withStyle(ChatFormatting.GOLD)
                : Component.translatable("creatisfactory.priority_clutch.connected").withStyle(ChatFormatting.GREEN)));
        if (isDisconnected() && branchStress >= 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.priority_clutch.branch",
                    Math.round(branchStress))).withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("DisconnectedAt", disconnectedAt);
        tag.putFloat("StressBefore", stressBefore);
        tag.putFloat("BranchStress", branchStress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        disconnectedAt = tag.contains("DisconnectedAt") ? tag.getLong("DisconnectedAt") : -1;
        stressBefore = tag.getFloat("StressBefore");
        branchStress = tag.contains("BranchStress") ? tag.getFloat("BranchStress") : -1;
    }
}
