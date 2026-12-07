package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterDisplaySource;
import com.kikomola.creatisfactory.content.monitor.SensorDisplaySource;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.simibubi.create.api.behaviour.display.DisplaySource;

public final class CSDisplaySources {
    public static final RegistryEntry<DisplaySource, BeltCounterDisplaySource> BELT_COUNTER = Creatisfactory.REGISTRATE
            .displaySource("belt_counter", BeltCounterDisplaySource::new)
            .register();

    public static final RegistryEntry<DisplaySource, SensorDisplaySource> SENSOR = Creatisfactory.REGISTRATE
            .displaySource("sensor", SensorDisplaySource::new)
            .register();

    public static void register() {
    }

    private CSDisplaySources() {
    }
}
