package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.astrolabe.AstrolabeTerminalBlock;
import com.kikomola.creatisfactory.content.cardpunch.CardPunchBlockEntity;
import com.kikomola.creatisfactory.progress.PhaseDefinition;
import com.kikomola.creatisfactory.progress.PhaseView;
import com.kikomola.creatisfactory.progress.ProgressData;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/** Pruebas del hito 6: fases del Astrolabio, perforadora y recetas ópticas. */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class AstrolabeGameTests {

    /**
     * En el tier 3 sin la fase 1 la progresión espera. Entregar la fase 1 por la terminal (como un embudo) la
     * completa y el tier 3 se abre.
     */
    @GameTest(template = CSGameTests.FLOOR, batch = "progress_phase", timeoutTicks = 100)
    public static void phaseOneOpensTierThree(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Progression.setTier(server, 3);
        Progression.setPhase(server, 0);
        helper.assertTrue(Progression.snapshot(server).isWaitingForPhase(), "El tier 3 debería esperar a la fase 1");

        BlockPos terminal = new BlockPos(2, 2, 2);
        helper.setBlock(terminal, CSBlocks.ASTROLABE_TERMINAL.getDefaultState().setValue(AstrolabeTerminalBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(2, () -> {
            IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(terminal), Direction.UP);
            PhaseView view = Progression.phases(server);
            PhaseDefinition phase = view.next();
            helper.assertTrue(phase != null && phase.phase() == 1 && view.isAvailable(), "La fase 1 debería estar disponible");
            // Algo que no se pide no entra
            helper.assertTrue(handler.insertItem(0, new ItemStack(Items.DIRT, 64), false).getCount() == 64, "Aceptó tierra");
            for (TierDefinition.Delivery delivery : phase.deliveries()) {
                int left = delivery.count();
                while (left > 0) {
                    int n = Math.min(64, left);
                    ItemStack rest = handler.insertItem(0, delivery.icon().copyWithCount(n), false);
                    helper.assertTrue(rest.isEmpty(), "No aceptó " + delivery.icon());
                    left -= n;
                }
            }
            helper.assertTrue(ProgressData.get(server).phase() == 1, "La fase 1 debería estar completa");
            helper.assertFalse(Progression.snapshot(server).isWaitingForPhase(), "El tier 3 sigue esperando");
            helper.assertTrue(Progression.phases(server).next().phase() == 2, "La siguiente debería ser la 2");
            helper.assertFalse(Progression.phases(server).isAvailable(), "La fase 2 no debería estar disponible en el tier 3");
            Progression.setTier(server, 0);
            Progression.setPhase(server, 0);
            helper.succeed();
        });
    }

    /** La fase 2 pide 128 de cada engranaje grande: madera (Create), acero y latón. */
    @GameTest(template = CSGameTests.FLOOR)
    public static void phaseTwoAsksForTheThreeCogwheels(GameTestHelper helper) {
        PhaseDefinition two = com.kikomola.creatisfactory.progress.PhaseManager.phases().stream()
                .filter(p -> p.phase() == 2).findFirst().orElseThrow();
        List<ItemStack> gears = List.of(AllBlocks.LARGE_COGWHEEL.asStack(), CSItems.LARGE_STEEL_COGWHEEL.asStack(),
                CSItems.LARGE_BRASS_COGWHEEL.asStack());
        helper.assertTrue(two.deliveries().size() == 3, "Entregas de la fase 2: " + two.deliveries().size());
        for (ItemStack gear : gears)
            helper.assertTrue(two.deliveries().stream().anyMatch(d -> d.ingredient().test(gear) && d.count() == 128),
                    "La fase 2 no pide 128 de " + gear.getHoverName().getString());
        helper.succeed();
    }

    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 300)
    public static void cardPunchMakesCards(GameTestHelper helper) {
        BlockPos motor = new BlockPos(2, 2, 2);
        BlockPos punch = new BlockPos(2, 3, 2);
        helper.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.UP));
        helper.setBlock(punch, CSBlocks.CARD_PUNCH.getDefaultState());
        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity m = helper.getBlockEntity(motor);
            m.generatedSpeed.setValue(128);
            IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(punch), Direction.NORTH);
            helper.assertTrue(handler.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "Aceptó tierra");
            helper.assertTrue(handler.insertItem(0, new ItemStack(Items.PAPER, 3), false).isEmpty(), "No aceptó papel");
        });
        helper.succeedWhen(() -> {
            CardPunchBlockEntity be = helper.getBlockEntity(punch);
            ItemStack out = be.getInventory().getStackInSlot(CardPunchBlockEntity.OUTPUT);
            helper.assertTrue(out.is(CSItems.PUNCHED_CARD.get()) && out.getCount() == 3, "Salida: " + out);
            IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(punch), Direction.NORTH);
            helper.assertTrue(handler.extractItem(CardPunchBlockEntity.OUTPUT, 64, true).getCount() == 3, "No se pueden sacar");
        });
    }

    @GameTest(template = CSGameTests.FLOOR)
    public static void opticsRecipesExist(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("sequenced_assembly/large_steel_cogwheel", "sequenced_assembly/large_brass_cogwheel",
                "mixing/optical_glass", "sandpaper_polishing/polished_lens", "sequenced_assembly/main_lens",
                "mixing/steel_ingot", "sequenced_assembly/tempered_spring", "sequenced_assembly/precision_gear"))
            helper.assertTrue(recipes.byKey(Creatisfactory.asResource(id)).isPresent(), "Falta la receta " + id);
        helper.succeed();
    }
}
