package com.kikomola.creatisfactory.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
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
        registrar.playToClient(CreditsPayload.TYPE, CreditsPayload.STREAM_CODEC, CreditsPayload::handle);
        registrar.playToClient(UpgradesPayload.TYPE, UpgradesPayload.STREAM_CODEC, UpgradesPayload::handle);
        registrar.playToServer(ChooseUpgradePayload.TYPE, ChooseUpgradePayload.STREAM_CODEC, ChooseUpgradePayload::handle);
        registrar.playToServer(TabletPayloads.Request.TYPE, TabletPayloads.Request.STREAM_CODEC, TabletPayloads.Request::handle);
        registrar.playToClient(TabletPayloads.Readings.TYPE, TabletPayloads.Readings.STREAM_CODEC, TabletPayloads.Readings::handle);
    }

    /** Envía solo si el cliente tiene el canal (los jugadores simulados de las pruebas no lo tienen). */
    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection != null && player.connection.hasChannel(payload.type()))
            PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToAll(MinecraftServer server, CustomPacketPayload payload) {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
            send(player, payload);
    }

    private CSPackets() {
    }
}
