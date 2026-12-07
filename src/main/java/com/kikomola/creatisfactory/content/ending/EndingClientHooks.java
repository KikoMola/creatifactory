package com.kikomola.creatisfactory.content.ending;

import net.minecraft.client.Minecraft;

public final class EndingClientHooks {
    public static void showCredits() {
        Minecraft.getInstance().setScreen(new CreditsScreen());
    }

    private EndingClientHooks() {
    }
}
