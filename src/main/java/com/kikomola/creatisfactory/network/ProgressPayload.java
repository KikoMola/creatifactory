package com.kikomola.creatisfactory.network;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.progress.ProgressSnapshot;
import com.kikomola.creatisfactory.progress.Progression;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

/** Servidor → cliente: tiers definidos, tier en curso, entregas y fase del Astrolabio. */
public record ProgressPayload(ProgressSnapshot snapshot, Map<Integer, Integer> phaseDelivered) implements CustomPacketPayload {
    public static final Type<ProgressPayload> TYPE = new Type<>(Creatisfactory.asResource("progress"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProgressPayload> STREAM_CODEC = StreamCodec.composite(
            ProgressSnapshot.STREAM_CODEC, ProgressPayload::snapshot,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.VAR_INT, ByteBufCodecs.VAR_INT), ProgressPayload::phaseDelivered,
            ProgressPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ProgressPayload payload, IPayloadContext context) {
        Progression.ClientView.set(payload.snapshot(), Map.copyOf(payload.phaseDelivered()));
    }
}
