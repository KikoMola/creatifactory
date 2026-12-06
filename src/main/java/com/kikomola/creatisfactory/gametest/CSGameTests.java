package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlock;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlockEntity;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSCreativeTabs;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/**
 * Pruebas automáticas: {@code ./gradlew runGameTestServer}.
 */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class CSGameTests {
    static final String FLOOR = "floor_9x5x5";

    @GameTest(template = FLOOR)
    public static void modLoadsWithCreate(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded("create"), "Create no está cargado");
        helper.assertTrue(CSCreativeTabs.MAIN.isBound(), "La pestaña de creativo no está registrada");
        helper.succeed();
    }

    /**
     * Construye las pestañas de creativo igual que al abrir el inventario: no debe lanzar excepciones
     * (items duplicados) y nuestra pestaña debe tener los items del mod, una sola vez.
     */
    @GameTest(template = FLOOR)
    public static void creativeTabBuilds(GameTestHelper helper) {
        CreativeModeTabs.tryRebuildTabContents(FeatureFlags.DEFAULT_FLAGS, true, helper.getLevel().registryAccess());
        var items = CSCreativeTabs.MAIN.get().getDisplayItems();
        helper.assertTrue(CSCreativeTabs.MAIN.get().shouldDisplay(), "La pestaña está vacía y no se mostraría");
        for (ItemStack expected : List.of(CSBlocks.BELT_COUNTER.asStack(), CSItems.BALL_BEARING.asStack(),
                CSItems.UNPOLISHED_BALL_BEARING.asStack())) {
            long count = items.stream().filter(s -> ItemStack.isSameItem(s, expected)).count();
            helper.assertTrue(count == 1, expected.getItem() + " aparece " + count + " veces en la pestaña");
        }
        helper.succeed();
    }

    /** La barra compacta del máximo: fila 0 de 1 en 1 hasta 100, fila 1 de 10 en 10 hasta 1000. */
    @GameTest(template = FLOOR)
    public static void beltCounterMaxRateBoard(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 2);
        helper.setBlock(pos, CSBlocks.BELT_COUNTER.getDefaultState());
        BeltCounterBlockEntity counter = helper.getBlockEntity(pos);
        var behaviour = counter.getBehaviour(ScrollValueBehaviour.TYPE);

        behaviour.setValue(50);
        helper.assertTrue(behaviour.getValueSettings().equals(new ValueSettingsBehaviour.ValueSettings(0, 50)), "50 -> fila 0");
        behaviour.setValue(240);
        helper.assertTrue(behaviour.getValueSettings().equals(new ValueSettingsBehaviour.ValueSettings(1, 24)), "240 -> fila 1");

        behaviour.setValueSettings(null, new ValueSettingsBehaviour.ValueSettings(1, 100), false);
        helper.assertTrue(counter.getMaxRate() == 1000, "fila 1, posición 100 -> " + counter.getMaxRate());
        behaviour.setValueSettings(null, new ValueSettingsBehaviour.ValueSettings(0, 0), false);
        helper.assertTrue(counter.getMaxRate() == 1, "fila 0, posición 0 -> " + counter.getMaxRate());
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void beltCounterNeedsBelt(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 2);
        helper.setBlock(pos, CSBlocks.BELT_COUNTER.getDefaultState());
        helper.assertFalse(CSBlocks.BELT_COUNTER.getDefaultState().canSurvive(helper.getLevel(), helper.absolutePos(pos)),
                "El contador no debería sostenerse sin cinta");
        helper.succeed();
    }

    /**
     * Criterio del hito 1: con 120 items/min pasando, el contador marca 120 ± 2
     * y emite la redstone proporcional a su máximo.
     */
    @GameTest(template = FLOOR, timeoutTicks = 1800)
    public static void beltCounterMeasures120PerMinute(GameTestHelper helper) {
        BlockPos start = new BlockPos(1, 2, 2);
        BlockPos end = new BlockPos(7, 2, 2);
        BlockPos counterPos = new BlockPos(4, 3, 2);

        BeltConnectorItem.createBelts(helper.getLevel(), helper.absolutePos(start), helper.absolutePos(end));
        helper.setBlock(new BlockPos(1, 2, 1), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(CreativeMotorBlock.FACING, Direction.SOUTH));
        helper.setBlock(counterPos, CSBlocks.BELT_COUNTER.getDefaultState()
                .setValue(BeltCounterBlock.HORIZONTAL_AXIS, Direction.Axis.X));

        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity motor = helper.getBlockEntity(new BlockPos(1, 2, 1));
            motor.generatedSpeed.setValue(128);
        });

        int firstInsert = 40;
        int lastCheck = firstInsert + BeltCounterBlockEntity.WINDOW_TICKS + 100;
        int[] inserted = {0};

        helper.onEachTick(() -> {
            long tick = helper.getTick();
            if (tick < firstInsert || tick >= lastCheck || (tick - firstInsert) % 10 != 0)
                return;

            BeltBlockEntity belt = helper.getBlockEntity(start);
            BeltBlockEntity controller = belt.getControllerBE();
            if (controller == null || controller.getSpeed() == 0)
                helper.fail("La cinta no gira");

            // Se inserta en el extremo de entrada, según el sentido de la cinta
            Direction movement = controller.getMovementFacing();
            BlockPos inputPos = movement == Direction.EAST ? start : end;
            IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                    helper.absolutePos(inputPos), Direction.UP);
            if (handler == null)
                helper.fail("La cinta no acepta items");
            ItemStack rest = handler.insertItem(0, new ItemStack(Items.IRON_INGOT), false);
            if (rest.isEmpty())
                inserted[0]++;

            // Retira los items que caen al final para no acumular entidades
            AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12);
            if (tick % 200 == 0)
                helper.getLevel().getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
        });

        helper.runAtTickTime(lastCheck, () -> {
            BeltCounterBlockEntity counter = helper.getBlockEntity(counterPos);
            int rate = counter.getRate();
            helper.assertTrue(inserted[0] > 120, "Solo se insertaron " + inserted[0] + " items");
            helper.assertTrue(Math.abs(rate - 120) <= 2, "Caudal medido " + rate + "/min, esperado 120 ± 2");

            int expected = BeltCounterBlockEntity.computeSignal(rate, counter.getMaxRate());
            int signal = helper.getLevel().getSignal(helper.absolutePos(counterPos), Direction.NORTH);
            helper.assertTrue(signal == expected && signal > 0,
                    "Redstone " + signal + ", esperada " + expected + " (máximo " + counter.getMaxRate() + ")");

            helper.assertTrue(counter.getItemRates().size() == 1
                            && counter.getItemRates().getFirst().item() == Items.IRON_INGOT,
                    "Desglose por item incorrecto: " + counter.getItemRates());
            Creatisfactory.LOGGER.info("Contador de cinta: {} items insertados, caudal {}/min, redstone {}",
                    inserted[0], rate, signal);
            helper.succeed();
        });
    }
}
