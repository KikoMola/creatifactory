package com.kikomola.creatisfactory.content.fluidmeter;

import com.kikomola.creatisfactory.content.monitor.ISensor;
import com.kikomola.creatisfactory.content.monitor.SensorFrequencySlot;
import com.kikomola.creatisfactory.content.monitor.SensorHistory;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** Suma el fluido que le atribuye {@link FluidMeterTracker} y calcula mB/min con una ventana de 60 s. */
public class FluidMeterBlockEntity extends SmartBlockEntity implements ISensor, IHaveGoggleInformation {
    private static final int SECONDS = 60;
    private static final int MIN_EXTRAPOLATION_SECONDS = 10;
    private static final int UPDATE_INTERVAL = 10;

    private LinkBehaviour link;
    private final SensorHistory history = new SensorHistory();

    // Solo servidor: mB transferidos por segundo, en un anillo de 60 posiciones
    private final long[] buckets = new long[SECONDS];
    private long currentSecond = -1;
    private long firstSecond = -1;
    /** Total medido desde que se cargó (para pruebas y depuración). */
    private long totalRecorded;

    // Sincronizado
    private int rate;
    private Fluid fluid = Fluids.EMPTY;
    private boolean alert;

    public FluidMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new StraightPipeBlockEntity.StraightPipeFluidTransportBehaviour(this));
        link = LinkBehaviour.transmitter(this, ValueBoxTransform.Dual.makeSlots(first -> new SensorFrequencySlot(first,
                        FluidMeterBlockEntity::slotFace, state -> state.getValue(RotatedPillarBlock.AXIS), 3f, .35f)),
                () -> alert ? 15 : 0);
        behaviours.add(link);
    }

    /** Las ranuras van en una cara que no sea un extremo de la tubería. */
    private static Direction slotFace(BlockState state) {
        return state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide)
            FluidMeterTracker.add(level, worldPosition);
    }

    @Override
    public void remove() {
        super.remove();
        if (level != null && !level.isClientSide)
            FluidMeterTracker.remove(level, worldPosition);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null && !level.isClientSide)
            FluidMeterTracker.remove(level, worldPosition);
    }

    /** Fluido que acaba de pasar por el caudalímetro. */
    void recordTransfer(FluidStack stack, int amount) {
        if (level == null)
            return;
        advance(level.getGameTime() / 20);
        buckets[(int) (currentSecond % SECONDS)] += amount;
        totalRecorded += amount;
        if (!stack.isEmpty())
            fluid = stack.getFluid();
    }

    private void advance(long second) {
        if (firstSecond < 0)
            firstSecond = second;
        if (currentSecond < 0)
            currentSecond = second;
        if (second - currentSecond >= SECONDS) {
            java.util.Arrays.fill(buckets, 0);
            currentSecond = second;
            return;
        }
        while (currentSecond < second) {
            currentSecond++;
            buckets[(int) (currentSecond % SECONDS)] = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (now % UPDATE_INTERVAL == 0)
            recompute(now);
        if (history.tick(now, rate))
            updateAlert();
    }

    private void recompute(long now) {
        long second = now / 20;
        advance(second);
        long total = 0;
        for (long bucket : buckets)
            total += bucket;
        long elapsed = Mth.clamp(second - firstSecond + 1, MIN_EXTRAPOLATION_SECONDS, SECONDS);
        int newRate = (int) Math.round(total * (double) SECONDS / elapsed);
        if (newRate != rate) {
            rate = newRate;
            sendData();
        }
    }

    private void updateAlert() {
        boolean newAlert = rate == 0 && history.hadActivity();
        if (newAlert == alert)
            return;
        alert = newAlert;
        link.notifySignalChange();
        sendData();
    }

    public int getRate() {
        return rate;
    }

    public long getTotalRecorded() {
        return totalRecorded;
    }

    public boolean isAlert() {
        return alert;
    }

    public Fluid getFluid() {
        return fluid;
    }

    @Override
    public SensorReading getReading() {
        Component label = fluid == Fluids.EMPTY
                ? Component.translatable("block.creatisfactory.fluid_meter")
                : fluid.getFluidType().getDescription();
        return new SensorReading(label, SensorReading.Kind.FLUID, rate, 0, "mB/min", alert, history.values());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.fluid_meter")));
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.fluid_meter.goggles.flow",
                Component.literal(String.valueOf(rate)).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        if (fluid != Fluids.EMPTY)
            tooltip.add(Component.literal("     ").append(fluid.getFluidType().getDescription().copy()
                    .withStyle(ChatFormatting.WHITE)));
        if (alert)
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.sensor.alert.stopped")
                    .withStyle(ChatFormatting.RED)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Rate", rate);
        tag.putBoolean("Alert", alert);
        tag.putString("Fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
        if (!clientPacket)
            history.write(tag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        rate = tag.getInt("Rate");
        alert = tag.getBoolean("Alert");
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("Fluid"));
        fluid = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(id);
        if (!clientPacket)
            history.read(tag);
    }
}
