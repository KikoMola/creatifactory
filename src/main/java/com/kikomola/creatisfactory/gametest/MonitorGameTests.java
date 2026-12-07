package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.controldisplay.ControlDisplayBlock;
import com.kikomola.creatisfactory.content.controldisplay.ControlDisplayBlockEntity;
import com.kikomola.creatisfactory.content.fluidmeter.FluidMeterBlockEntity;
import com.kikomola.creatisfactory.content.monitor.SensorLinks;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.kikomola.creatisfactory.content.networkmonitor.NetworkMonitorBlockEntity;
import com.kikomola.creatisfactory.content.storagesensor.StorageSensorBlock;
import com.kikomola.creatisfactory.content.storagesensor.StorageSensorBlockEntity;
import com.kikomola.creatisfactory.content.tablet.EngineersTabletItem;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/** Pruebas del hito 3: sensores, frecuencias, pantalla de control y tablilla. */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class MonitorGameTests {

    private static void spinMotor(GameTestHelper helper, BlockPos motor, int speed) {
        helper.runAfterDelay(2, () -> {
            CreativeMotorBlockEntity be = helper.getBlockEntity(motor);
            be.generatedSpeed.setValue(speed);
        });
    }

    /**
     * Depósito → bomba → caudalímetro → depósito. Lo que mide el caudalímetro tiene que ser exactamente
     * lo que llega al segundo depósito.
     */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 600)
    public static void fluidMeterMeasuresPumpedFluid(GameTestHelper helper) {
        BlockPos source = new BlockPos(1, 2, 2);
        BlockPos pump = new BlockPos(2, 2, 2);
        BlockPos meter = new BlockPos(3, 2, 2);
        BlockPos target = new BlockPos(4, 2, 2);
        helper.setBlock(source, AllBlocks.FLUID_TANK.getDefaultState());
        helper.setBlock(target, AllBlocks.FLUID_TANK.getDefaultState());
        helper.setBlock(pump, AllBlocks.MECHANICAL_PUMP.getDefaultState().setValue(PumpBlock.FACING, Direction.EAST));
        helper.setBlock(meter, CSBlocks.FLUID_METER.getDefaultState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        helper.setBlock(new BlockPos(2, 3, 2), AllBlocks.COGWHEEL.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        helper.setBlock(new BlockPos(1, 3, 2), AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(CreativeMotorBlock.FACING, Direction.EAST));
        spinMotor(helper, new BlockPos(1, 3, 2), 64);

        helper.runAfterDelay(5, () -> {
            IFluidHandler tank = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                    helper.absolutePos(source), Direction.UP);
            helper.assertTrue(tank != null, "El depósito de origen no tiene capacidad de fluidos");
            tank.fill(new FluidStack(Fluids.WATER, 8000), IFluidHandler.FluidAction.EXECUTE);
        });

        helper.runAtTickTime(400, () -> {
            FluidMeterBlockEntity be = helper.getBlockEntity(meter);
            IFluidHandler out = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                    helper.absolutePos(target), Direction.UP);
            int arrived = out.getFluidInTank(0).getAmount();
            helper.assertTrue(arrived > 0, "No ha llegado agua al depósito de destino");
            helper.assertTrue(be.getTotalRecorded() == arrived,
                    "Caudalímetro midió " + be.getTotalRecorded() + " mB, llegaron " + arrived + " mB");
            helper.assertTrue(be.getRate() > 0, "El caudal debería ser positivo");
            helper.assertTrue(be.getFluid() == Fluids.WATER, "Fluido medido: " + be.getFluid());
            Creatisfactory.LOGGER.info("Caudalímetro: {} mB medidos, {} mB/min", be.getTotalRecorded(), be.getRate());
            helper.succeed();
        });
    }

    /** Motor → monitor → prensa: el monitor ve capacidad, uso y a la prensa como consumidor. */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 200)
    public static void networkMonitorReadsStress(GameTestHelper helper) {
        BlockPos motor = new BlockPos(1, 2, 2);
        BlockPos monitor = new BlockPos(2, 2, 2);
        helper.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
        helper.setBlock(monitor, CSBlocks.NETWORK_MONITOR.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        helper.setBlock(new BlockPos(3, 2, 2), AllBlocks.SHAFT.getDefaultState()
                .setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        helper.setBlock(new BlockPos(4, 2, 2), AllBlocks.MECHANICAL_PRESS.getDefaultState()
                .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.EAST));
        spinMotor(helper, motor, 32);

        helper.succeedWhen(() -> {
            NetworkMonitorBlockEntity be = helper.getBlockEntity(monitor);
            helper.assertTrue(be.getCapacity() > 0, "Capacidad 0");
            helper.assertTrue(be.getStress() > 0, "Uso 0");
            helper.assertTrue(!be.getConsumers().isEmpty()
                            && be.getConsumers().getFirst().block() == AllBlocks.MECHANICAL_PRESS.get(),
                    "Consumidores: " + be.getConsumers());
            SensorReading reading = be.getReading();
            helper.assertTrue(reading.max() == be.getCapacity() && reading.value() == be.getStress(), "Lectura incoherente");
        });
    }

    /** El umbral: alerta por debajo del porcentaje y al llenarse; sin capacidad, solo vacío. */
    @GameTest(template = CSGameTests.FLOOR)
    public static void storageAlertRules(GameTestHelper helper) {
        helper.assertTrue(StorageSensorBlockEntity.computeAlert(5, 100, 10), "5% < 10%");
        helper.assertFalse(StorageSensorBlockEntity.computeAlert(10, 100, 10), "10% no es < 10%");
        helper.assertTrue(StorageSensorBlockEntity.computeAlert(100, 100, 10), "lleno");
        helper.assertFalse(StorageSensorBlockEntity.computeAlert(50, 100, 0), "umbral 0");
        helper.assertTrue(StorageSensorBlockEntity.computeAlert(0, 0, 10), "sin capacidad y vacío");
        helper.assertFalse(StorageSensorBlockEntity.computeAlert(3, 0, 10), "sin capacidad con algo");
        helper.succeed();
    }

    /**
     * Cofre con 32 lingotes, sensor encima, pantalla de control 2x2 y tablilla con la misma frecuencia:
     * la pantalla ve la lectura, la tablilla también, y al vaciar el cofre la pantalla da redstone.
     */
    @GameTest(template = CSGameTests.FLOOR, timeoutTicks = 300)
    public static void storageSensorFeedsControlDisplay(GameTestHelper helper) {
        BlockPos chest = new BlockPos(1, 2, 1);
        BlockPos sensor = chest.above();
        helper.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(chest), null);
        items.insertItem(0, new ItemStack(Items.IRON_INGOT, 32), false);
        helper.setBlock(sensor, CSBlocks.STORAGE_SENSOR.getDefaultState().setValue(StorageSensorBlock.FACING, Direction.UP));

        // Pantalla 2x2 mirando al sur, con el controlador abajo a la izquierda (oeste)
        for (int x = 0; x < 2; x++)
            for (int y = 0; y < 2; y++)
                helper.setBlock(new BlockPos(5 + x, 2 + y, 3), CSBlocks.CONTROL_DISPLAY.getDefaultState()
                        .setValue(ControlDisplayBlock.FACING, Direction.SOUTH));

        ItemStack a = new ItemStack(Items.IRON_INGOT);
        ItemStack b = new ItemStack(Items.REDSTONE);
        helper.runAfterDelay(2, () -> {
            setFrequency(helper, sensor, a, b);
            setFrequency(helper, new BlockPos(6, 3, 3), a, b);
        });

        int[] phase = {0};
        helper.onEachTick(() -> {
            if (phase[0] != 0 || helper.getTick() < 45)
                return;
            ControlDisplayBlockEntity controller = helper.getBlockEntity(new BlockPos(5, 2, 3));
            helper.assertTrue(controller.isController() && controller.getWidth() == 2 && controller.getHeight() == 2,
                    "Forma: " + controller.getWidth() + "x" + controller.getHeight());
            List<SensorReading> readings = controller.getReadings();
            helper.assertTrue(readings.size() == 1 && readings.getFirst().value() == 32,
                    "Lecturas de la pantalla: " + readings);

            ItemStack tablet = CSItems.ENGINEERS_TABLET.asStack();
            EngineersTabletItem.setFrequency(tablet, helper.getLevel().registryAccess(), a, b);
            List<SensorReading> viaTablet = SensorLinks.readings(helper.getLevel().getServer(),
                    EngineersTabletItem.getFrequency(tablet, helper.getLevel().registryAccess()));
            helper.assertTrue(viaTablet.size() == 1, "La tablilla ve " + viaTablet.size() + " sensores");

            // Vaciar el cofre: el sensor entra en alerta y la pantalla emite redstone
            items.extractItem(0, 64, false);
            phase[0] = 1;
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(phase[0] == 1, "Esperando la primera fase");
            StorageSensorBlockEntity be = helper.getBlockEntity(sensor);
            helper.assertTrue(be.isAlert(), "El sensor debería estar en alerta con el cofre vacío");
            int signal = helper.getLevel().getSignal(helper.absolutePos(new BlockPos(6, 2, 3)), Direction.SOUTH);
            helper.assertTrue(signal == 15, "La pantalla debería dar redstone 15 y da " + signal);
        });
    }

    private static void setFrequency(GameTestHelper helper, BlockPos pos, ItemStack first, ItemStack second) {
        SmartBlockEntity be = helper.getBlockEntity(pos);
        LinkBehaviour link = BlockEntityBehaviour.get(be, LinkBehaviour.TYPE);
        link.setFrequency(true, first);
        link.setFrequency(false, second);
    }
}
