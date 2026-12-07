package com.kikomola.creatisfactory.content.springbattery;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

/** Eje girando y una aguja de carga en cada cara lateral; toda la columna marca la carga del bloque de abajo. */
public class SpringBatteryRenderer extends ShaftRenderer<SpringBatteryBlockEntity> {
    private static final float SWEEP = 240;
    private static final int NEEDLE = 0xFFE8463A;
    private static final int HUB = 0xFF2A2A2A;

    public SpringBatteryRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(SpringBatteryBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        float fraction = be.controller().fraction();
        // De -120° (vacía) a +120° (llena), con 0° hacia arriba
        float angle = -SWEEP / 2 + SWEEP * fraction;
        VertexConsumer vc = buffer.getBuffer(RenderType.textBackground());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            ms.pushPose();
            ms.translate(.5, .5, .5);
            ms.mulPose(Axis.YP.rotationDegrees(-side.toYRot()));
            ms.translate(0, 1.5 / 16f, 8 / 16f + 0.003f);
            ms.mulPose(Axis.ZP.rotationDegrees(-angle));
            Matrix4f pose = ms.last().pose();
            quad(vc, pose, -0.4f / 16, -0.6f / 16, 0.8f / 16, 4.2f / 16, NEEDLE, 0);
            quad(vc, pose, -0.8f / 16, -0.8f / 16, 1.6f / 16, 1.6f / 16, HUB, 0.0005f);
            ms.popPose();
        }
    }

    private static void quad(VertexConsumer vc, Matrix4f pose, float x, float y, float w, float h, int argb, float z) {
        int light = LightTexture.FULL_BRIGHT;
        vc.addVertex(pose, x, y, z).setColor(argb).setLight(light);
        vc.addVertex(pose, x + w, y, z).setColor(argb).setLight(light);
        vc.addVertex(pose, x + w, y + h, z).setColor(argb).setLight(light);
        vc.addVertex(pose, x, y + h, z).setColor(argb).setLight(light);
    }
}
