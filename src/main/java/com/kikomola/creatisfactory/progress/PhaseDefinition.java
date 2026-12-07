package com.kikomola.creatisfactory.progress;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/**
 * Una fase del Gran Astrolabio, definida en {@code data/<ns>/creatisfactory/phases/<id>.json}:
 * <pre>
 * {"phase": 1, "name": {...}, "description": {...}, "requires_tier": 3,
 *  "deliveries": [{"ingredient": {...}, "count": 128}]}
 * </pre>
 * Se puede construir cuando la anterior está hecha y el tier en curso es al menos {@code requires_tier}.
 */
public record PhaseDefinition(int phase, Component name, Component description, int requiresTier,
                              List<TierDefinition.Delivery> deliveries) {

    public static final Codec<PhaseDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 100).fieldOf("phase").forGetter(PhaseDefinition::phase),
            ComponentSerialization.CODEC.fieldOf("name").forGetter(PhaseDefinition::name),
            ComponentSerialization.CODEC.optionalFieldOf("description", Component.empty()).forGetter(PhaseDefinition::description),
            Codec.intRange(0, 1000).optionalFieldOf("requires_tier", 0).forGetter(PhaseDefinition::requiresTier),
            TierDefinition.Delivery.CODEC.listOf().fieldOf("deliveries").forGetter(PhaseDefinition::deliveries)
    ).apply(i, PhaseDefinition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PhaseDefinition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PhaseDefinition::phase,
            ComponentSerialization.STREAM_CODEC, PhaseDefinition::name,
            ComponentSerialization.STREAM_CODEC, PhaseDefinition::description,
            ByteBufCodecs.VAR_INT, PhaseDefinition::requiresTier,
            TierDefinition.Delivery.STREAM_CODEC.apply(ByteBufCodecs.list()), PhaseDefinition::deliveries,
            PhaseDefinition::new);

    public PhaseDefinition {
        deliveries = List.copyOf(deliveries);
    }
}
