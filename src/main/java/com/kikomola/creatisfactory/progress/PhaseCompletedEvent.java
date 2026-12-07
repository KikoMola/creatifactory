package com.kikomola.creatisfactory.progress;

import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.Event;

/** Se lanza en el bus del juego al completar una fase del Astrolabio (p. ej. para activar los meteoritos). */
public class PhaseCompletedEvent extends Event {
    private final MinecraftServer server;
    private final int phase;

    public PhaseCompletedEvent(MinecraftServer server, int phase) {
        this.server = server;
        this.phase = phase;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public int getPhase() {
        return phase;
    }
}
