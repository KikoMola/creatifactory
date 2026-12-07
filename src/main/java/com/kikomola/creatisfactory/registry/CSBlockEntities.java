package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlockEntity;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterRenderer;
import com.kikomola.creatisfactory.content.milestone.MilestoneTableBlockEntity;
import com.kikomola.creatisfactory.content.milestone.MilestoneTableRenderer;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.kikomola.creatisfactory.content.controldisplay.ControlDisplayBlockEntity;
import com.kikomola.creatisfactory.content.controldisplay.ControlDisplayRenderer;
import com.kikomola.creatisfactory.content.fluidmeter.FluidMeterBlockEntity;
import com.kikomola.creatisfactory.content.fluidmeter.FluidMeterRenderer;
import com.kikomola.creatisfactory.content.networkmonitor.NetworkMonitorBlockEntity;
import com.kikomola.creatisfactory.content.networkmonitor.NetworkMonitorRenderer;
import com.kikomola.creatisfactory.content.storagesensor.StorageSensorBlockEntity;
import com.kikomola.creatisfactory.content.storagesensor.StorageSensorRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.kikomola.creatisfactory.content.flywheel.FlywheelBlockEntity;
import com.kikomola.creatisfactory.content.flywheel.FlywheelRenderer;
import com.kikomola.creatisfactory.content.priorityclutch.PriorityClutchBlockEntity;
import com.kikomola.creatisfactory.content.springbattery.SpringBatteryBlockEntity;
import com.kikomola.creatisfactory.content.springbattery.SpringBatteryRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.kikomola.creatisfactory.content.analyzer.CylinderAnalyzerBlockEntity;
import com.kikomola.creatisfactory.content.analyzer.CylinderAnalyzerRenderer;
import com.kikomola.creatisfactory.content.governor.CentrifugalGovernorBlockEntity;
import com.kikomola.creatisfactory.content.astrolabe.AstrolabeRenderer;
import com.kikomola.creatisfactory.content.astrolabe.AstrolabeTerminalBlockEntity;
import com.kikomola.creatisfactory.content.cardpunch.CardPunchBlockEntity;
import com.kikomola.creatisfactory.content.meteor.MeteorDetectorBlockEntity;
import com.kikomola.creatisfactory.content.meteor.MeteorDetectorRenderer;
import com.kikomola.creatisfactory.content.logistics.PriorityMergerBlockEntity;
import com.kikomola.creatisfactory.content.logistics.ProportionalSplitterBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public final class CSBlockEntities {
    public static final BlockEntityEntry<BeltCounterBlockEntity> BELT_COUNTER = Creatisfactory.REGISTRATE
            .blockEntity("belt_counter", BeltCounterBlockEntity::new)
            .validBlocks(CSBlocks.BELT_COUNTER)
            .renderer(() -> BeltCounterRenderer::new)
            .register();

    public static final BlockEntityEntry<MilestoneTableBlockEntity> MILESTONE_TABLE = Creatisfactory.REGISTRATE
            .blockEntity("milestone_table", MilestoneTableBlockEntity::new)
            .validBlocks(CSBlocks.MILESTONE_TABLE)
            .renderer(() -> MilestoneTableRenderer::new)
            .register();

    public static final BlockEntityEntry<FluidMeterBlockEntity> FLUID_METER = Creatisfactory.REGISTRATE
            .blockEntity("fluid_meter", FluidMeterBlockEntity::new)
            .validBlocks(CSBlocks.FLUID_METER)
            .renderer(() -> FluidMeterRenderer::new)
            .register();

    public static final BlockEntityEntry<NetworkMonitorBlockEntity> NETWORK_MONITOR = Creatisfactory.REGISTRATE
            .blockEntity("network_monitor", NetworkMonitorBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, true)
            .validBlocks(CSBlocks.NETWORK_MONITOR)
            .renderer(() -> NetworkMonitorRenderer::new)
            .register();

    public static final BlockEntityEntry<StorageSensorBlockEntity> STORAGE_SENSOR = Creatisfactory.REGISTRATE
            .blockEntity("storage_sensor", StorageSensorBlockEntity::new)
            .validBlocks(CSBlocks.STORAGE_SENSOR)
            .renderer(() -> StorageSensorRenderer::new)
            .register();

    public static final BlockEntityEntry<ControlDisplayBlockEntity> CONTROL_DISPLAY = Creatisfactory.REGISTRATE
            .blockEntity("control_display", ControlDisplayBlockEntity::new)
            .validBlocks(CSBlocks.CONTROL_DISPLAY)
            .renderer(() -> ControlDisplayRenderer::new)
            .register();

    public static final BlockEntityEntry<FlywheelBlockEntity> FLYWHEEL = Creatisfactory.REGISTRATE
            .blockEntity("flywheel", FlywheelBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, true)
            .validBlocks(CSBlocks.FLYWHEEL)
            .renderer(() -> FlywheelRenderer::new)
            .register();

    public static final BlockEntityEntry<SpringBatteryBlockEntity> SPRING_BATTERY = Creatisfactory.REGISTRATE
            .blockEntity("spring_battery", SpringBatteryBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, true)
            .validBlocks(CSBlocks.SPRING_BATTERY)
            .renderer(() -> SpringBatteryRenderer::new)
            .register();

    public static final BlockEntityEntry<PriorityClutchBlockEntity> PRIORITY_CLUTCH = Creatisfactory.REGISTRATE
            .blockEntity("priority_clutch", PriorityClutchBlockEntity::new)
            .visual(() -> SplitShaftVisual::new, false)
            .validBlocks(CSBlocks.PRIORITY_CLUTCH)
            .renderer(() -> SplitShaftRenderer::new)
            .register();

    public static final BlockEntityEntry<CylinderAnalyzerBlockEntity> CYLINDER_ANALYZER = Creatisfactory.REGISTRATE
            .blockEntity("cylinder_analyzer", CylinderAnalyzerBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, true)
            .validBlocks(CSBlocks.CYLINDER_ANALYZER)
            .renderer(() -> CylinderAnalyzerRenderer::new)
            .register();

    public static final BlockEntityEntry<CentrifugalGovernorBlockEntity> CENTRIFUGAL_GOVERNOR = Creatisfactory.REGISTRATE
            .blockEntity("centrifugal_governor", CentrifugalGovernorBlockEntity::new)
            .visual(() -> SplitShaftVisual::new, false)
            .validBlocks(CSBlocks.CENTRIFUGAL_GOVERNOR)
            .renderer(() -> SplitShaftRenderer::new)
            .register();

    public static final BlockEntityEntry<AstrolabeTerminalBlockEntity> ASTROLABE_TERMINAL = Creatisfactory.REGISTRATE
            .blockEntity("astrolabe_terminal", AstrolabeTerminalBlockEntity::new)
            .validBlocks(CSBlocks.ASTROLABE_TERMINAL)
            .renderer(() -> AstrolabeRenderer::new)
            .register();

    public static final BlockEntityEntry<CardPunchBlockEntity> CARD_PUNCH = Creatisfactory.REGISTRATE
            .blockEntity("card_punch", CardPunchBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, true)
            .validBlocks(CSBlocks.CARD_PUNCH)
            .renderer(() -> com.simibubi.create.content.kinetics.base.ShaftRenderer::new)
            .register();

    public static final BlockEntityEntry<MeteorDetectorBlockEntity> METEOR_DETECTOR = Creatisfactory.REGISTRATE
            .blockEntity("meteor_detector", MeteorDetectorBlockEntity::new)
            .validBlocks(CSBlocks.METEOR_DETECTOR)
            .renderer(() -> MeteorDetectorRenderer::new)
            .register();

    public static final BlockEntityEntry<ProportionalSplitterBlockEntity> PROPORTIONAL_SPLITTER = Creatisfactory.REGISTRATE
            .blockEntity("proportional_splitter", ProportionalSplitterBlockEntity::new)
            .validBlocks(CSBlocks.PROPORTIONAL_SPLITTER)
            .renderer(() -> com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer::new)
            .register();

    public static final BlockEntityEntry<PriorityMergerBlockEntity> PRIORITY_MERGER = Creatisfactory.REGISTRATE
            .blockEntity("priority_merger", PriorityMergerBlockEntity::new)
            .validBlocks(CSBlocks.PRIORITY_MERGER)
            .register();

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(CSBlockEntities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MILESTONE_TABLE.get(),
                (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CYLINDER_ANALYZER.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ASTROLABE_TERMINAL.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CARD_PUNCH.get(), (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PROPORTIONAL_SPLITTER.get(), (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRIORITY_MERGER.get(), (be, side) -> be.getItemHandler(side));
    }

    private CSBlockEntities() {
    }
}
