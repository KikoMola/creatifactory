package com.kikomola.creatisfactory.content.fluidmeter;

import com.simibubi.create.content.fluids.FlowSource;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.foundation.ICapabilityProvider;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Atribuye a los caudalímetros el fluido que mueven las redes de tuberías de Create.
 * <p>
 * {@code FluidNetworkMixin} avisa cada vez que una red llena un destino. Desde la tubería junto a ese destino
 * se recorre el camino hacia atrás siguiendo las conexiones con flujo entrante hasta la fuente; cada caudalímetro
 * que esté en ese camino suma lo transferido. Con ramas solo cuenta el fluido que pasa por la suya.
 */
public final class FluidMeterTracker {
    private static final int MAX_PATH = 1024;
    private static final Map<LevelAccessor, Set<BlockPos>> METERS = new WeakHashMap<>();

    static synchronized void add(LevelAccessor level, BlockPos pos) {
        METERS.computeIfAbsent(level, l -> new HashSet<>()).add(pos.immutable());
    }

    static synchronized void remove(LevelAccessor level, BlockPos pos) {
        Set<BlockPos> set = METERS.get(level);
        if (set != null)
            set.remove(pos);
    }

    private static synchronized boolean hasMeters(LevelAccessor level) {
        Set<BlockPos> set = METERS.get(level);
        return set != null && !set.isEmpty();
    }

    private static synchronized boolean isMeter(LevelAccessor level, BlockPos pos) {
        Set<BlockPos> set = METERS.get(level);
        return set != null && set.contains(pos);
    }

    /** Llamado desde la red de fluidos tras un {@code fill} real (no simulado). */
    public static void onFill(Level level, List<Pair<BlockFace, FlowSource>> targets, IFluidHandler handler,
                              FluidStack fluid, int amount) {
        if (level == null || level.isClientSide || amount <= 0 || !hasMeters(level))
            return;
        BlockFace target = findTarget(targets, handler);
        if (target == null)
            return;

        BlockPos current = target.getPos();
        Set<BlockPos> seen = new HashSet<>();
        for (int step = 0; step < MAX_PATH && seen.add(current); step++) {
            if (isMeter(level, current)) {
                BlockEntity be = level.getBlockEntity(current);
                if (be instanceof FluidMeterBlockEntity meter)
                    meter.recordTransfer(fluid, amount);
            }
            Direction from = inboundSide(level, current);
            if (from == null)
                break;
            current = current.relative(from);
        }
    }

    @Nullable
    private static BlockFace findTarget(List<Pair<BlockFace, FlowSource>> targets, IFluidHandler handler) {
        for (Pair<BlockFace, FlowSource> pair : targets) {
            FlowSource source = pair.getSecond();
            if (source == null)
                continue;
            ICapabilityProvider<IFluidHandler> provider = source.provideHandler();
            if (provider != null && provider.getCapability() == handler)
                return pair.getFirst();
        }
        return targets.size() == 1 ? targets.getFirst().getFirst() : null;
    }

    /** Lado por el que entra el fluido en esta tubería, o {@code null}. */
    @Nullable
    private static Direction inboundSide(Level level, BlockPos pos) {
        FluidTransportBehaviour transport = BlockEntityBehaviour.get(level, pos, FluidTransportBehaviour.TYPE);
        if (transport == null)
            return null;
        for (Direction side : Direction.values()) {
            PipeConnection connection = transport.getConnection(side);
            if (connection != null && !connection.getProvidedFluid().isEmpty())
                return side;
        }
        return null;
    }

    private FluidMeterTracker() {
    }
}
