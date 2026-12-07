package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.recipe.LockedRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CSRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Creatisfactory.ID);

    public static final DeferredHolder<RecipeSerializer<?>, LockedRecipe.Serializer> LOCKED =
            SERIALIZERS.register("locked", LockedRecipe.Serializer::new);

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }

    private CSRecipes() {
    }
}
