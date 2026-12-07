package com.kikomola.creatisfactory.content.fluidmeter;

import com.kikomola.creatisfactory.content.monitor.FaceText;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;

/** Muestra mB/min en las dos pantallas laterales del caudalímetro. */
public class FluidMeterRenderer extends SmartBlockEntityRenderer<FluidMeterBlockEntity> {
    public FluidMeterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(FluidMeterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        Direction.Axis axis = be.getBlockState().getValue(RotatedPillarBlock.AXIS);
        Direction side = axis == Direction.Axis.X ? Direction.NORTH : Direction.EAST;
        String value = SensorReading.format(be.getRate());
        int color = be.isAlert() ? FaceText.ALERT_COLOR : FaceText.VALUE_COLOR;
        for (Direction face : new Direction[]{side, side.getOpposite()})
            FaceText.render(ms, buffer, face, .5f, 6 / 16f, 8 / 16f, value, "mB/min", color);
    }
}
