package com.kikomola.creatisfactory.content.energy;

/** Bloque de la red cinética que almacena energía (volante de inercia, batería de muelle). En SU·s. */
public interface IStressBuffer {
    float getStoredEnergy();

    float getEnergyCapacity();

    /** Estrés que consume ahora mismo cargando y que soltaría si otra máquina lo necesitara. */
    default float getElasticStress() {
        return 0;
    }
}
