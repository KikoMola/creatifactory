package com.kikomola.creatisfactory.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * Una mejora que puede salir al analizar un Cilindro de memoria. Se define en
 * {@code data/<ns>/creatisfactory/upgrades/<id>.json}:
 * <pre>
 * {
 *   "type": "recipe" | "modifier" | "item",
 *   "name": {"translate": "..."}, "description": {"translate": "..."},
 *   "icon": "minecraft:iron_ingot",
 *   "weight": 10, "requires_tier": 0,
 *   "modifier": "buffer_capacity", "value": 1.25,      (solo modifier)
 *   "items": [{"id": "create:brass_ingot", "count": 16}] (solo item)
 * }
 * </pre>
 * Las de tipo recipe no hacen nada por sí solas: las recetas {@code creatisfactory:locked} miran si está elegida.
 */
public record UpgradeDefinition(Type type, Component name, Component description, Item icon, int weight,
                                int requiresTier, Optional<String> modifier, float value, List<ItemStack> items) {

    public static final Codec<UpgradeDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Type.CODEC.fieldOf("type").forGetter(UpgradeDefinition::type),
            ComponentSerialization.CODEC.fieldOf("name").forGetter(UpgradeDefinition::name),
            ComponentSerialization.CODEC.optionalFieldOf("description", Component.empty()).forGetter(UpgradeDefinition::description),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("icon").forGetter(UpgradeDefinition::icon),
            Codec.intRange(1, 1000).optionalFieldOf("weight", 10).forGetter(UpgradeDefinition::weight),
            Codec.INT.optionalFieldOf("requires_tier", 0).forGetter(UpgradeDefinition::requiresTier),
            Codec.STRING.optionalFieldOf("modifier").forGetter(UpgradeDefinition::modifier),
            Codec.FLOAT.optionalFieldOf("value", 1f).forGetter(UpgradeDefinition::value),
            ItemStack.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(UpgradeDefinition::items)
    ).apply(i, UpgradeDefinition::new));

    public enum Type implements StringRepresentable {
        RECIPE, MODIFIER, ITEM;

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Lo que el cliente necesita para pintar una opción. */
    public record Choice(ResourceLocation id, Type type, Component name, Component description, Item icon) {
        public static final Codec<Choice> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("id").forGetter(Choice::id),
                Type.CODEC.fieldOf("type").forGetter(Choice::type),
                ComponentSerialization.CODEC.fieldOf("name").forGetter(Choice::name),
                ComponentSerialization.CODEC.fieldOf("description").forGetter(Choice::description),
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("icon").forGetter(Choice::icon)
        ).apply(i, Choice::new));
    }

    public Choice choice(ResourceLocation id) {
        return new Choice(id, type, name, description, icon);
    }
}
