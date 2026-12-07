package com.kikomola.creatisfactory.content.networkmonitor;

import com.kikomola.creatisfactory.content.energy.IStressBuffer;
import com.kikomola.creatisfactory.content.monitor.ISensor;
import com.kikomola.creatisfactory.content.monitor.SensorFrequencySlot;
import com.kikomola.creatisfactory.content.monitor.SensorHistory;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lee la red cinética: capacidad y uso de estrés (los mismos valores que ve el estresómetro) y los cinco
 * tipos de bloque que más estrés consumen.
 */
public class NetworkMonitorBlockEntity extends KineticBlockEntity implements ISensor {
    public static final int TOP_CONSUMERS = 5;
    private static final int UPDATE_INTERVAL = 20;

    private LinkBehaviour link;
    private final SensorHistory history = new SensorHistory();
    private List<Consumer> consumers = List.of();
    private float storedEnergy;
    private float storedCapacity;
    private boolean alert;

    public NetworkMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        link = LinkBehaviour.transmitter(this, ValueBoxTransform.Dual.makeSlots(first -> new SensorFrequencySlot(first,
                        NetworkMonitorBlockEntity::slotFace, state -> state.getValue(RotatedPillarKineticBlock.AXIS), 3f, .35f)),
                () -> alert ? 15 : 0);
        behaviours.add(link);
    }

    private static Direction slotFace(BlockState state) {
        return state.getValue(RotatedPillarKineticBlock.AXIS) == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (now % UPDATE_INTERVAL == 0)
            scanNetwork();
        history.tick(now, stress);
    }

    private void scanNetwork() {
        List<Consumer> newConsumers = new ArrayList<>();
        float energy = 0, energyCapacity = 0;
        if (hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            Map<Block, float[]> byBlock = new LinkedHashMap<>();
            for (KineticBlockEntity member : List.copyOf(network.members.keySet())) {
                if (member.isRemoved() || !network.members.containsKey(member))
                    continue;
                float impact = network.getActualStressOf(member);
                if (member instanceof IStressBuffer buffer) {
                    energy += buffer.getStoredEnergy();
                    energyCapacity += buffer.getEnergyCapacity();
                }
                if (impact <= 0)
                    continue;
                float[] entry = byBlock.computeIfAbsent(member.getBlockState().getBlock(), b -> new float[2]);
                entry[0]++;
                entry[1] += impact;
            }
            byBlock.forEach((block, entry) -> newConsumers.add(new Consumer(block, (int) entry[0], entry[1])));
            newConsumers.sort(Comparator.comparingDouble(Consumer::stress).reversed());
        }
        List<Consumer> top = List.copyOf(newConsumers.subList(0, Math.min(TOP_CONSUMERS, newConsumers.size())));
        boolean newAlert = isOverStressed();
        boolean changed = !top.equals(consumers) || newAlert != alert
                || Math.abs(energy - storedEnergy) > 1 || energyCapacity != storedCapacity;
        consumers = top;
        storedEnergy = energy;
        storedCapacity = energyCapacity;
        if (newAlert != alert) {
            alert = newAlert;
            link.notifySignalChange();
        }
        if (changed)
            sendData();
    }

    public float getCapacity() {
        return capacity;
    }

    public float getStress() {
        return stress;
    }

    public List<Consumer> getConsumers() {
        return consumers;
    }

    public boolean isAlert() {
        return alert;
    }

    /** Uso de la red (0–1+). */
    public float usage() {
        return capacity <= 0 ? 0 : stress / capacity;
    }

    @Override
    public SensorReading getReading() {
        return new SensorReading(Component.translatable("creatisfactory.network_monitor.label"), SensorReading.Kind.STRESS,
                stress, capacity, "SU", alert, history.values());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.network_monitor")));
        int percent = Math.round(usage() * 100);
        ChatFormatting color = alert ? ChatFormatting.RED : percent > 80 ? ChatFormatting.GOLD : ChatFormatting.AQUA;
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.network_monitor.usage",
                Component.literal(SensorReading.format(stress)).withStyle(color),
                Component.literal(SensorReading.format(capacity)).withStyle(ChatFormatting.AQUA),
                Component.literal(percent + "%").withStyle(color)).withStyle(ChatFormatting.GRAY)));
        if (storedCapacity > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.network_monitor.stored",
                    SensorReading.format(storedEnergy), SensorReading.format(storedCapacity)).withStyle(ChatFormatting.LIGHT_PURPLE)));
        if (alert)
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.sensor.alert.overstressed")
                    .withStyle(ChatFormatting.RED)));
        if (!consumers.isEmpty()) {
            tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.network_monitor.top")
                    .withStyle(ChatFormatting.GRAY)));
            for (Consumer consumer : consumers)
                tooltip.add(Component.literal("     ")
                        .append(Component.literal(consumer.count() + "× ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(consumer.block().getName().copy().withStyle(ChatFormatting.WHITE))
                        .append(Component.literal(" " + SensorReading.format(consumer.stress()) + " SU").withStyle(ChatFormatting.GOLD)));
        }
        return true;
    }

    public float getStoredEnergy() {
        return storedEnergy;
    }

    public float getStoredCapacity() {
        return storedCapacity;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag list = new ListTag();
        for (Consumer consumer : consumers) {
            CompoundTag entry = new CompoundTag();
            entry.putString("Block", BuiltInRegistries.BLOCK.getKey(consumer.block()).toString());
            entry.putInt("Count", consumer.count());
            entry.putFloat("Stress", consumer.stress());
            list.add(entry);
        }
        tag.put("Consumers", list);
        tag.putBoolean("Alert", alert);
        tag.putFloat("StoredEnergy", storedEnergy);
        tag.putFloat("StoredCapacity", storedCapacity);
        if (!clientPacket)
            history.write(tag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        List<Consumer> list = new ArrayList<>();
        for (Tag element : tag.getList("Consumers", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            ResourceLocation id = ResourceLocation.tryParse(entry.getString("Block"));
            Block block = id == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(id);
            list.add(new Consumer(block, entry.getInt("Count"), entry.getFloat("Stress")));
        }
        consumers = List.copyOf(list);
        alert = tag.getBoolean("Alert");
        storedEnergy = tag.getFloat("StoredEnergy");
        storedCapacity = tag.getFloat("StoredCapacity");
        if (!clientPacket)
            history.read(tag);
    }

    public record Consumer(Block block, int count, float stress) {
    }
}
