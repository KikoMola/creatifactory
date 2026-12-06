package com.kikomola.creatisfactory.content.beltcounter;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * Máximo del contador (caudal que da redstone 15) con una barra compacta de dos filas:
 * de 1 en 1 hasta 100 y de 10 en 10 hasta 1000. La barra estándar de Create tiene una muesca
 * por valor, y con 1000 valores ocupa toda la pantalla.
 */
public class BeltCounterMaxRateBehaviour extends ScrollValueBehaviour {
    public static final int COLUMNS = 100;
    private static final int[] STEP = {1, 10};
    public static final int MAX = COLUMNS * STEP[STEP.length - 1];

    public BeltCounterMaxRateBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
        between(1, MAX);
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        List<Component> rows = List.of(
                Component.translatable("creatisfactory.belt_counter.max_rate.fine"),
                Component.translatable("creatisfactory.belt_counter.max_rate.coarse"));
        return new ValueSettingsBoard(label, COLUMNS, 10, rows, new ValueSettingsFormatter(this::formatSettings));
    }

    @Override
    public void setValueSettings(Player player, ValueSettings settings, boolean ctrlDown) {
        if (settings.equals(getValueSettings()))
            return;
        setValue(toValue(settings));
        playFeedbackSound(this);
    }

    @Override
    public ValueSettings getValueSettings() {
        int value = getValue();
        if (value <= COLUMNS)
            return new ValueSettings(0, value);
        return new ValueSettings(1, Mth.clamp(Math.round(value / (float) STEP[1]), 1, COLUMNS));
    }

    private static int toValue(ValueSettings settings) {
        int row = Mth.clamp(settings.row(), 0, STEP.length - 1);
        return Mth.clamp(settings.value() * STEP[row], 1, MAX);
    }

    private MutableComponent formatSettings(ValueSettings settings) {
        return Component.literal(toValue(settings) + "/min");
    }
}
