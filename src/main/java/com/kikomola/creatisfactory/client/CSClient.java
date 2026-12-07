package com.kikomola.creatisfactory.client;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.client.ponder.CSPonderPlugin;
import com.kikomola.creatisfactory.progress.ProgressSnapshot;
import com.kikomola.creatisfactory.progress.Progression;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.Map;

/** Arranque del cliente. */
public final class CSClient {

    @EventBusSubscriber(modid = Creatisfactory.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            PonderIndex.addPlugin(new CSPonderPlugin());
        }

        @SubscribeEvent
        public static void onRegisterRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(com.kikomola.creatisfactory.registry.CSEntities.METEOR.get(),
                    com.kikomola.creatisfactory.content.meteor.MeteorRenderer::new);
        }
    }

    @EventBusSubscriber(modid = Creatisfactory.ID, value = Dist.CLIENT)
    public static final class GameEvents {
        /** Al salir de un mundo o servidor se olvida su progreso. */
        @SubscribeEvent
        public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            Progression.ClientView.set(ProgressSnapshot.EMPTY, Map.of());
            com.kikomola.creatisfactory.upgrade.Upgrades.ClientView.set(java.util.Set.of());
        }
    }

    private CSClient() {
    }
}
