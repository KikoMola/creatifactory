package com.kikomola.creatisfactory.content.energy;

import com.kikomola.creatisfactory.content.monitor.ISensor;
import com.kikomola.creatisfactory.content.monitor.SensorHistory;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Almacén de energía cinética. Mientras la red tiene fuerza de sobra, consume parte de ese sobrante y lo guarda
 * (en SU·s). Cuando la red se queda sin fuente (el viento para) o se sobrecarga, pasa a ser un generador a la
 * velocidad que recordaba y devuelve lo guardado. Vuelve a cargar cuando las otras fuentes cubren la demanda.
 */
public abstract class StressBufferBlockEntity extends GeneratingKineticBlockEntity implements IStressBuffer, ISensor {
    private static final int CHARGE_UPDATE_INTERVAL = 10;
    private static final int START_DISCHARGE_DELAY = 3;
    private static final int STOP_DISCHARGE_DELAY = 20;
    /** Parte del sobrante que se usa para cargar; el resto queda libre para que arranquen máquinas. */
    private static final float SPARE_SHARE = 0.75f;

    protected LinkBehaviour link;
    protected final SensorHistory history = new SensorHistory();

    protected float stored;
    private float chargeDraw;
    private float delivered;
    private float rememberedSpeed;
    private boolean discharging;
    private int startTimer;
    private int coveredTimer;
    private float lastSentFraction = -1;

    protected StressBufferBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Máximo que absorbe cargando, en SU. */
    protected abstract float maxCharge();

    /** Máximo que entrega descargando, en SU. */
    protected abstract float maxDischarge();

    @Nullable
    protected abstract ValueBoxTransform.Dual linkSlot(boolean first);

    /** Las baterías apiladas solo hacen caso al bloque de abajo; los demás son eje pasivo. */
    public boolean isActiveBuffer() {
        return true;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        if (linkSlot(true) != null) {
            link = LinkBehaviour.transmitter(this, ValueBoxTransform.Dual.makeSlots(this::linkSlot),
                    () -> isAlert() ? 15 : 0);
            behaviours.add(link);
        }
    }

    // ----- Red cinética -----

    @Override
    public float getGeneratedSpeed() {
        return discharging ? rememberedSpeed : 0;
    }

    @Override
    public float calculateStressApplied() {
        float speed = Math.abs(getTheoreticalSpeed());
        float impact = discharging || speed == 0 ? 0 : chargeDraw / speed;
        lastStressApplied = impact;
        return impact;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = discharging && rememberedSpeed != 0 ? maxDischarge() / Math.abs(rememberedSpeed) : 0;
        lastCapacityProvided = capacity;
        return capacity;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        // El impacto va por RPM: si cambia la velocidad hay que recalcularlo para no consumir de más
        if (!discharging && chargeDraw > 0 && hasNetwork() && getTheoreticalSpeed() != 0)
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (!isActiveBuffer()) {
            if (discharging)
                stopDischarging();
            if (chargeDraw > 0)
                setChargeDraw(0);
            return;
        }
        if (discharging)
            tickDischarging();
        else
            tickCharging();

        stored = Math.max(0, Math.min(getEnergyCapacity(), stored));
        long now = level.getGameTime();
        history.tick(now, stored);
        float fraction = fraction();
        if (now % 20 == 0 && Math.abs(fraction - lastSentFraction) > 0.005f) {
            lastSentFraction = fraction;
            sendData();
        }
    }

    private boolean redstoneLocked() {
        return level.hasNeighborSignal(worldPosition);
    }

    private void tickCharging() {
        float speed = getTheoreticalSpeed();
        if (speed != 0 && !overStressed)
            rememberedSpeed = speed;

        boolean noSource = speed == 0 && !hasSource();
        boolean wantDischarge = stored > 0 && rememberedSpeed != 0 && !redstoneLocked() && (noSource || overStressed);
        if (wantDischarge) {
            if (chargeDraw > 0)
                setChargeDraw(0);
            if (++startTimer >= START_DISCHARGE_DELAY)
                startDischarging();
            return;
        }
        startTimer = 0;

        if (overStressed) {
            if (chargeDraw > 0)
                setChargeDraw(0);
            return;
        }
        if (speed == 0) {
            chargeDraw = 0;
            return;
        }
        if (level.getGameTime() % CHARGE_UPDATE_INTERVAL == 0) {
            float room = getEnergyCapacity() - stored;
            float spare = capacity - stress + chargeDraw;
            float target = Math.min(maxCharge(), spare * SPARE_SHARE);
            target = Math.min(target, room * 2);
            if (target < 1 || redstoneLocked())
                target = 0;
            if (Math.abs(target - chargeDraw) >= Math.max(1, chargeDraw * 0.05f))
                setChargeDraw(target);
        }
        stored += chargeDraw / 20f;
    }

    private void tickDischarging() {
        float ownCapacity = maxDischarge();
        float others = Math.max(0, capacity - ownCapacity);
        delivered = Math.max(0, Math.min(ownCapacity, stress - others));
        stored -= delivered / 20f;

        if (stored <= 0 || redstoneLocked()) {
            stored = Math.max(0, stored);
            stopDischarging();
            return;
        }
        // Las otras fuentes vuelven a cubrir la demanda: a cargar otra vez
        if (others > 0 && others >= stress) {
            if (++coveredTimer >= STOP_DISCHARGE_DELAY)
                stopDischarging();
        } else {
            coveredTimer = 0;
        }
    }

    private void setChargeDraw(float draw) {
        chargeDraw = draw;
        if (hasNetwork() && getTheoreticalSpeed() != 0)
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    private void startDischarging() {
        discharging = true;
        chargeDraw = 0;
        startTimer = 0;
        coveredTimer = 0;
        updateGeneratedRotation();
    }

    private void stopDischarging() {
        discharging = false;
        delivered = 0;
        coveredTimer = 0;
        startTimer = 0;
        updateGeneratedRotation();
    }

    // ----- Lecturas -----

    @Override
    public float getStoredEnergy() {
        return isActiveBuffer() ? stored : 0;
    }

    public float getChargeDraw() {
        return chargeDraw;
    }

    @Override
    public float getElasticStress() {
        return discharging ? 0 : chargeDraw;
    }

    public float getDelivered() {
        return delivered;
    }

    public boolean isDischarging() {
        return discharging;
    }

    public float fraction() {
        float max = getEnergyCapacity();
        return max <= 0 ? 0 : Math.min(1, stored / max);
    }

    public boolean isAlert() {
        return discharging && fraction() < 0.1f;
    }

    @Override
    @Nullable
    public SensorReading getReading() {
        if (!isActiveBuffer())
            return null;
        return new SensorReading(getBlockState().getBlock().getName(), SensorReading.Kind.BATTERY, stored,
                getEnergyCapacity(), "SU·s", isAlert(), history.values());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!isActiveBuffer())
            return added;
        tooltip.add(Component.literal("    ").append(Component.translatable("creatisfactory.buffer.stored",
                SensorReading.format(stored), SensorReading.format(getEnergyCapacity()),
                Math.round(fraction() * 100) + "%")).withStyle(ChatFormatting.GRAY));
        Component state = discharging
                ? Component.translatable("creatisfactory.buffer.discharging", SensorReading.format(delivered)).withStyle(ChatFormatting.GOLD)
                : chargeDraw > 0
                ? Component.translatable("creatisfactory.buffer.charging", SensorReading.format(chargeDraw)).withStyle(ChatFormatting.AQUA)
                : Component.translatable("creatisfactory.buffer.idle").withStyle(ChatFormatting.DARK_GRAY);
        tooltip.add(Component.literal("    ").append(state));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Stored", stored);
        tag.putFloat("ChargeDraw", chargeDraw);
        tag.putFloat("Delivered", delivered);
        tag.putFloat("RememberedSpeed", rememberedSpeed);
        tag.putBoolean("Discharging", discharging);
        if (!clientPacket)
            history.write(tag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        stored = tag.getFloat("Stored");
        chargeDraw = tag.getFloat("ChargeDraw");
        delivered = tag.getFloat("Delivered");
        rememberedSpeed = tag.getFloat("RememberedSpeed");
        discharging = tag.getBoolean("Discharging");
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            history.read(tag);
    }
}
