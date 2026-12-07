package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.progress.ProgressSnapshot;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import com.kikomola.creatisfactory.progress.TierManager;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Pruebas de la progresión. Cada una cambia el progreso del mundo, que es global, así que va en su propio
 * lote ({@code batch}) para que no se ejecuten a la vez.
 */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class ProgressGameTests {

    @GameTest(template = CSGameTests.FLOOR, batch = "progress_tiers")
    public static void tiersLoadFromDatapack(GameTestHelper helper) {
        var tiers = TierManager.tiers();
        helper.assertTrue(tiers.size() >= 3, "Solo hay " + tiers.size() + " tiers cargados");
        TierDefinition first = tiers.getFirst();
        helper.assertTrue(first.tier() == 0, "El primer tier es " + first.tier());
        helper.assertTrue(first.deliveries().getFirst().ingredient().test(AllItems.ANDESITE_ALLOY.asStack())
                && first.deliveries().getFirst().count() == 64, "Tier 0 debería pedir 64 aleación de andesita");
        helper.assertTrue(first.unlockedItems().contains(CSBlocks.BELT_COUNTER.asItem()),
                "El tier 0 debería desbloquear el contador de cinta");
        helper.succeed();
    }

    /** Entregas por la capacidad de items (embudos, tolvas): completar el tier 0 pasa al 1 y desbloquea el contador. */
    @GameTest(template = CSGameTests.FLOOR, batch = "progress_deliver")
    public static void deliveringCompletesTier(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Progression.setTier(server, 0);
        helper.assertTrue(Progression.snapshot(server).isLocked(CSBlocks.BELT_COUNTER.asItem()),
                "En el tier 0 el contador debería estar bloqueado");

        BlockPos pos = new BlockPos(4, 2, 2);
        helper.setBlock(pos, CSBlocks.MILESTONE_TABLE.getDefaultState());
        IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(handler != null, "La mesa no expone capacidad de items");

        // Algo que no se pide se rechaza entero
        ItemStack rejected = handler.insertItem(0, CSItems.BALL_BEARING.asStack(10), false);
        helper.assertTrue(rejected.getCount() == 10, "Aceptó rodamientos en el tier 0");

        // Simular no consume
        handler.insertItem(0, AllItems.ANDESITE_ALLOY.asStack(64), true);
        helper.assertTrue(Progression.snapshot(server).delivered(0) == 0, "Simular no debería entregar");

        // Se acepta solo lo que falta: 40 + 40 de 64 deja 16 fuera
        handler.insertItem(0, AllItems.ANDESITE_ALLOY.asStack(40), false);
        ItemStack rest = handler.insertItem(0, AllItems.ANDESITE_ALLOY.asStack(40), false);
        helper.assertTrue(rest.getCount() == 16, "Sobraron " + rest.getCount() + ", se esperaban 16");
        helper.assertTrue(Progression.snapshot(server).currentTier() == 0, "Aún faltan los ejes");

        handler.insertItem(0, AllBlocks.SHAFT.asStack(32), false);
        ProgressSnapshot after = Progression.snapshot(server);
        helper.assertTrue(after.current() != null && after.current().tier() == 1,
                "Tras entregar todo debería estar en el tier 1");
        helper.assertTrue(after.delivered().isEmpty(), "Las entregas deberían empezar de cero");
        helper.assertFalse(after.isLocked(CSBlocks.BELT_COUNTER.asItem()), "El contador debería estar desbloqueado");
        Progression.setTier(server, 0);
        helper.succeed();
    }

    /** Un jugador en survival no puede colocar un bloque de un tier bloqueado; al desbloquearlo, sí. */
    @GameTest(template = CSGameTests.FLOOR, batch = "progress_lock")
    public static void lockedBlocksCannotBePlaced(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Progression.setTier(server, 0);

        BeltConnectorItem.createBelts(helper.getLevel(), helper.absolutePos(new BlockPos(1, 2, 2)),
                helper.absolutePos(new BlockPos(7, 2, 2)));
        BlockPos beltPos = new BlockPos(4, 2, 2);
        BlockPos counterPos = beltPos.above();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        tryPlace(helper, player, beltPos);
        helper.assertBlockNotPresent(CSBlocks.BELT_COUNTER.get(), counterPos);

        Progression.completeTier(server);
        tryPlace(helper, player, beltPos);
        helper.assertBlockPresent(CSBlocks.BELT_COUNTER.get(), counterPos);

        Progression.setTier(server, 0);
        helper.succeed();
    }

    private static void tryPlace(GameTestHelper helper, Player player, BlockPos against) {
        ItemStack stack = CSBlocks.BELT_COUNTER.asStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos abs = helper.absolutePos(against);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs).add(0, .5, 0), Direction.UP, abs, false);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    /** Criterio del hito: la mesa acepta entregas que llegan por una cinta. */
    @GameTest(template = CSGameTests.FLOOR, batch = "progress_belt", timeoutTicks = 400)
    public static void beltDeliversIntoTable(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Progression.setTier(server, 0);

        BlockPos start = new BlockPos(1, 2, 2);
        BlockPos end = new BlockPos(6, 2, 2);
        BeltConnectorItem.createBelts(helper.getLevel(), helper.absolutePos(start), helper.absolutePos(end));
        helper.setBlock(new BlockPos(1, 2, 1), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(CreativeMotorBlock.FACING, Direction.SOUTH));
        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity motor = helper.getBlockEntity(new BlockPos(1, 2, 1));
            motor.generatedSpeed.setValue(64);
        });

        int[] inserted = {0};
        helper.onEachTick(() -> {
            long tick = helper.getTick();
            if (tick < 20 || tick % 5 != 0 || inserted[0] >= 8)
                return;
            BeltBlockEntity controller = ((BeltBlockEntity) helper.getBlockEntity(start)).getControllerBE();
            if (controller == null || controller.getSpeed() == 0)
                return;
            // La mesa va al final de la cinta, en el sentido en que se mueve
            boolean east = controller.getMovementFacing() == Direction.EAST;
            BlockPos tablePos = east ? end.east() : start.west();
            if (!(helper.getLevel().getBlockState(helper.absolutePos(tablePos)).is(CSBlocks.MILESTONE_TABLE.get())))
                helper.setBlock(tablePos, CSBlocks.MILESTONE_TABLE.getDefaultState());
            IItemHandler belt = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                    helper.absolutePos(east ? start : end), Direction.UP);
            if (belt != null && belt.insertItem(0, AllItems.ANDESITE_ALLOY.asStack(), false).isEmpty())
                inserted[0]++;
        });

        helper.succeedWhen(() -> {
            int delivered = Progression.snapshot(server).delivered(0);
            helper.assertTrue(delivered == 8, "Entregados por cinta: " + delivered + "/8");
            Progression.setTier(server, 0);
        });
    }
}
