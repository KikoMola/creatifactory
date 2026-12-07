package com.kikomola.creatisfactory.recipe;

import com.kikomola.creatisfactory.registry.CSRecipes;
import com.kikomola.creatisfactory.upgrade.Upgrades;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Receta de mesa de crafteo alternativa: funciona igual que la receta que envuelve, pero solo cuando la mejora
 * {@link #upgrade} se ha elegido en un Analizador de cilindros.
 * <pre>
 * {"type": "creatisfactory:locked", "upgrade": "creatisfactory:alt_steel", "recipe": { ...receta normal... }}
 * </pre>
 */
public record LockedRecipe(ResourceLocation upgrade, CraftingRecipe recipe) implements CraftingRecipe {

    private static final MapCodec<CraftingRecipe> INNER = Recipe.CODEC.comapFlatMap(
            r -> r instanceof CraftingRecipe crafting && !(r instanceof LockedRecipe)
                    ? DataResult.success(crafting)
                    : DataResult.error(() -> "La receta envuelta tiene que ser de mesa de crafteo"),
            r -> r).fieldOf("recipe");

    public static final MapCodec<LockedRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceLocation.CODEC.fieldOf("upgrade").forGetter(LockedRecipe::upgrade),
            INNER.forGetter(LockedRecipe::recipe)
    ).apply(i, LockedRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, LockedRecipe> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, LockedRecipe::upgrade,
            Recipe.STREAM_CODEC.map(r -> (CraftingRecipe) r, r -> r), LockedRecipe::recipe,
            LockedRecipe::new);

    public boolean isUnlocked(Level level) {
        return Upgrades.isUnlocked(level, upgrade);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return isUnlocked(level) && recipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return recipe.assemble(input, registries);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return recipe.canCraftInDimensions(width, height);
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return recipe.getResultItem(registries);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return recipe.getIngredients();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return recipe.getRemainingItems(input);
    }

    @Override
    public CraftingBookCategory category() {
        return recipe.category();
    }

    @Override
    public String getGroup() {
        return recipe.getGroup();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CSRecipes.LOCKED.get();
    }

    public static class Serializer implements RecipeSerializer<LockedRecipe> {
        @Override
        public MapCodec<LockedRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LockedRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
