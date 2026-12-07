package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.ending.Ending;
import com.kikomola.creatisfactory.content.meteor.MeteorData;
import com.kikomola.creatisfactory.content.meteor.Meteors;
import com.kikomola.creatisfactory.progress.PhaseManager;
import com.kikomola.creatisfactory.progress.ProgressData;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import com.kikomola.creatisfactory.progress.TierManager;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/** Pruebas del hito 7: meteoritos, fases 3-4, tier 7 y final. */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class MeteorGameTests {

    @GameTest(template = CSGameTests.FLOOR, batch = "meteor_impact")
    public static void meteorImpactLeavesFragments(GameTestHelper helper) {
        int fragments = Meteors.impact(helper.getLevel(), helper.absolutePos(new BlockPos(4, 1, 2)));
        helper.assertTrue(fragments >= 1, "El cráter no tiene fragmentos");
        helper.assertTrue(helper.getLevel().getBlockState(helper.absolutePos(new BlockPos(4, 3, 2))).isAir(), "No hay cráter");

        LootTable loot = helper.getLevel().getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, Creatisfactory.asResource("blocks/meteorite_fragment")));
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.IRON_PICKAXE))
                .withParameter(LootContextParams.BLOCK_STATE, CSBlocks.METEORITE_FRAGMENT.getDefaultState())
                .create(LootContextParamSets.BLOCK);
        List<ItemStack> drops = loot.getRandomItems(params);
        helper.assertTrue(drops.size() == 1 && drops.getFirst().is(CSItems.METEORIC_IRON.get())
                && drops.getFirst().getCount() >= 1, "Botín del fragmento: " + drops);
        helper.succeed();
    }

    /** Sin la fase 3 no se programa nada; con ella el primer meteorito queda en el calendario. */
    @GameTest(template = CSGameTests.FLOOR, batch = "progress_meteor")
    public static void meteorsNeedOpticsPhase(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        MeteorData data = MeteorData.get(server);
        data.reset();
        Progression.setPhase(server, 2);
        Meteors.tick(server);
        helper.assertTrue(data.nextImpact() < 0 && !Meteors.isActive(server), "Hay meteoritos sin la fase 3");
        Progression.setPhase(server, 3);
        Meteors.tick(server);
        helper.assertTrue(Meteors.isActive(server) && data.nextImpact() > helper.getLevel().getGameTime(),
                "No se ha programado el primer meteorito");
        data.reset();
        Progression.setPhase(server, 0);
        helper.succeed();
    }

    @GameTest(template = CSGameTests.FLOOR)
    public static void endgameDataLoads(GameTestHelper helper) {
        helper.assertTrue(PhaseManager.phases().size() == 4, "Fases: " + PhaseManager.phases().size());
        TierDefinition seven = TierManager.tiers().stream().filter(t -> t.tier() == 7).findFirst().orElse(null);
        helper.assertTrue(seven != null && seven.deliveries().size() == 2 && seven.requiresPhase() == 3, "Tier 7: " + seven);
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("mixing/celestial_alloy", "sequenced_assembly/celestial_core"))
            helper.assertTrue(recipes.byKey(Creatisfactory.asResource(id)).isPresent(), "Falta la receta " + id);
        helper.succeed();
    }

    /** Al terminar el Astrolabio se abre la receta del motor creativo. */
    @GameTest(template = CSGameTests.FLOOR, batch = "upgrades_ending")
    public static void endingUnlocksCreativeRecipes(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ProgressData.get(server).removeUpgrade(Ending.CREATIVE_UNLOCK);
        List<ItemStack> grid = new ArrayList<>();
        ItemStack alloy = CSItems.CELESTIAL_ALLOY.asStack();
        for (int i = 0; i < 9; i++)
            grid.add(alloy.copy());
        grid.set(4, CSItems.CELESTIAL_CORE.asStack());
        grid.set(7, AllBlocks.SHAFT.asStack());
        CraftingInput input = CraftingInput.of(3, 3, grid);
        helper.assertTrue(recipes(helper, input).isEmpty(), "El motor creativo debería estar bloqueado");
        Ending.finish(server);
        var recipe = recipes(helper, input);
        helper.assertTrue(recipe.isPresent() && recipe.get().value().assemble(input, helper.getLevel().registryAccess())
                .is(AllBlocks.CREATIVE_MOTOR.asItem()), "El motor creativo no se puede fabricar tras el final");
        ProgressData.get(server).removeUpgrade(Ending.CREATIVE_UNLOCK);
        helper.succeed();
    }

    private static java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe>> recipes(
            GameTestHelper helper, CraftingInput input) {
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
    }
}
