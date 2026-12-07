package com.kikomola.creatisfactory.content.storagesensor;

import com.kikomola.creatisfactory.content.monitor.FaceText;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Porcentaje de llenado (o cantidad, si no hay capacidad) en el centro del panel. */
public class StorageSensorRenderer extends SmartBlockEntityRenderer<StorageSensorBlockEntity> {
    public StorageSensorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(StorageSensorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        Direction facing = be.getBlockState().getValue(StorageSensorBlock.FACING);
        float fraction = be.fraction();
        String value = fraction < 0 ? SensorReading.format(be.getAmount()) : Math.round(fraction * 100) + "%";
        String unit = be.isFluid() ? "mB" : "items";
        int color = be.isAlert() ? FaceText.ALERT_COLOR : FaceText.VALUE_COLOR;

        ms.pushPose();
        if (facing.getAxis().isVertical()) {
            // Gira el bloque para que la cara de arriba/abajo quede como una cara sur y reutilizar el mismo dibujo
            ms.translate(.5, .5, .5);
            ms.mulPose(Axis.XP.rotationDegrees(facing == Direction.UP ? -90 : 90));
            ms.translate(-.5, -.5, -.5);
            facing = Direction.SOUTH;
        }
        FaceText.render(ms, buffer, facing, .5f, 0, 5 / 16f, value, unit, color);
        ms.popPose();
    }
}
