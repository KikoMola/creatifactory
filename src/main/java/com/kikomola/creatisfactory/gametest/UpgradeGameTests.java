package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.analyzer.CylinderAnalyzerBlockEntity;
import com.kikomola.creatisfactory.progress.ProgressData;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSItems;
import com.kikomola.creatisfactory.upgrade.UpgradeDefinition;
import com.kikomola.creatisfactory.upgrade.UpgradeManager;
import com.kikomola.creatisfactory.upgrade.Upgrades;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/** Pruebas del hito 5: estructuras, cilindros, analizador, mejoras y recetas alternativas. */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class UpgradeGameTests {

    private static ResourceLocation id(String path) {
        return Creatisfactory.asResource(path);
    }

    @GameTest(template = CSGameTests.FLOOR, batch = "upgrades_pool")
    public static void upgradePoolLoadsAndRolls(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        helper.assertTrue(UpgradeManager.all().size() == 8, "Mejoras cargadas: " + UpgradeManager.all().keySet());
        int tier = ProgressData.get(server).currentTier();
        for (int i = 0; i < 20; i++) {
            List<ResourceLocation> rolled = Upgrades.roll(server, helper.getLevel().random);
            helper.assertTrue(rolled.size() <= Upgrades.CHOICES, "Demasiadas opciones");
            helper.assertTrue(new HashSet<>(rolled).size() == rolled.size(), "Opciones repetidas: " + rolled);
            for (ResourceLocation up : rolled) {
                UpgradeDefinition def = UpgradeManager.get(up);
                helper.assertTrue(def.requiresTier() <= tier, up + " pide el tier " + def.requiresTier());
                helper.assertFalse(Upgrades.unlocked(server).contains(up), up + " ya estaba elegida");
            }
        }
        helper.succeed();
    }

    /** La receta alternativa de rodamientos no existe hasta elegir su mejora. */
    @GameTest(template = CSGameTests.FLOOR, batch = "upgrades_recipe")
    public static void lockedRecipeNeedsUpgrade(GameTestHelper helper) {
        ResourceLocation upgrade = id("alt_ball_bearing");
        ProgressData data = ProgressData.get(helper.getLevel().getServer());
        data.removeUpgrade(upgrade);
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.IRON_INGOT), AllItems.SAND_PAPER.asStack()));

        helper.assertTrue(helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel()).isEmpty(), "La receta debería estar bloqueada");
        data.addUpgrade(upgrade);
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "La receta debería funcionar con la mejora elegida");
        ItemStack result = recipe.get().value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(CSItems.BALL_BEARING.get()) && result.getCount() == 6, "Resultado: " + result);
        data.removeUpgrade(upgrade);
        helper.succeed();
    }

    /** Sin giro el análisis no avanza. */
    @GameTest(template = CSGameTests.FLOOR, batch = "upgrades_analyzer_idle", timeoutTicks = 100)
    public static void analyzerPausesWithoutRotation(GameTestHelper helper) {
        BlockPos analyzer = new BlockPos(2, 2, 2);
        helper.setBlock(analyzer, CSBlocks.CYLINDER_ANALYZER.getDefaultState());
        helper.runAfterDelay(2, () -> {
            IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(analyzer), Direction.UP);
            ItemStack rest = handler.insertItem(0, CSItems.MEMORY_CYLINDER.asStack(3), false);
            helper.assertTrue(rest.getCount() == 2, "Solo debería aceptar un cilindro");
        });
        helper.runAtTickTime(60, () -> {
            CylinderAnalyzerBlockEntity be = helper.getBlockEntity(analyzer);
            helper.assertTrue(be.hasCylinder() && be.getProgress() == 0, "Progreso sin giro: " + be.getProgress());
            helper.succeed();
        });
    }

    /** Motor bajo el analizador: termina, ofrece hasta tres mejoras y al elegir una queda guardada. */
    @GameTest(template = CSGameTests.FLOOR, batch = "upgrades_analyzer", timeoutTicks = 200)
    public static void analyzerOffersAndUnlocks(GameTestHelper helper) {
        BlockPos motor = new BlockPos(2, 2, 2);
        BlockPos analyzer = new BlockPos(2, 3, 2);
        helper.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.UP));
        helper.setBlock(analyzer, CSBlocks.CYLINDER_ANALYZER.getDefaultState());
        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity m = helper.getBlockEntity(motor);
            m.generatedSpeed.setValue(64);
            CylinderAnalyzerBlockEntity be = helper.getBlockEntity(analyzer);
            be.insert(CSItems.MEMORY_CYLINDER.asStack());
        });
        helper.runAtTickTime(20, () -> {
            CylinderAnalyzerBlockEntity be = helper.getBlockEntity(analyzer);
            helper.assertTrue(be.getProgress() > 0, "El análisis no avanza con el motor");
            be.addProgressForTesting(CylinderAnalyzerBlockEntity.WORK);
        });
        helper.runAtTickTime(30, () -> {
            CylinderAnalyzerBlockEntity be = helper.getBlockEntity(analyzer);
            helper.assertTrue(be.hasChoices() && !be.hasCylinder(), "Debería ofrecer mejoras");
            MinecraftServer server = helper.getLevel().getServer();
            ResourceLocation chosen = be.getChoices().getFirst().id();
            // Sin jugador: los simulados no tienen conexión real y Create les manda paquetes
            be.choose(server, null, 0);
            helper.assertTrue(Upgrades.isUnlocked(helper.getLevel(), chosen), chosen + " no ha quedado elegida");
            helper.assertFalse(be.hasChoices(), "Las opciones deberían desaparecer");
            ProgressData.get(server).removeUpgrade(chosen);
            helper.succeed();
        });
    }

    /** Motor a 32 → regulador → eje: el eje gira a 64. */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 100)
    public static void governorDoublesSpeed(GameTestHelper helper) {
        BlockPos motor = new BlockPos(0, 2, 2);
        helper.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
        helper.setBlock(new BlockPos(1, 2, 2), CSBlocks.CENTRIFUGAL_GOVERNOR.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        helper.setBlock(new BlockPos(2, 2, 2), AllBlocks.SHAFT.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity m = helper.getBlockEntity(motor);
            m.generatedSpeed.setValue(32);
        });
        helper.succeedWhen(() -> {
            KineticBlockEntity shaft = helper.getBlockEntity(new BlockPos(2, 2, 2));
            helper.assertTrue(Math.abs(shaft.getSpeed()) == 64, "El eje gira a " + shaft.getSpeed());
        });
    }

    /** Las estructuras existen, tienen su cofre y su botín trae cilindros. */
    @GameTest(template = CSGameTests.FLOOR)
    public static void structuresAndLoot(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String name : List.of("abandoned_workshop", "probe_balloon")) {
            helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(id(name)),
                    "Falta la estructura " + name);
            Optional<StructureTemplate> template = server.getStructureManager().get(id(name));
            helper.assertTrue(template.isPresent(), "Falta la plantilla " + name);
        }
        for (String table : List.of("chests/abandoned_workshop", "chests/probe_balloon")) {
            LootTable loot = server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id(table)));
            helper.assertTrue(loot != LootTable.EMPTY, "Tabla vacía: " + table);
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            boolean hasCylinder = loot.getRandomItems(params).stream().anyMatch(s -> s.is(CSItems.MEMORY_CYLINDER.get()));
            helper.assertTrue(hasCylinder, "La tabla " + table + " no ha dado cilindro");
        }
        helper.succeed();
    }
}
