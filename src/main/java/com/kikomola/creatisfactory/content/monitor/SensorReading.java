package com.kikomola.creatisfactory.content.monitor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/**
 * Lectura de un sensor tal como la ven la Pantalla de control y la Tablilla del ingeniero.
 *
 * @param label   qué mide (p. ej. el item principal de la cinta o el nombre del almacén)
 * @param kind    tipo de sensor, para el icono y el color
 * @param value   valor actual
 * @param max     referencia para la barra (0 si no tiene)
 * @param unit    unidad corta ("/min", "mB/min", "SU"...)
 * @param alert   el sensor está en alerta (línea parada, red sobrecargada, almacén bajo o lleno)
 * @param history muestras de los últimos 10 minutos, de la más antigua a la más reciente
 */
public record SensorReading(Component label, Kind kind, double value, double max, String unit, boolean alert,
                            List<Float> history) {

    public static final Codec<SensorReading> CODEC = RecordCodecBuilder.create(i -> i.group(
            ComponentSerialization.CODEC.fieldOf("label").forGetter(SensorReading::label),
            Codec.STRING.xmap(Kind::byName, Kind::name).fieldOf("kind").forGetter(SensorReading::kind),
            Codec.DOUBLE.fieldOf("value").forGetter(SensorReading::value),
            Codec.DOUBLE.fieldOf("max").forGetter(SensorReading::max),
            Codec.STRING.fieldOf("unit").forGetter(SensorReading::unit),
            Codec.BOOL.fieldOf("alert").forGetter(SensorReading::alert),
            Codec.FLOAT.listOf().fieldOf("history").forGetter(SensorReading::history)
    ).apply(i, SensorReading::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SensorReading> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public SensorReading {
        history = List.copyOf(history);
    }

    /** Fracción para las barras (0–1), o -1 si no hay máximo. */
    public float fraction() {
        if (max <= 0)
            return -1;
        return (float) Math.max(0, Math.min(1, value / max));
    }

    /** Valor con su unidad, compacto: "1.2k/min", "512 SU". */
    public String valueText() {
        return format(value) + (unit.startsWith("/") ? "" : " ") + unit;
    }

    public static String format(double value) {
        double abs = Math.abs(value);
        if (abs >= 1_000_000)
            return trim(value / 1_000_000) + "M";
        if (abs >= 10_000)
            return trim(value / 1000) + "k";
        if (abs >= 100 || value == Math.rint(value))
            return String.valueOf(Math.round(value));
        return trim(value);
    }

    private static String trim(double value) {
        String text = String.format(java.util.Locale.ROOT, "%.1f", value);
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }

    public enum Kind {
        BELT(0xFF7FD8EE), FLUID(0xFF5A8CF0), STRESS(0xFFE3B341), STORAGE(0xFF6CC24A), BATTERY(0xFFD97CE0);

        public final int color;

        Kind(int color) {
            this.color = color;
        }

        static Kind byName(String name) {
            for (Kind kind : values())
                if (kind.name().equals(name))
                    return kind;
            return BELT;
        }
    }
}
