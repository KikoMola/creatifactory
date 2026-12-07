package com.kikomola.creatisfactory.content.springbattery;

import com.kikomola.creatisfactory.content.energy.StressBufferBlockEntity;
import com.kikomola.creatisfactory.content.monitor.SensorFrequencySlot;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SpringBatteryBlockEntity extends StressBufferBlockEntity {
    public static final int MAX_HEIGHT = 8;
    public static final float CAPACITY_PER_BLOCK = 120_000;
    public static final float CHARGE_PER_BLOCK = 128;
    public static final float DISCHARGE_PER_BLOCK = 512;

    private int below;
    private int height = 1;

    public SpringBatteryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void initialize() {
        super.initialize();
        updateColumn();
    }

    @Override
    public void tick() {
        if (level != null && (level.getGameTime() + worldPosition.hashCode()) % 10 == 0)
            updateColumn();
        super.tick();
    }

    private boolean isBattery(BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof SpringBatteryBlock;
    }

    void updateColumn() {
        if (level == null)
            return;
        int b = 0;
        while (b < MAX_HEIGHT * 4 && isBattery(worldPosition.below(b + 1)))
            b++;
        below = b;
        if (below > 0)
            return;
        int h = 1;
        while (h < MAX_HEIGHT && isBattery(worldPosition.above(h)))
            h++;
        if (h != height) {
            height = h;
            stored = Math.min(stored, getEnergyCapacity());
            sendData();
        }
    }

    /** Recibe la energía del bloque de abajo cuando se rompe. */
    void inheritEnergy(float energy, int newHeight) {
        below = 0;
        height = Math.max(1, Math.min(MAX_HEIGHT, newHeight));
        stored = Math.min(getEnergyCapacity(), energy);
        sendData();
    }

    @Override
    public boolean isActiveBuffer() {
        return below == 0;
    }

    public int getHeight() {
        return height;
    }

    /** Bloque de abajo de la columna, que guarda la energía. */
    public SpringBatteryBlockEntity controller() {
        if (below == 0 || level == null)
            return this;
        return level.getBlockEntity(worldPosition.below(below)) instanceof SpringBatteryBlockEntity c ? c : this;
    }

    @Override
    protected float maxCharge() {
        return CHARGE_PER_BLOCK * height;
    }

    @Override
    protected float maxDischarge() {
        return DISCHARGE_PER_BLOCK * height;
    }

    @Override
    public float getEnergyCapacity() {
        return isActiveBuffer()
                ? CAPACITY_PER_BLOCK * height * com.kikomola.creatisfactory.upgrade.Upgrades.modifier(level, "buffer_capacity")
                : 0;
    }

    @Override
    protected ValueBoxTransform.Dual linkSlot(boolean first) {
        return new SensorFrequencySlot(first, s -> Direction.NORTH, s -> Direction.Axis.X, 3f, .35f);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Height", height);
        tag.putInt("Below", below);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        height = Math.max(1, tag.getInt("Height"));
        below = tag.getInt("Below");
        super.read(tag, registries, clientPacket);
    }
}
