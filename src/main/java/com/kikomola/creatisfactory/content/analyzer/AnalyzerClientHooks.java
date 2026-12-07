package com.kikomola.creatisfactory.content.analyzer;

import com.kikomola.creatisfactory.upgrade.UpgradeDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.List;

/** Puente a las clases de cliente del analizador. */
public final class AnalyzerClientHooks {
    public static void openScreen(BlockPos pos, List<UpgradeDefinition.Choice> choices) {
        Minecraft.getInstance().setScreen(new UpgradeChoiceScreen(pos, choices));
    }

    private AnalyzerClientHooks() {
    }
}
