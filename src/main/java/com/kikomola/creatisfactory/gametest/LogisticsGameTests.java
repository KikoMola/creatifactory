package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.logistics.PriorityMergerBlockEntity;
import com.kikomola.creatisfactory.content.logistics.ProportionalSplitterBlockEntity;
import com.kikomola.creatisfactory.content.logistics.RouterBlock;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** Divisor proporcional y fusionador con prioridad. El bloque mira al este: detrás oeste, izquierda norte, derecha sur. */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class LogisticsGameTests {
    private static final BlockPos CENTER = new BlockPos(2, 2, 2);
    private static final BlockPos NORTH = CENTER.north(), EAST = CENTER.east(), SOUTH = CENTER.south(), WEST = CENTER.west();

    private static IItemHandler handler(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), side);
    }

    private static int count(GameTestHelper helper, BlockPos chest, Item item) {
        IItemHandler h = handler(helper, chest, Direction.UP);
        if (h == null)
            return 0;
        int n = 0;
        for (int i = 0; i < h.getSlots(); i++)
            if (h.getStackInSlot(i).is(item))
                n += h.getStackInSlot(i).getCount();
        return n;
    }

    private static void splitter(GameTestHelper helper, int left, int front, int right, boolean rightChest) {
        helper.setBlock(CENTER, CSBlocks.PROPORTIONAL_SPLITTER.getDefaultState().setValue(RouterBlock.FACING, Direction.EAST));
        helper.setBlock(NORTH, Blocks.CHEST);
        helper.setBlock(EAST, Blocks.CHEST);
        if (rightChest)
            helper.setBlock(SOUTH, Blocks.CHEST);
        ProportionalSplitterBlockEntity be = helper.getBlockEntity(CENTER);
        be.setWeight(ProportionalSplitterBlockEntity.LEFT, left);
        be.setWeight(ProportionalSplitterBlockEntity.FRONT, front);
        be.setWeight(ProportionalSplitterBlockEntity.RIGHT, right);
    }

    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 200)
    public static void splitterKeepsExactRatio(GameTestHelper helper) {
        splitter(helper, 1, 2, 3, true);
        helper.runAfterDelay(1, () -> {
            // Entra por detrás (cara oeste); por un lado no debe aceptar
            helper.assertTrue(handler(helper, CENTER, Direction.NORTH) == null, "Acepta items por una salida");
            ItemStack rest = handler(helper, CENTER, Direction.WEST).insertItem(0, new ItemStack(Items.IRON_INGOT, 60), false);
            helper.assertTrue(rest.isEmpty(), "No aceptó la pila: " + rest);
        });
        helper.succeedWhen(() -> {
            ProportionalSplitterBlockEntity be = helper.getBlockEntity(CENTER);
            helper.assertTrue(be.getBuffer().isEmpty(), "Quedan " + be.getBuffer().getCount());
            int l = count(helper, NORTH, Items.IRON_INGOT), f = count(helper, EAST, Items.IRON_INGOT), r = count(helper, SOUTH, Items.IRON_INGOT);
            helper.assertTrue(l == 10 && f == 20 && r == 30, "Reparto " + l + "/" + f + "/" + r + ", esperado 10/20/30");
        });
    }

    /** Sin nada a la derecha, su peso no cuenta y las otras dos siguen en 1:2. */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 200)
    public static void splitterSkipsMissingOutput(GameTestHelper helper) {
        splitter(helper, 1, 2, 3, false);
        helper.runAfterDelay(1, () -> handler(helper, CENTER, Direction.WEST).insertItem(0, new ItemStack(Items.COPPER_INGOT, 60), false));
        helper.succeedWhen(() -> {
            ProportionalSplitterBlockEntity be = helper.getBlockEntity(CENTER);
            helper.assertTrue(be.getBuffer().isEmpty(), "Quedan " + be.getBuffer().getCount());
            int l = count(helper, NORTH, Items.COPPER_INGOT), f = count(helper, EAST, Items.COPPER_INGOT);
            helper.assertTrue(l == 20 && f == 40, "Reparto " + l + "/" + f + ", esperado 20/40");
        });
    }

    /**
     * Con la salida derecha llena, el divisor la espera un segundo (podría ser una cinta ocupada un momento) y
     * después la da por atascada: todo sigue por las otras dos en 1:2.
     */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 300)
    public static void splitterWaitsThenSkipsJammedOutput(GameTestHelper helper) {
        splitter(helper, 1, 2, 3, true);
        helper.runAfterDelay(1, () -> {
            IItemHandler full = handler(helper, SOUTH, Direction.UP);
            for (int i = 0; i < full.getSlots(); i++)
                full.insertItem(i, new ItemStack(Items.STONE, 64), false);
            handler(helper, CENTER, Direction.WEST).insertItem(0, new ItemStack(Items.IRON_INGOT, 60), false);
        });
        helper.runAfterDelay(1 + ProportionalSplitterBlockEntity.JAM_TICKS / 2, () -> {
            int moved = count(helper, NORTH, Items.IRON_INGOT) + count(helper, EAST, Items.IRON_INGOT);
            helper.assertTrue(moved == 0, "No ha esperado a la salida atascada: ya ha mandado " + moved);
        });
        helper.succeedWhen(() -> {
            ProportionalSplitterBlockEntity be = helper.getBlockEntity(CENTER);
            helper.assertTrue(be.getBuffer().isEmpty(), "Quedan " + be.getBuffer().getCount());
            int l = count(helper, NORTH, Items.IRON_INGOT), f = count(helper, EAST, Items.IRON_INGOT);
            helper.assertTrue(l == 20 && f == 40, "Reparto " + l + "/" + f + ", esperado 20/40");
        });
    }

    /**
     * Salida frontal a una cinta real (que está "ocupada" un momento entre item e item) que acaba en otro divisor
     * con un cofre: con pesos 1:1:1 llegan 10/10/10 de 30.
     */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 600)
    public static void splitterKeepsRatioOntoBelt(GameTestHelper helper) {
        BlockPos first = new BlockPos(1, 2, 2), beltStart = new BlockPos(2, 2, 2), beltEnd = new BlockPos(5, 2, 2);
        BlockPos second = new BlockPos(6, 2, 2), endChest = new BlockPos(7, 2, 2);
        BlockPos left = first.north(), right = first.south();
        helper.setBlock(first, CSBlocks.PROPORTIONAL_SPLITTER.getDefaultState().setValue(RouterBlock.FACING, Direction.EAST));
        helper.setBlock(left, Blocks.CHEST);
        helper.setBlock(right, Blocks.CHEST);
        helper.setBlock(second, CSBlocks.PROPORTIONAL_SPLITTER.getDefaultState().setValue(RouterBlock.FACING, Direction.EAST));
        helper.setBlock(endChest, Blocks.CHEST);
        for (BlockPos p : new BlockPos[]{beltStart, beltEnd})
            helper.setBlock(p, com.simibubi.create.AllBlocks.SHAFT.getDefaultState()
                    .setValue(com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
        com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem.createBelts(helper.getLevel(),
                helper.absolutePos(beltStart), helper.absolutePos(beltEnd));
        BlockPos motor = beltEnd.north();
        helper.setBlock(motor, com.simibubi.create.AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(com.simibubi.create.content.kinetics.motor.CreativeMotorBlock.FACING, Direction.SOUTH));
        helper.runAfterDelay(2, () -> {
            com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity m = helper.getBlockEntity(motor);
            m.generatedSpeed.setValue(-64);
            ProportionalSplitterBlockEntity a = helper.getBlockEntity(first);
            for (int i = 0; i < 3; i++)
                a.setWeight(i, 1);
            ProportionalSplitterBlockEntity b = helper.getBlockEntity(second);
            b.setWeight(ProportionalSplitterBlockEntity.LEFT, 0);
            b.setWeight(ProportionalSplitterBlockEntity.RIGHT, 0);
        });
        helper.runAfterDelay(10, () -> {
            com.simibubi.create.content.kinetics.belt.BeltBlockEntity belt = helper.getBlockEntity(beltStart);
            helper.assertTrue(belt.getMovementFacing() == Direction.EAST && belt.getSpeed() != 0,
                    "La cinta va hacia " + belt.getMovementFacing() + " a " + belt.getSpeed());
            handler(helper, first, Direction.WEST).insertItem(0, new ItemStack(Items.IRON_INGOT, 30), false);
        });
        helper.succeedWhen(() -> {
            int l = count(helper, left, Items.IRON_INGOT), r = count(helper, right, Items.IRON_INGOT);
            int f = count(helper, endChest, Items.IRON_INGOT);
            helper.assertTrue(l + r + f == 30, "Han llegado " + (l + r + f));
            helper.assertTrue(l == 10 && f == 10 && r == 10, "Reparto " + l + "/" + f + "/" + r + ", esperado 10/10/10");
        });
    }

    /** Las cintas solo pueden meter items por detrás del divisor. */
    @GameTest(template = CSGameTests.FLOOR)
    public static void splitterBeltInputOnlyFromBack(GameTestHelper helper) {
        splitter(helper, 1, 1, 1, true);
        DirectBeltInputBehaviour input = BlockEntityBehaviour.get(helper.getLevel(), helper.absolutePos(CENTER), DirectBeltInputBehaviour.TYPE);
        helper.assertTrue(input.canInsertFromSide(Direction.EAST), "No acepta de una cinta por detrás");
        helper.assertFalse(input.canInsertFromSide(Direction.SOUTH), "Acepta de una cinta por un lado");
        helper.assertFalse(input.canInsertFromSide(Direction.WEST), "Acepta de una cinta por delante");
        ItemStack rest = input.handleInsertion(new ItemStack(Items.GOLD_INGOT, 5), Direction.EAST, false);
        helper.assertTrue(rest.isEmpty(), "La cinta no pudo dejar los items");
        helper.succeed();
    }

    /** Con la salida tapada se llenan las dos entradas; al abrirla no sale nada secundario hasta vaciar la principal. */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 200)
    public static void mergerEmptiesPrimaryFirst(GameTestHelper helper) {
        helper.setBlock(CENTER, CSBlocks.PRIORITY_MERGER.getDefaultState().setValue(RouterBlock.FACING, Direction.EAST));
        helper.runAfterDelay(1, () -> {
            helper.assertTrue(handler(helper, CENTER, Direction.EAST) == null, "Acepta items por la salida");
            handler(helper, CENTER, Direction.WEST).insertItem(0, new ItemStack(Items.STONE, 40), false);
            handler(helper, CENTER, Direction.NORTH).insertItem(0, new ItemStack(Items.DIRT, 40), false);
            DirectBeltInputBehaviour input = BlockEntityBehaviour.get(helper.getLevel(), helper.absolutePos(CENTER), DirectBeltInputBehaviour.TYPE);
            helper.assertTrue(input.canInsertFromSide(Direction.EAST) && input.canInsertFromSide(Direction.SOUTH)
                    && !input.canInsertFromSide(Direction.WEST), "Entradas de cinta mal orientadas");
        });
        helper.runAfterDelay(5, () -> {
            PriorityMergerBlockEntity be = helper.getBlockEntity(CENTER);
            helper.assertTrue(be.getPrimary().getCount() == 40 && be.getSecondary().getCount() == 40, "No ha guardado las entradas");
            helper.setBlock(EAST, Blocks.CHEST);
        });
        helper.onEachTick(() -> {
            if (!(helper.getBlockEntity(CENTER) instanceof PriorityMergerBlockEntity be))
                return;
            if (be.getSentSecondary() > 0)
                helper.assertTrue(be.getSentPrimary() == 40, "Salió secundaria con " + be.getSentPrimary() + " principales enviadas");
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(count(helper, EAST, Items.STONE) == 40 && count(helper, EAST, Items.DIRT) == 40, "Falta por salir");
        });
    }
}
