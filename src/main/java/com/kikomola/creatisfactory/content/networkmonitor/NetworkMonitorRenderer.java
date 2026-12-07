package com.kikomola.creatisfactory.content.networkmonitor;

import com.kikomola.creatisfactory.content.monitor.FaceText;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** El eje que lo atraviesa (lo pinta Create) y el porcentaje de uso de la red en las pantallas laterales. */
public class NetworkMonitorRenderer extends ShaftRenderer<NetworkMonitorBlockEntity> {
    public NetworkMonitorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(NetworkMonitorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        Direction.Axis axis = be.getBlockState().getValue(RotatedPillarKineticBlock.AXIS);
        Direction side = axis == Direction.Axis.X ? Direction.NORTH : Direction.EAST;
        int percent = Math.round(be.usage() * 100);
        int color = be.isAlert() ? FaceText.ALERT_COLOR : percent > 80 ? 0xFFE3B341 : FaceText.VALUE_COLOR;
        for (Direction face : new Direction[]{side, side.getOpposite()})
            FaceText.render(ms, buffer, face, .5f, .5f, 8 / 16f, percent + "%", "stress", color);
    }
}
