package com.kikomola.creatisfactory.content.meteor;

import com.kikomola.creatisfactory.content.monitor.FaceText;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Cuenta atrás en la cara frontal y, debajo, la distancia al impacto. */
public class MeteorDetectorRenderer extends SmartBlockEntityRenderer<MeteorDetectorBlockEntity> {
    public MeteorDetectorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MeteorDetectorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        Direction facing = be.getBlockState().getValue(MeteorDetectorBlock.FACING);
        String value, unit;
        int color = FaceText.VALUE_COLOR;
        BlockPos target = be.getTarget();
        if (!be.isActive()) {
            value = "--";
            unit = "offline";
            color = FaceText.UNIT_COLOR;
        } else if (target == null) {
            value = "0";
            unit = "meteors";
        } else {
            value = MeteorDetectorBlockEntity.time(be.getTicksLeft());
            unit = (int) Math.sqrt(target.distSqr(be.getBlockPos())) + "m";
            color = FaceText.ALERT_COLOR;
        }
        FaceText.render(ms, buffer, facing, .5f, .5f, 10 / 16f, value, unit, color);
    }
}
