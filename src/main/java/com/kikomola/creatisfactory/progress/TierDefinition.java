package com.kikomola.creatisfactory.progress;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Un tier de la progresión, leído de {@code data/<namespace>/creatisfactory/tiers/*.json}.
 *
 * <pre>{@code
 * {
 *   "tier": 0,
 *   "name": {"translate": "creatisfactory.tier.0"},
 *   "requires_phase": 0,
 *   "deliveries": [
 *     {"ingredient": {"item": "create:andesite_alloy"}, "count": 64}
 *   ],
 *   "unlocks": ["creatisfactory:belt_counter"]
 * }
 * }</pre>
 *
 * {@code unlocks} son los bloques que se pueden colocar al <b>completar</b> este tier. Los ids que no
 * existen se ignoran, así un datapack puede nombrar contenido de otros mods opcionales.
 * {@code requires_phase} es la fase del Gran Astrolabio que hay que haber construido para empezar el tier.
 */
public record TierDefinition(int tier, Component name, int requiresPhase, List<Delivery> deliveries,
                             List<ResourceLocation> unlocks) {

    public static final Codec<TierDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, 1000).fieldOf("tier").forGetter(TierDefinition::tier),
            ComponentSerialization.CODEC.fieldOf("name").forGetter(TierDefinition::name),
            Codec.intRange(0, 100).optionalFieldOf("requires_phase", 0).forGetter(TierDefinition::requiresPhase),
            Delivery.CODEC.listOf().fieldOf("deliveries").forGetter(TierDefinition::deliveries),
            ResourceLocation.CODEC.listOf().optionalFieldOf("unlocks", List.of()).forGetter(TierDefinition::unlocks)
    ).apply(i, TierDefinition::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TierDefinition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TierDefinition::tier,
            ComponentSerialization.STREAM_CODEC, TierDefinition::name,
            ByteBufCodecs.VAR_INT, TierDefinition::requiresPhase,
            Delivery.STREAM_CODEC.apply(ByteBufCodecs.list()), TierDefinition::deliveries,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), TierDefinition::unlocks,
            TierDefinition::new);

    public TierDefinition {
        deliveries = List.copyOf(deliveries);
        unlocks = List.copyOf(unlocks);
    }

    /** Items desbloqueados que existen en el registro. */
    public List<Item> unlockedItems() {
        List<Item> items = new ArrayList<>();
        for (ResourceLocation id : unlocks)
            BuiltInRegistries.ITEM.getOptional(id).ifPresent(items::add);
        return items;
    }

    public record Delivery(Ingredient ingredient, int count) {
        public static final Codec<Delivery> CODEC = RecordCodecBuilder.create(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Delivery::ingredient),
                Codec.intRange(1, 1_000_000).fieldOf("count").forGetter(Delivery::count)
        ).apply(i, Delivery::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Delivery> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Delivery::ingredient,
                ByteBufCodecs.VAR_INT, Delivery::count,
                Delivery::new);

        /** Item que representa la entrega en pantallas y renderers. */
        public ItemStack icon() {
            ItemStack[] items = ingredient.getItems();
            return items.length == 0 ? ItemStack.EMPTY : items[0];
        }
    }
}
