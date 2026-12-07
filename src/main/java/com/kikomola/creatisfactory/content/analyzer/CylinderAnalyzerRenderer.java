package com.kikomola.creatisfactory.content.analyzer;

import com.kikomola.creatisfactory.content.monitor.FaceText;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Progreso del análisis en las cuatro caras. */
public class CylinderAnalyzerRenderer extends ShaftRenderer<CylinderAnalyzerBlockEntity> {
    public CylinderAnalyzerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(CylinderAnalyzerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        String value;
        int color = FaceText.VALUE_COLOR;
        if (be.hasChoices()) {
            value = "!";
            color = 0xFFE3B341;
        } else if (!be.hasCylinder()) {
            value = "-";
            color = FaceText.UNIT_COLOR;
        } else {
            value = Math.round(be.getProgress() * 100) + "%";
            if (!be.isWorking())
                color = FaceText.ALERT_COLOR;
        }
        for (Direction side : Direction.Plane.HORIZONTAL)
            FaceText.render(ms, buffer, side, 10 / 16f, .5f, 9 / 16f, value, "memory", color);
    }
}
