package com.kikomola.creatisfactory.content.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

/** Pinta un valor grande y su unidad debajo sobre la pantalla de una cara del bloque. */
public final class FaceText {
    public static final int VALUE_COLOR = 0xFF7FD8EE;
    public static final int UNIT_COLOR = 0xFF5FA8BA;
    public static final int ALERT_COLOR = 0xFFFF5A4A;

    /**
     * @param side      cara (horizontal) sobre la que se pinta
     * @param centerY   altura del centro de la pantalla, en bloques
     * @param faceDist  distancia del centro del bloque a la superficie de la pantalla, en bloques
     * @param width     ancho disponible, en bloques
     */
    public static void render(PoseStack ms, MultiBufferSource buffer, Direction side, float centerY, float faceDist,
                              float width, String value, String unit, int valueColor) {
        Font font = Minecraft.getInstance().font;
        ms.pushPose();
        ms.translate(.5, centerY, .5);
        ms.mulPose(Axis.YP.rotationDegrees(-side.toYRot()));
        ms.translate(0, 0, faceDist + 0.002f);

        float valueScale = Math.min(width / Math.max(1, font.width(value)), width * .4f / font.lineHeight);
        ms.pushPose();
        ms.translate(0, width * .15f, 0);
        ms.scale(valueScale, -valueScale, valueScale);
        drawCentered(font, value, valueColor, ms.last().pose(), buffer);
        ms.popPose();

        float unitScale = Math.min(width / Math.max(1, font.width(unit)), width * .2f / font.lineHeight);
        ms.pushPose();
        ms.translate(0, -width * .25f, 0);
        ms.scale(unitScale, -unitScale, unitScale);
        drawCentered(font, unit, UNIT_COLOR, ms.last().pose(), buffer);
        ms.popPose();

        ms.popPose();
    }

    private static void drawCentered(Font font, String text, int color, Matrix4f pose, MultiBufferSource buffer) {
        font.drawInBatch(text, -font.width(text) / 2f, -font.lineHeight / 2f, color, false, pose, buffer,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
    }

    private FaceText() {
    }
}
