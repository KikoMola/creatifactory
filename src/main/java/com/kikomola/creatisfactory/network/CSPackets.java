package com.kikomola.creatisfactory.network;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class CSPackets {
    public static final String VERSION = "1";

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(CSPackets::onRegister);
    }

    private static void onRegister(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToClient(ProgressPayload.TYPE, ProgressPayload.STREAM_CODEC, ProgressPayload::handle);
        registrar.playToServer(TabletPayloads.Request.TYPE, TabletPayloads.Request.STREAM_CODEC, TabletPayloads.Request::handle);
        registrar.playToClient(TabletPayloads.Readings.TYPE, TabletPayloads.Readings.STREAM_CODEC, TabletPayloads.Readings::handle);
    }

    private CSPackets() {
    }
}
