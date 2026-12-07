package com.kikomola.creatisfactory.content.monitor;

import org.jetbrains.annotations.Nullable;

/**
 * Bloque que publica una lectura en una frecuencia. La frecuencia se pone como en los Redstone Links de Create:
 * dos items en las ranuras del bloque. Las pantallas y tablillas con la misma frecuencia ven la lectura.
 */
public interface ISensor {
    /** Lectura actual, o {@code null} si el sensor aún no tiene datos. */
    @Nullable
    SensorReading getReading();
}
