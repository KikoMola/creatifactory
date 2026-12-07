package com.kikomola.creatisfactory.content.milestone;

import net.minecraft.client.Minecraft;

/** Llamadas de cliente desde clases comunes. Solo se carga cuando se invoca en el cliente. */
public final class MilestoneClientHooks {
    public static void openScreen() {
        Minecraft.getInstance().setScreen(new MilestoneTableScreen());
    }

    private MilestoneClientHooks() {
    }
}
