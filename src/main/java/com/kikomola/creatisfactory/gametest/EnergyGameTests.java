package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.flywheel.FlywheelBlockEntity;
import com.kikomola.creatisfactory.content.priorityclutch.PriorityClutchBlockEntity;
import com.kikomola.creatisfactory.content.springbattery.SpringBatteryBlockEntity;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Pruebas del hito 4: baterías y embrague de prioridad. */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class EnergyGameTests {
    private static final int SPEED = 128;

    private static void motor(GameTestHelper helper, BlockPos pos, int speed) {
        helper.setBlock(pos, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity be = helper.getBlockEntity(pos);
            be.generatedSpeed.setValue(speed);
        });
    }

    private static void press(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, AllBlocks.MECHANICAL_PRESS.getDefaultState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
    }

    private static float speedAt(GameTestHelper helper, BlockPos pos) {
        KineticBlockEntity be = helper.getBlockEntity(pos);
        return be.getSpeed();
    }

    /** Motor → volante → prensa. Se quita el motor y la prensa sigue girando con lo que guardó el volante. */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 400)
    public static void flywheelKeepsNetworkTurning(GameTestHelper helper) {
        BlockPos motor = new BlockPos(0, 2, 2);
        BlockPos flywheel = new BlockPos(1, 2, 2);
        BlockPos press = new BlockPos(2, 2, 2);
        motor(helper, motor, 32);
        helper.setBlock(flywheel, CSBlocks.FLYWHEEL.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        press(helper, press);

        float[] storedAtCut = {0};
        helper.runAtTickTime(120, () -> {
            FlywheelBlockEntity be = helper.getBlockEntity(flywheel);
            helper.assertTrue(be.getStoredEnergy() > 500, "El volante no ha cargado: " + be.getStoredEnergy());
            helper.assertTrue(be.getChargeDraw() > 0, "El volante no estaba cargando");
            storedAtCut[0] = be.getStoredEnergy();
            helper.setBlock(motor, Blocks.AIR);
        });
        helper.runAtTickTime(160, () -> {
            FlywheelBlockEntity be = helper.getBlockEntity(flywheel);
            helper.assertTrue(be.isDischarging(), "El volante debería estar descargando");
            helper.assertTrue(speedAt(helper, press) == 32, "La prensa gira a " + speedAt(helper, press));
            helper.assertTrue(be.getStoredEnergy() < storedAtCut[0], "La energía no baja al descargar");
            helper.succeed();
        });
    }

    /** Tres baterías apiladas forman una sola de triple capacidad; solo la de abajo cuenta. */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 100)
    public static void springBatteryColumn(GameTestHelper helper) {
        for (int y = 2; y <= 4; y++)
            helper.setBlock(new BlockPos(2, y, 2), CSBlocks.SPRING_BATTERY.getDefaultState());
        helper.succeedWhen(() -> {
            SpringBatteryBlockEntity bottom = helper.getBlockEntity(new BlockPos(2, 2, 2));
            SpringBatteryBlockEntity top = helper.getBlockEntity(new BlockPos(2, 4, 2));
            helper.assertTrue(bottom.isActiveBuffer() && bottom.getHeight() == 3, "Altura " + bottom.getHeight());
            helper.assertTrue(bottom.getEnergyCapacity() == 3 * SpringBatteryBlockEntity.CAPACITY_PER_BLOCK, "Capacidad");
            helper.assertTrue(!top.isActiveBuffer() && top.getEnergyCapacity() == 0, "El de arriba no debería contar");
            helper.assertTrue(top.controller() == bottom, "Controlador");
        });
    }

    /**
     * Volante como única fuente para cuatro prensas a 128 RPM (más de lo que da): el embrague corta las tres de
     * su rama y la prensa del lado de la fuente sigue. Al volver a poner el motor, la rama se reconecta.
     */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 900)
    public static void priorityClutchCutsBranch(GameTestHelper helper) {
        BlockPos motor = new BlockPos(0, 2, 2);
        BlockPos flywheel = new BlockPos(1, 2, 2);
        BlockPos keptPress = new BlockPos(2, 2, 2);
        BlockPos clutch = new BlockPos(3, 2, 2);
        BlockPos branchPress = new BlockPos(4, 2, 2);
        motor(helper, motor, SPEED);
        helper.setBlock(flywheel, CSBlocks.FLYWHEEL.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        press(helper, keptPress);
        helper.setBlock(clutch, CSBlocks.PRIORITY_CLUTCH.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        for (int x = 4; x <= 6; x++)
            press(helper, new BlockPos(x, 2, 2));

        int cut = 260;
        helper.runAtTickTime(cut, () -> {
            FlywheelBlockEntity be = helper.getBlockEntity(flywheel);
            helper.assertTrue(be.getStoredEnergy() > 4000, "El volante no ha cargado: " + be.getStoredEnergy());
            helper.assertTrue(speedAt(helper, branchPress) == SPEED, "La rama debería girar con el motor");
            helper.setBlock(motor, Blocks.AIR);
        });
        helper.runAtTickTime(cut + 60, () -> {
            PriorityClutchBlockEntity be = helper.getBlockEntity(clutch);
            helper.assertTrue(be.isDisconnected(), "El embrague debería haber cortado la rama");
            helper.assertTrue(speedAt(helper, keptPress) == SPEED, "La prensa prioritaria gira a " + speedAt(helper, keptPress));
            helper.assertTrue(speedAt(helper, branchPress) == 0, "La rama sigue girando");
            helper.assertTrue(be.getBranchStress() > 0, "No ha medido la rama: " + be.getBranchStress());
            motor(helper, motor, SPEED);
        });
        helper.runAtTickTime(cut + 260, () -> {
            PriorityClutchBlockEntity be = helper.getBlockEntity(clutch);
            helper.assertFalse(be.isDisconnected(), "El embrague debería haber reconectado la rama");
            helper.assertTrue(speedAt(helper, branchPress) == SPEED, "La rama gira a " + speedAt(helper, branchPress));
            helper.succeed();
        });
    }

    /**
     * Ocho volantes en una red pequeña (una manivela, 256 SU): se reparten lo que sobra sin sobrecargarla nunca,
     * aunque cada uno quiera hasta 1024 SU.
     */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 260)
    public static void manyBuffersNeverOverstress(GameTestHelper helper) {
        BlockPos crank = new BlockPos(0, 2, 2);
        helper.setBlock(crank, com.simibubi.create.AllBlocks.HAND_CRANK.getDefaultState()
                .setValue(com.simibubi.create.content.kinetics.crank.HandCrankBlock.FACING, Direction.WEST));
        for (int x = 1; x <= 8; x++)
            helper.setBlock(new BlockPos(x, 2, 2), CSBlocks.FLYWHEEL.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        long[] nanos = {0};
        int[] samples = {0};
        helper.onEachTick(() -> {
            if (helper.getTick() < 2 || helper.getTick() > 240)
                return;
            com.simibubi.create.content.kinetics.crank.HandCrankBlockEntity c = helper.getBlockEntity(crank);
            if (helper.getTick() % 4 == 0)
                c.turn(false);
            if (helper.getTick() < 20)
                return;
            float draw = 0;
            long start = System.nanoTime();
            for (int x = 1; x <= 8; x++) {
                FlywheelBlockEntity be = helper.getBlockEntity(new BlockPos(x, 2, 2));
                helper.assertFalse(be.isOverStressed(), "Red sobrecargada en el tick " + helper.getTick());
                helper.assertFalse(be.isDischarging(), "El volante " + x + " descarga con la manivela girando");
                draw += be.getChargeDraw();
            }
            nanos[0] += System.nanoTime() - start;
            samples[0]++;
            var network = c.getOrCreateNetwork();
            helper.assertTrue(network.calculateStress() <= network.calculateCapacity(),
                    "Estrés " + network.calculateStress() + " > capacidad " + network.calculateCapacity());
            helper.assertTrue(draw <= c.calculateAddedStressCapacity() * Math.abs(c.getGeneratedSpeed()) + 1,
                    "Los volantes piden " + draw);
        });
        helper.runAtTickTime(245, () -> {
            float draw = 0, stored = 0;
            for (int x = 1; x <= 8; x++) {
                FlywheelBlockEntity be = helper.getBlockEntity(new BlockPos(x, 2, 2));
                draw += be.getChargeDraw();
                stored += be.getStoredEnergy();
            }
            helper.assertTrue(draw > 0 && stored > 0, "Los volantes no cargan: draw " + draw + ", stored " + stored);
            com.kikomola.creatisfactory.Creatisfactory.LOGGER.info("manyBuffersNeverOverstress: draw total {} SU, guardado {}",
                    draw, stored);
            helper.succeed();
        });
    }
}
