package com.kikomola.creatisfactory.content.tablet;

import com.kikomola.creatisfactory.content.monitor.SensorReading;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

import java.util.List;

/** Puente a las clases de cliente de la tablilla. Solo se carga en el cliente. */
public final class TabletClientHooks {
    public static void openScreen(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new TabletScreen(hand));
    }

    public static void receive(List<SensorReading> readings) {
        if (Minecraft.getInstance().screen instanceof TabletScreen screen)
            screen.setReadings(readings);
    }

    private TabletClientHooks() {
    }
}
