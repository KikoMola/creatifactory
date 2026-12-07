package com.kikomola.creatisfactory.client.ponder;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Registra las escenas de Ponder del mod. Las escenas se definen en {@link CSPonderScenes}. */
public class CSPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return Creatisfactory.ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.addStoryBoard(CSBlocks.BELT_COUNTER, "belt_counter", CSPonderScenes::beltCounter);
        h.addStoryBoard(CSBlocks.MILESTONE_TABLE, "milestone_table", CSPonderScenes::milestoneTable);
        h.addStoryBoard(CSBlocks.FLUID_METER, "fluid_meter", CSPonderShowcase::fluidMeter);
        h.addStoryBoard(CSBlocks.NETWORK_MONITOR, "network_monitor", CSPonderShowcase::networkMonitor);
        h.addStoryBoard(CSBlocks.STORAGE_SENSOR, "storage_sensor", CSPonderShowcase::storageSensor);
        h.addStoryBoard(CSBlocks.CONTROL_DISPLAY, "control_display", CSPonderShowcase::controlDisplay);
        h.addStoryBoard(CSBlocks.FLYWHEEL, "flywheel", CSPonderShowcase::flywheel);
        h.addStoryBoard(CSBlocks.SPRING_BATTERY, "spring_battery", CSPonderShowcase::springBattery);
        h.addStoryBoard(CSBlocks.PRIORITY_CLUTCH, "priority_clutch", CSPonderShowcase::priorityClutch);
        h.addStoryBoard(CSBlocks.CENTRIFUGAL_GOVERNOR, "centrifugal_governor", CSPonderShowcase::centrifugalGovernor);
        h.addStoryBoard(CSBlocks.CYLINDER_ANALYZER, "cylinder_analyzer", CSPonderShowcase::cylinderAnalyzer);
        h.addStoryBoard(CSBlocks.CARD_PUNCH, "card_punch", CSPonderShowcase::cardPunch);
        h.addStoryBoard(CSBlocks.ASTROLABE_TERMINAL, "astrolabe_terminal", CSPonderShowcase::astrolabeTerminal);
        h.addStoryBoard(CSBlocks.METEOR_DETECTOR, "meteor_detector", CSPonderShowcase::meteorDetector);
        h.addStoryBoard(CSBlocks.PROPORTIONAL_SPLITTER, "proportional_splitter", CSPonderShowcase::proportionalSplitter);
        h.addStoryBoard(CSBlocks.PRIORITY_MERGER, "priority_merger", CSPonderShowcase::priorityMerger);
    }
}
