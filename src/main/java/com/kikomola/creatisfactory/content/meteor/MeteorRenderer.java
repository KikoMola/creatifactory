package com.kikomola.creatisfactory.content.meteor;

import com.kikomola.creatisfactory.registry.CSBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** El meteorito se pinta como un bloque de fragmento grande y girando. */
public class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MeteorEntity entity, float yaw, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light) {
        float t = entity.tickCount + partialTicks;
        ms.pushPose();
        ms.translate(0, .75, 0);
        ms.mulPose(Axis.YP.rotationDegrees(t * 13));
        ms.mulPose(Axis.XP.rotationDegrees(t * 7));
        ms.scale(1.6f, 1.6f, 1.6f);
        ms.translate(-.5, -.5, -.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(CSBlocks.METEORITE_FRAGMENT.getDefaultState(), ms, buffer,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        ms.popPose();
        super.render(entity, yaw, partialTicks, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MeteorEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
