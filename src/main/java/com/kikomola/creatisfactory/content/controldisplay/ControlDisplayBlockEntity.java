package com.kikomola.creatisfactory.content.controldisplay;

import com.kikomola.creatisfactory.content.monitor.PanelSlot;
import com.kikomola.creatisfactory.content.monitor.SensorLinks;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.mojang.serialization.Codec;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Cada panel tiene su propia frecuencia; la pantalla completa muestra los sensores de todas las frecuencias de
 * sus paneles. El panel de abajo a la izquierda es el controlador: recoge las lecturas y las pinta.
 */
public class ControlDisplayBlockEntity extends SmartBlockEntity {
    public static final int MAX_SIZE = 8;
    private static final int SHAPE_INTERVAL = 10;
    private static final int READ_INTERVAL = 20;
    private static final Codec<List<SensorReading>> READINGS_CODEC = SensorReading.CODEC.listOf();

    private LinkBehaviour link;

    // Forma del multibloque (se calcula en los dos lados)
    private BlockPos controller;
    private int width = 1;
    private int height = 1;

    // Solo en el controlador, sincronizado
    private List<SensorReading> readings = List.of();
    private boolean alert;

    public ControlDisplayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        controller = pos;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Ranuras pequeñas en la esquina de abajo a la izquierda del panel
        link = LinkBehaviour.receiver(this, ValueBoxTransform.Dual.makeSlots(first -> new PanelSlot(first,
                        s -> s.getValue(ControlDisplayBlock.FACING), 2.5f, 2.5f, 6, 2.5f, ControlDisplayBlock.DEPTH - 8, .25f)),
                signal -> {
                });
        behaviours.add(link);
    }

    private Direction facing() {
        return getBlockState().getValue(ControlDisplayBlock.FACING);
    }

    /** Dirección "derecha" vista desde delante de la pantalla. */
    public static Direction right(Direction facing) {
        return facing.getCounterClockWise();
    }

    private boolean isPanel(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof ControlDisplayBlock && state.getValue(ControlDisplayBlock.FACING) == facing();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        long now = level.getGameTime();
        if ((now + worldPosition.hashCode()) % SHAPE_INTERVAL == 0)
            updateShape();
        if (!level.isClientSide && isController() && now % READ_INTERVAL == 0)
            gatherReadings();
    }

    @Override
    public void initialize() {
        super.initialize();
        updateShape();
    }

    /** Busca el panel de abajo a la izquierda y, si es este, mide el rectángulo. */
    void updateShape() {
        Direction left = right(facing()).getOpposite();
        BlockPos pos = worldPosition;
        for (int i = 0; i < MAX_SIZE * 4; i++) {
            if (isPanel(pos.relative(left)))
                pos = pos.relative(left);
            else if (isPanel(pos.below()))
                pos = pos.below();
            else
                break;
        }
        controller = pos;
        if (!isController())
            return;
        Direction right = right(facing());
        int w = 1;
        while (w < MAX_SIZE && isPanel(worldPosition.relative(right, w)))
            w++;
        int h = 1;
        while (h < MAX_SIZE && isPanel(worldPosition.above(h)))
            h++;
        width = w;
        height = h;
    }

    public boolean isController() {
        return worldPosition.equals(controller);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<SensorReading> getReadings() {
        return readings;
    }

    /** Posiciones de los paneles del rectángulo (solo tiene sentido en el controlador). */
    public List<BlockPos> panels() {
        List<BlockPos> list = new ArrayList<>();
        Direction right = right(facing());
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                list.add(worldPosition.relative(right, x).above(y));
        return list;
    }

    private void gatherReadings() {
        MinecraftServer server = level.getServer();
        if (server == null)
            return;
        Set<Couple<Frequency>> keys = new LinkedHashSet<>();
        for (BlockPos pos : panels()) {
            if (level.getBlockEntity(pos) instanceof ControlDisplayBlockEntity panel) {
                Couple<Frequency> key = panel.link.getNetworkKey();
                if (!SensorLinks.isEmpty(key))
                    keys.add(key);
            }
        }
        List<SensorReading> collected = new ArrayList<>();
        for (Couple<Frequency> key : keys)
            for (SensorReading reading : SensorLinks.readings(server, key))
                if (collected.size() < SensorLinks.MAX_READINGS)
                    collected.add(reading);

        boolean newAlert = collected.stream().anyMatch(SensorReading::alert);
        boolean alertChanged = newAlert != alert;
        boolean changed = !collected.equals(readings) || alertChanged;
        readings = List.copyOf(collected);
        alert = newAlert;
        if (alertChanged)
            for (BlockPos pos : panels())
                level.updateNeighborsAt(pos, getBlockState().getBlock());
        if (changed)
            sendData();
    }

    /** Algún sensor de la pantalla está en alerta (cualquier panel lo consulta a su controlador). */
    public boolean isAlertActive() {
        if (isController())
            return alert;
        return level != null && level.getBlockEntity(controller) instanceof ControlDisplayBlockEntity c
                && c.isController() && c.alert;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(MAX_SIZE);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Alert", alert);
        if (!readings.isEmpty())
            READINGS_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), readings)
                    .result().ifPresent(t -> tag.put("Readings", t));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        alert = tag.getBoolean("Alert");
        readings = tag.contains("Readings")
                ? READINGS_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("Readings"))
                .result().orElse(List.of())
                : List.of();
    }
}
