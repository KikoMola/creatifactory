package com.kikomola.creatisfactory.content.beltcounter;

import com.kikomola.creatisfactory.CSConfig;
import com.kikomola.creatisfactory.content.monitor.ISensor;
import com.kikomola.creatisfactory.content.monitor.SensorFrequencySlot;
import com.kikomola.creatisfactory.content.monitor.SensorHistory;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.transport.BeltInventory;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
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
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cuenta los items que cruzan el centro del segmento de cinta que hay debajo y calcula el caudal
 * (items/min) en una ventana deslizante de 60 segundos.
 */
public class BeltCounterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, ISensor {
    /** Ventana deslizante: 60 s. */
    public static final int WINDOW_TICKS = 20 * 60;
    /** Tiempo mínimo para extrapolar mientras la ventana se llena, para no dar picos absurdos al empezar. */
    private static final int MIN_EXTRAPOLATION_TICKS = 20 * 10;
    private static final int UPDATE_INTERVAL = 10;
    private static final int SYNCED_ITEMS = 8;
    private static final int MAX_RATE_LIMIT = BeltCounterMaxRateBehaviour.MAX;
    private static final int FALLBACK_DEFAULT_MAX = 240;

    private ScrollValueBehaviour maxRate;
    private LinkBehaviour link;
    private final SensorHistory history = new SensorHistory();
    private boolean alert;

    // Solo servidor
    private final ArrayDeque<Crossing> crossings = new ArrayDeque<>();
    private Map<TransportedItemStack, Float> lastPositions = new IdentityHashMap<>();
    private long windowStart = -1;

    // Sincronizado con el cliente
    private int rate;
    private int signal;
    private List<ItemRate> itemRates = List.of();

    public BeltCounterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        maxRate = new BeltCounterMaxRateBehaviour(Component.translatable("creatisfactory.belt_counter.max_rate"), this,
                new CenteredSideValueBoxTransform((state, direction) -> direction == Direction.UP))
                .withCallback(value -> updateSignal());
        maxRate.setValue(defaultMaxRate());
        behaviours.add(maxRate);

        // Frecuencia de sensor: dos ranuras en la parte de arriba, a los lados del panel del máximo
        link = LinkBehaviour.transmitter(this, ValueBoxTransform.Dual.makeSlots(first -> new SensorFrequencySlot(first,
                        state -> Direction.UP, state -> state.getValue(BeltCounterBlock.HORIZONTAL_AXIS), 5.5f, .3f)),
                () -> alert ? 15 : 0);
        behaviours.add(link);
    }

    private static int defaultMaxRate() {
        if (!CSConfig.SERVER_SPEC.isLoaded())
            return FALLBACK_DEFAULT_MAX;
        return Mth.clamp(CSConfig.BELT_COUNTER_DEFAULT_MAX.get(), 1, MAX_RATE_LIMIT);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        long now = level.getGameTime();
        if (windowStart < 0)
            windowStart = now;

        scanBelt(now);
        if (now % UPDATE_INTERVAL == 0)
            recompute(now);
        if (history.tick(now, rate))
            updateAlert();
    }

    /** Alerta de línea parada: no pasa nada ahora, pero sí pasaba en los últimos 10 minutos. */
    private void updateAlert() {
        boolean newAlert = rate == 0 && history.hadActivity();
        if (newAlert == alert)
            return;
        alert = newAlert;
        link.notifySignalChange();
        sendData();
    }

    @Override
    public SensorReading getReading() {
        Component label = itemRates.isEmpty()
                ? Component.translatable("block.creatisfactory.belt_counter")
                : Component.translatable(itemRates.getFirst().item().getDescriptionId());
        return new SensorReading(label, SensorReading.Kind.BELT, rate, getMaxRate(), "/min", alert, history.values());
    }

    public boolean isAlert() {
        return alert;
    }

    /** Detecta los items que han cruzado el centro del segmento desde el tick anterior. */
    private void scanBelt(long now) {
        BeltBlockEntity belt = BeltHelper.getSegmentBE(level, worldPosition.below());
        BeltInventory inventory = belt == null ? null : belt.getInventory();
        if (inventory == null) {
            lastPositions.clear();
            return;
        }

        float middle = belt.index + .5f;
        Map<TransportedItemStack, Float> seen = new IdentityHashMap<>();
        for (TransportedItemStack transported : inventory.getTransportedItems()) {
            float position = transported.beltPosition;
            if (Math.abs(position - middle) > 4)
                continue;
            Float previous = lastPositions.get(transported);
            if (previous != null && (previous < middle) != (position < middle))
                record(now, transported.stack);
            seen.put(transported, position);
        }
        lastPositions = seen;
    }

    private void record(long now, ItemStack stack) {
        if (!stack.isEmpty())
            crossings.addLast(new Crossing(now, stack.getItem(), stack.getCount()));
    }

    private void recompute(long now) {
        long cutoff = now - WINDOW_TICKS;
        while (!crossings.isEmpty() && crossings.peekFirst().tick() <= cutoff)
            crossings.pollFirst();

        Map<Item, Integer> counts = new LinkedHashMap<>();
        int total = 0;
        for (Crossing crossing : crossings) {
            counts.merge(crossing.item(), crossing.count(), Integer::sum);
            total += crossing.count();
        }

        long elapsed = Mth.clamp(now - windowStart, MIN_EXTRAPOLATION_TICKS, WINDOW_TICKS);
        double perMinute = (double) WINDOW_TICKS / elapsed;

        List<ItemRate> newItemRates = new ArrayList<>();
        counts.forEach((item, count) -> newItemRates.add(new ItemRate(item, (int) Math.round(count * perMinute))));
        newItemRates.sort(Comparator.comparingInt(ItemRate::rate).reversed());
        List<ItemRate> trimmed = List.copyOf(newItemRates.subList(0, Math.min(SYNCED_ITEMS, newItemRates.size())));

        int newRate = (int) Math.round(total * perMinute);
        boolean changed = newRate != rate || !trimmed.equals(itemRates);
        rate = newRate;
        itemRates = trimmed;

        updateSignal();
        if (changed)
            sendData();
    }

    private void updateSignal() {
        if (level == null || level.isClientSide)
            return;
        int newSignal = computeSignal(rate, getMaxRate());
        if (newSignal == signal)
            return;
        signal = newSignal;
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        sendData();
    }

    /** Redstone proporcional al caudal: 0 sin flujo, 15 al llegar al máximo, y al menos 1 si pasa algo. */
    public static int computeSignal(int rate, int maxRate) {
        if (rate <= 0)
            return 0;
        int value = (int) Math.round(15.0 * rate / Math.max(1, maxRate));
        return Mth.clamp(value, 1, 15);
    }

    public int getRate() {
        return rate;
    }

    public int getSignal() {
        return signal;
    }

    public int getMaxRate() {
        return maxRate == null ? FALLBACK_DEFAULT_MAX : maxRate.getValue();
    }

    public List<ItemRate> getItemRates() {
        return itemRates;
    }

    /** Texto corto que se usa en el bloque y en los Display Links. */
    public String getRateText() {
        return rate + "/min";
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("creatisfactory.belt_counter.goggles.title")));
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("creatisfactory.belt_counter.goggles.total",
                        Component.literal(String.valueOf(rate)).withStyle(ChatFormatting.AQUA))
                        .withStyle(ChatFormatting.GRAY)));

        if (itemRates.isEmpty()) {
            tooltip.add(Component.literal("     ")
                    .append(Component.translatable("creatisfactory.belt_counter.goggles.empty"))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            int shown = isPlayerSneaking ? itemRates.size() : Math.min(5, itemRates.size());
            for (int i = 0; i < shown; i++) {
                ItemRate entry = itemRates.get(i);
                tooltip.add(Component.literal("     ")
                        .append(Component.translatable(entry.item().getDescriptionId()).withStyle(ChatFormatting.WHITE))
                        .append(Component.literal(" " + entry.rate() + "/min").withStyle(ChatFormatting.GOLD)));
            }
        }

        tooltip.add(Component.literal("    ")
                .append(Component.translatable("creatisfactory.belt_counter.goggles.signal", signal, getMaxRate())
                        .withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Rate", rate);
        tag.putInt("Signal", signal);
        ListTag list = new ListTag();
        for (ItemRate entry : itemRates) {
            CompoundTag itemTag = new CompoundTag();
            itemTag.putString("Item", BuiltInRegistries.ITEM.getKey(entry.item()).toString());
            itemTag.putInt("Rate", entry.rate());
            list.add(itemTag);
        }
        tag.put("Items", list);
        tag.putBoolean("Alert", alert);
        if (!clientPacket)
            history.write(tag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        rate = tag.getInt("Rate");
        signal = tag.getInt("Signal");
        List<ItemRate> list = new ArrayList<>();
        for (Tag element : tag.getList("Items", Tag.TAG_COMPOUND)) {
            CompoundTag itemTag = (CompoundTag) element;
            ResourceLocation id = ResourceLocation.tryParse(itemTag.getString("Item"));
            if (id == null)
                continue;
            BuiltInRegistries.ITEM.getOptional(id)
                    .ifPresent(item -> list.add(new ItemRate(item, itemTag.getInt("Rate"))));
        }
        itemRates = List.copyOf(list);
        alert = tag.getBoolean("Alert");
        if (!clientPacket)
            history.read(tag);
    }

    private record Crossing(long tick, Item item, int count) {
    }

    public record ItemRate(Item item, int rate) {
    }
}
