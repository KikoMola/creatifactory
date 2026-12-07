package com.kikomola.creatisfactory.content.monitor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Histórico de 10 minutos: una muestra cada 10 segundos, 60 en total. */
public class SensorHistory {
    public static final int SAMPLE_INTERVAL = 20 * 10;
    public static final int SAMPLES = 60;

    private final ArrayDeque<Float> samples = new ArrayDeque<>();

    /** Guarda una muestra si toca en este tick. Devuelve true si se ha añadido. */
    public boolean tick(long gameTime, float value) {
        if (gameTime % SAMPLE_INTERVAL != 0)
            return false;
        add(value);
        return true;
    }

    public void add(float value) {
        samples.addLast(value);
        while (samples.size() > SAMPLES)
            samples.pollFirst();
    }

    public List<Float> values() {
        return new ArrayList<>(samples);
    }

    /** Hubo actividad (algún valor positivo) en los últimos 10 minutos. */
    public boolean hadActivity() {
        for (float value : samples)
            if (value > 0)
                return true;
        return false;
    }

    public void write(CompoundTag tag) {
        ListTag list = new ListTag();
        for (float value : samples)
            list.add(FloatTag.valueOf(value));
        tag.put("History", list);
    }

    public void read(CompoundTag tag) {
        samples.clear();
        for (Tag element : tag.getList("History", Tag.TAG_FLOAT))
            samples.addLast(((FloatTag) element).getAsFloat());
    }
}
