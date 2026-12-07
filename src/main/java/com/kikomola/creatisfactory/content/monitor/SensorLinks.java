package com.kikomola.creatisfactory.content.monitor;

import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntSupplier;

/**
 * Búsqueda de sensores por frecuencia. Los sensores usan el {@link LinkBehaviour} de Create (las mismas ranuras
 * que los Redstone Links), así que viven en la red de enlaces de Create y además transmiten su alerta como
 * señal de redstone: un Redstone Link receptor con la misma frecuencia se enciende cuando el sensor avisa.
 */
public final class SensorLinks {
    /** Límite de sensores que se recogen por frecuencia, para que una red enorme no sature la pantalla. */
    public static final int MAX_READINGS = 64;

    public static LinkBehaviour sensorLink(SmartBlockEntity be, Function<BlockState, Direction> face,
                                           IntSupplier signal) {
        return LinkBehaviour.transmitter(be, ValueBoxTransform.Dual.makeSlots(first -> SensorFrequencySlot.onFace(first, face)),
                signal);
    }

    public static Couple<Frequency> key(ItemStack first, ItemStack second) {
        return Couple.create(Frequency.of(first), Frequency.of(second));
    }

    public static boolean isEmpty(Couple<Frequency> key) {
        return key.getFirst().getStack().isEmpty() && key.getSecond().getStack().isEmpty();
    }

    /** Lecturas de todos los sensores cargados con esta frecuencia, en cualquier dimensión. */
    public static List<SensorReading> readings(MinecraftServer server, Couple<Frequency> key) {
        List<Entry> found = new ArrayList<>();
        if (isEmpty(key))
            return List.of();
        for (ServerLevel level : server.getAllLevels())
            collect(level, key, found);
        found.sort(Comparator.comparingLong(Entry::order));
        List<SensorReading> readings = new ArrayList<>();
        for (Entry entry : found) {
            readings.add(entry.reading());
            if (readings.size() >= MAX_READINGS)
                break;
        }
        return readings;
    }

    private static void collect(ServerLevel level, Couple<Frequency> key, List<Entry> into) {
        Set<IRedstoneLinkable> network = Create.REDSTONE_LINK_NETWORK_HANDLER.networksIn(level).get(key);
        if (network == null)
            return;
        for (IRedstoneLinkable linkable : network) {
            if (!linkable.isAlive())
                continue;
            BlockPos pos = linkable.getLocation();
            if (!level.isLoaded(pos))
                continue;
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof ISensor sensor) {
                SensorReading reading = sensor.getReading();
                if (reading != null)
                    into.add(new Entry(pos.asLong(), reading));
            }
        }
    }

    private record Entry(long order, SensorReading reading) {
    }

    private SensorLinks() {
    }
}
