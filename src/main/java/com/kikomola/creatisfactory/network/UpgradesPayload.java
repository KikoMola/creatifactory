package com.kikomola.creatisfactory.network;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.upgrade.Upgrades;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Set;

/** Mejoras elegidas en el mundo, para que el cliente sepa qué recetas alternativas están abiertas. */
public record UpgradesPayload(List<ResourceLocation> unlocked) implements CustomPacketPayload {
    public static final Type<UpgradesPayload> TYPE = new Type<>(Creatisfactory.asResource("upgrades"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpgradesPayload> STREAM_CODEC =
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()).map(UpgradesPayload::new, UpgradesPayload::unlocked).cast();

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpgradesPayload payload, IPayloadContext context) {
        Upgrades.ClientView.set(Set.copyOf(payload.unlocked()));
    }
}
