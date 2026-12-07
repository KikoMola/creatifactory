package com.kikomola.creatisfactory.content.milestone;

import com.kikomola.creatisfactory.progress.ProgressSnapshot;
import com.kikomola.creatisfactory.progress.Progression;
import com.kikomola.creatisfactory.progress.TierDefinition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Panel flotante sobre la Mesa de hitos, siempre mirando al jugador: nombre del tier en curso
 * y una fila por entrega con su item, una barra de progreso y la cuenta.
 */
public class MilestoneTableRenderer extends SmartBlockEntityRenderer<MilestoneTableBlockEntity> {
    private static final double MAX_DISTANCE_SQR = 24 * 24;
    /** Un píxel de texto en bloques. */
    private static final float PX = 1 / 96f;
    private static final int PANEL_WIDTH = 120;
    private static final int ROW_HEIGHT = 14;
    private static final int BACKGROUND = 0xB0151A1E;
    private static final int BAR_BACK = 0xFF3A3F44;
    private static final int BAR_FILL = 0xFFE3B341;
    private static final int BAR_DONE = 0xFF6CC24A;

    public MilestoneTableRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MilestoneTableBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 center = Vec3.atCenterOf(be.getBlockPos());
        if (camera.getPosition().distanceToSqr(center) > MAX_DISTANCE_SQR)
            return;

        ProgressSnapshot snapshot = Progression.view(be.getLevel());
        TierDefinition current = snapshot.current();
        Font font = Minecraft.getInstance().font;

        Component title;
        int rows;
        if (current == null) {
            title = Component.translatable("creatisfactory.progress.all_done");
            rows = 0;
        } else {
            title = Component.translatable("creatisfactory.milestone.tier_title", current.tier(), current.name());
            rows = snapshot.isWaitingForPhase() ? 1 : current.deliveries().size();
        }
        int height = 14 + rows * ROW_HEIGHT + 2;

        ms.pushPose();
        ms.translate(.5, 1.25 + height * PX, .5);
        ms.mulPose(Axis.YP.rotationDegrees(-camera.getYRot() + 180));
        ms.scale(PX, -PX, PX);
        Matrix4f pose = ms.last().pose();

        float left = -PANEL_WIDTH / 2f;
        quad(buffer, pose, left - 3, -3, PANEL_WIDTH + 6, height + 3, BACKGROUND, -0.3f);

        FormattedCharSequence titleText = fit(font, title, PANEL_WIDTH);
        font.drawInBatch(titleText, -font.width(titleText) / 2f, 1, 0xFFFFFFFF, false, pose, buffer,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);

        if (current != null && snapshot.isWaitingForPhase()) {
            Component text = Component.translatable("creatisfactory.progress.needs_phase", current.requiresPhase());
            FormattedCharSequence line = fit(font, text, PANEL_WIDTH);
            font.drawInBatch(line, -font.width(line) / 2f, 15, 0xFFE3B341, false, pose, buffer,
                    Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        } else if (current != null) {
            for (int i = 0; i < current.deliveries().size(); i++)
                renderRow(be, ms, buffer, font, current.deliveries().get(i), snapshot.delivered(i), 14 + i * ROW_HEIGHT);
        }
        ms.popPose();
    }

    private void renderRow(MilestoneTableBlockEntity be, PoseStack ms, MultiBufferSource buffer, Font font,
                           TierDefinition.Delivery delivery, int have, int y) {
        Matrix4f pose = ms.last().pose();
        float left = -PANEL_WIDTH / 2f;
        int clamped = Math.min(have, delivery.count());
        boolean done = clamped >= delivery.count();

        // Icono
        ItemStack icon = delivery.icon();
        if (!icon.isEmpty()) {
            ms.pushPose();
            ms.translate(left + 6, y + 6, 0.1f);
            ms.scale(11, -11, 0.01f);
            Minecraft.getInstance().getItemRenderer().renderStatic(icon, ItemDisplayContext.GUI,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
            ms.popPose();
        }

        // Barra
        float barLeft = left + 15;
        float barWidth = 60;
        quad(buffer, pose, barLeft, y + 3, barWidth, 6, BAR_BACK, -0.2f);
        quad(buffer, pose, barLeft, y + 3, barWidth * clamped / delivery.count(), 6, done ? BAR_DONE : BAR_FILL, -0.1f);

        // Cuenta
        String count = clamped + "/" + delivery.count();
        font.drawInBatch(count, barLeft + barWidth + 4, y + 2, done ? BAR_DONE : 0xFFDDDDDD, false, pose, buffer,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
    }

    private static FormattedCharSequence fit(Font font, Component text, int width) {
        if (font.width(text) <= width)
            return text.getVisualOrderText();
        return font.split(text, width).getFirst();
    }

    private static void quad(MultiBufferSource buffer, Matrix4f pose, float x, float y, float w, float h, int argb, float z) {
        VertexConsumer vc = buffer.getBuffer(RenderType.textBackground());
        int light = LightTexture.FULL_BRIGHT;
        vc.addVertex(pose, x, y, z).setColor(argb).setLight(light);
        vc.addVertex(pose, x, y + h, z).setColor(argb).setLight(light);
        vc.addVertex(pose, x + w, y + h, z).setColor(argb).setLight(light);
        vc.addVertex(pose, x + w, y, z).setColor(argb).setLight(light);
    }

    @Override
    public boolean shouldRenderOffScreen(MilestoneTableBlockEntity blockEntity) {
        return true;
    }
}
