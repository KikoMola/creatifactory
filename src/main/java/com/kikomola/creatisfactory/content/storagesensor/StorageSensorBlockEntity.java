package com.kikomola.creatisfactory.content.storagesensor;

import com.kikomola.creatisfactory.content.monitor.ISensor;
import com.kikomola.creatisfactory.content.monitor.PanelSlot;
import com.kikomola.creatisfactory.content.monitor.SensorHistory;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/**
 * Lee el almacén de detrás: items (con filtro opcional), fluidos o la red de un Stock Keeper.
 * Avisa por debajo del umbral configurado y cuando el almacén está lleno.
 */
public class StorageSensorBlockEntity extends SmartBlockEntity implements ISensor, IHaveGoggleInformation {
    private static final int UPDATE_INTERVAL = 20;

    private FilteringBehaviour filter;
    private ScrollValueBehaviour threshold;
    private LinkBehaviour link;
    private final SensorHistory history = new SensorHistory();

    // Sincronizado
    private long amount;
    private long capacity;
    private boolean fluid;
    private boolean connected;
    private boolean alert;
    private Component label = Component.empty();

    public StorageSensorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private static Direction facing(BlockState state) {
        return state.getValue(StorageSensorBlock.FACING);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        link = LinkBehaviour.transmitter(this, com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform.Dual
                        .makeSlots(first -> new PanelSlot(first, StorageSensorBlockEntity::facing, 5, 10.75f, 5, 5.25f, 0, .35f)),
                () -> alert ? 15 : 0);
        behaviours.add(link);

        filter = new FilteringBehaviour(this, PanelSlot.single(StorageSensorBlockEntity::facing, 11, 10.75f, 0, .35f))
                .withCallback(stack -> scan());
        behaviours.add(filter);

        threshold = new ScrollValueBehaviour(Component.translatable("creatisfactory.storage_sensor.threshold"), this,
                PanelSlot.single(StorageSensorBlockEntity::facing, 11, 5.25f, 0, .35f))
                .between(0, 100)
                .withCallback(value -> scan());
        threshold.setValue(10);
        behaviours.add(threshold);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (now % UPDATE_INTERVAL == 0)
            scan();
        history.tick(now, amount);
    }

    private void scan() {
        if (level == null || level.isClientSide)
            return;
        BlockPos targetPos = StorageSensorBlock.targetPos(getBlockState(), worldPosition);
        Direction side = facing(getBlockState());
        BlockEntity target = level.getBlockEntity(targetPos);
        ItemStack filterItem = filter.getFilter();

        long newAmount = 0, newCapacity = 0;
        boolean newFluid = false, newConnected = true;
        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, side);
        IFluidHandler fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, targetPos, side);

        if (target instanceof StockTickerBlockEntity ticker) {
            InventorySummary summary = ticker.getRecentSummary();
            newAmount = filterItem.isEmpty() ? summary.getTotalCount() : summary.getTotalOfMatching(filter::test);
        } else if (items != null && items.getSlots() > 0) {
            for (int slot = 0; slot < items.getSlots(); slot++) {
                ItemStack stack = items.getStackInSlot(slot);
                int limit = Math.min(items.getSlotLimit(slot), stack.isEmpty() ? 64 : stack.getMaxStackSize());
                newCapacity += limit;
                if (!stack.isEmpty() && (filterItem.isEmpty() || filter.test(stack)))
                    newAmount += stack.getCount();
            }
        } else if (fluids != null && fluids.getTanks() > 0) {
            newFluid = true;
            for (int tank = 0; tank < fluids.getTanks(); tank++) {
                FluidStack stack = fluids.getFluidInTank(tank);
                newCapacity += fluids.getTankCapacity(tank);
                if (!stack.isEmpty() && (filterItem.isEmpty() || filter.test(stack)))
                    newAmount += stack.getAmount();
            }
        } else {
            newConnected = false;
        }

        Component newLabel = !filterItem.isEmpty() ? filterItem.getHoverName()
                : newConnected ? level.getBlockState(targetPos).getBlock().getName()
                : Component.translatable("block.creatisfactory.storage_sensor");

        boolean newAlert = newConnected && computeAlert(newAmount, newCapacity, threshold.getValue());
        boolean changed = newAmount != amount || newCapacity != capacity || newFluid != fluid
                || newConnected != connected || newAlert != alert || !newLabel.equals(label);
        amount = newAmount;
        capacity = newCapacity;
        fluid = newFluid;
        connected = newConnected;
        label = newLabel;
        if (newAlert != alert) {
            alert = newAlert;
            link.notifySignalChange();
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
        if (changed)
            sendData();
    }

    /**
     * Alerta si el almacén está lleno o por debajo del umbral (porcentaje de la capacidad). Sin capacidad
     * conocida (Stock Keeper) solo avisa cuando se vacía.
     */
    public static boolean computeAlert(long amount, long capacity, int thresholdPercent) {
        if (capacity <= 0)
            return thresholdPercent > 0 && amount == 0;
        if (amount >= capacity)
            return true;
        return amount * 100 < (long) thresholdPercent * capacity;
    }

    public boolean isAlert() {
        return alert;
    }

    public float fraction() {
        return capacity <= 0 ? -1 : (float) amount / capacity;
    }

    public long getAmount() {
        return amount;
    }

    public boolean isFluid() {
        return fluid;
    }

    @Override
    public SensorReading getReading() {
        if (!connected)
            return null;
        return new SensorReading(label, SensorReading.Kind.STORAGE, amount, capacity, fluid ? "mB" : "items", alert,
                history.values());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.storage_sensor")));
        if (!connected) {
            tooltip.add(Component.literal("     ").append(Component.translatable("creatisfactory.storage_sensor.no_target")
                    .withStyle(ChatFormatting.DARK_GRAY)));
            return true;
        }
        tooltip.add(Component.literal("     ").append(label.copy().withStyle(ChatFormatting.WHITE)));
        String unit = fluid ? " mB" : "";
        String text = capacity > 0
                ? SensorReading.format(amount) + " / " + SensorReading.format(capacity) + unit + " (" + Math.round(fraction() * 100) + "%)"
                : SensorReading.format(amount) + unit;
        tooltip.add(Component.literal("     ").append(Component.literal(text)
                .withStyle(alert ? ChatFormatting.RED : ChatFormatting.AQUA)));
        if (alert)
            tooltip.add(Component.literal("    ").append(Component.translatable(capacity > 0 && amount >= capacity
                    ? "creatisfactory.sensor.alert.full" : "creatisfactory.sensor.alert.low").withStyle(ChatFormatting.RED)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Amount", amount);
        tag.putLong("Capacity", capacity);
        tag.putBoolean("Fluid", fluid);
        tag.putBoolean("Connected", connected);
        tag.putBoolean("Alert", alert);
        ComponentSerialization.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), label)
                .result().ifPresent(t -> tag.put("Label", t));
        if (!clientPacket)
            history.write(tag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        amount = tag.getLong("Amount");
        capacity = tag.getLong("Capacity");
        fluid = tag.getBoolean("Fluid");
        connected = tag.getBoolean("Connected");
        alert = tag.getBoolean("Alert");
        if (tag.contains("Label"))
            label = ComponentSerialization.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("Label"))
                    .result().orElse(Component.empty());
        if (!clientPacket)
            history.read(tag);
    }
}
