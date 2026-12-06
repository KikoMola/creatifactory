package com.kikomola.creatisfactory.content.beltcounter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

/** Pinta el caudal en las dos pantallas laterales del contador. */
public class BeltCounterRenderer extends SmartBlockEntityRenderer<BeltCounterBlockEntity> {
    private static final int TEXT_COLOR = 0xFF7FD8EE;
    private static final int UNIT_COLOR = 0xFF5FA8BA;
    /** Centro de la pantalla del modelo, en píxeles (y) y su cara exterior (z), en el sistema de la cara sur. */
    private static final float SCREEN_CENTER_Y = 5 / 16f;
    private static final float SCREEN_FACE = 8.5f / 16f + 0.002f;
    private static final float SCREEN_WIDTH = 8 / 16f;

    public BeltCounterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(BeltCounterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

        Direction.Axis axis = be.getBlockState().getValue(BeltCounterBlock.HORIZONTAL_AXIS);
        Direction left = axis == Direction.Axis.X ? Direction.NORTH : Direction.EAST;

        String value = String.valueOf(be.getRate());
        renderScreen(ms, buffer, left, value);
        renderScreen(ms, buffer, left.getOpposite(), value);
    }

    private static void renderScreen(PoseStack ms, MultiBufferSource buffer, Direction side, String value) {
        Font font = Minecraft.getInstance().font;
        ms.pushPose();
        ms.translate(.5, SCREEN_CENTER_Y, .5);
        ms.mulPose(Axis.YP.rotationDegrees(-side.toYRot()));
        ms.translate(0, 0, SCREEN_FACE);

        // Número grande arriba
        float valueScale = Math.min(SCREEN_WIDTH / Math.max(1, font.width(value)), 3.5f / 16f / font.lineHeight);
        ms.pushPose();
        ms.translate(0, 1.2f / 16f, 0);
        ms.scale(valueScale, -valueScale, valueScale);
        drawCentered(font, value, TEXT_COLOR, ms.last().pose(), buffer);
        ms.popPose();

        // Unidad pequeña debajo
        String unit = "items/min";
        float unitScale = Math.min(SCREEN_WIDTH / font.width(unit), 1.6f / 16f / font.lineHeight);
        ms.pushPose();
        ms.translate(0, -2.0f / 16f, 0);
        ms.scale(unitScale, -unitScale, unitScale);
        drawCentered(font, unit, UNIT_COLOR, ms.last().pose(), buffer);
        ms.popPose();

        ms.popPose();
    }

    private static void drawCentered(Font font, String text, int color, Matrix4f pose, MultiBufferSource buffer) {
        float x = -font.width(text) / 2f;
        float y = -font.lineHeight / 2f;
        font.drawInBatch(text, x, y, color, false, pose, buffer, Font.DisplayMode.POLYGON_OFFSET, 0,
                LightTexture.FULL_BRIGHT);
    }
}
