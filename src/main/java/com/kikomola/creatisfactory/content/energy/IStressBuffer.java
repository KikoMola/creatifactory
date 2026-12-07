package com.kikomola.creatisfactory.content.energy;

/** Bloque de la red cinética que almacena energía (volante de inercia, batería de muelle). En SU·s. */
public interface IStressBuffer {
    float getStoredEnergy();

    float getEnergyCapacity();
}
