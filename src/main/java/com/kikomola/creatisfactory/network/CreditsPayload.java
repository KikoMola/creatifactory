package com.kikomola.creatisfactory.network;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.ending.EndingClientHooks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Abre la pantalla de créditos. */
public record CreditsPayload() implements CustomPacketPayload {
    public static final Type<CreditsPayload> TYPE = new Type<>(Creatisfactory.asResource("credits"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CreditsPayload> STREAM_CODEC = StreamCodec.unit(new CreditsPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CreditsPayload payload, IPayloadContext context) {
        EndingClientHooks.showCredits();
    }
}
