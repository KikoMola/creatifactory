package com.kikomola.creatisfactory.content.astrolabe;

import com.kikomola.creatisfactory.progress.Progression;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * El Gran Astrolabio sobre su terminal. Crece con cada fase: 1 anillos armilares, 2 engranajes astronómicos,
 * 3 telescopio, 4 núcleo encendido con un haz de luz al cielo.
 */
public class AstrolabeRenderer extends SmartBlockEntityRenderer<AstrolabeTerminalBlockEntity> {
    private static final int BRASS = 0xFFD9B45C;
    private static final int BRASS_DARK = 0xFF8F6C2C;
    private static final int COPPER = 0xFFC97D4A;
    private static final int STEEL = 0xFF8B97A3;
    private static final int GOLD = 0xFFFFD24A;
    private static final int LENS = 0xFF7FD8EE;
    private static final float CENTER = 3.2f;

    public AstrolabeRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AstrolabeTerminalBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        int phase = Progression.phases(be.getLevel()).phase();
        if (phase <= 0 || be.getLevel() == null)
            return;
        float t = (be.getLevel().getGameTime() % 72000 + partialTicks) / 20f;
        VertexConsumer vc = buffer.getBuffer(RenderType.textBackground());
        ms.pushPose();
        ms.translate(.5, 1, .5);

        // Fase 1: pedestal y anillos armilares
        box(vc, ms.last().pose(), -.12f, 0, -.12f, .12f, CENTER - .3f, .12f, BRASS_DARK);
        ms.pushPose();
        ms.translate(0, CENTER, 0);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(t * 12));
        ms.mulPose(Axis.ZP.rotationDegrees(23.5f));
        ring(vc, ms.last().pose(), 1.8f, .14f, .22f, BRASS);
        ms.popPose();
        ms.pushPose();
        ms.mulPose(Axis.XP.rotationDegrees(90 + t * 20));
        ring(vc, ms.last().pose(), 1.5f, .12f, .18f, COPPER);
        ms.popPose();
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(90));
        ms.mulPose(Axis.XP.rotationDegrees(t * 30));
        ring(vc, ms.last().pose(), 1.2f, .1f, .16f, BRASS);
        ms.popPose();
        float core = phase >= 4 ? .3f + .05f * Mth.sin(t * 3) : .22f;
        box(vc, ms.last().pose(), -core, -core, -core, core, core, core, phase >= 4 ? GOLD : STEEL);
        ms.popPose();

        // Fase 2: engranajes astronómicos en la base
        if (phase >= 2) {
            ms.pushPose();
            ms.translate(-.55f, .55f, 0);
            ms.mulPose(Axis.YP.rotationDegrees(t * 40));
            gear(vc, ms.last().pose(), .9f, .12f, 16, BRASS);
            ms.popPose();
            ms.pushPose();
            ms.translate(.98f, .55f, 0);
            ms.mulPose(Axis.YP.rotationDegrees(-t * 40 * (.9f / .55f) + 360f / 20));
            gear(vc, ms.last().pose(), .55f, .12f, 10, COPPER);
            ms.popPose();
            ms.pushPose();
            ms.translate(0, 1.6f, -.45f);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.mulPose(Axis.YP.rotationDegrees(t * 25));
            gear(vc, ms.last().pose(), .6f, .1f, 12, STEEL);
            ms.popPose();
        }

        // Fase 3: telescopio que barre el cielo
        if (phase >= 3) {
            ms.pushPose();
            ms.translate(0, CENTER, 0);
            ms.mulPose(Axis.YP.rotationDegrees(t * 6));
            ms.mulPose(Axis.XP.rotationDegrees(-35));
            box(vc, ms.last().pose(), -.18f, 0, -.18f, .18f, 2.6f, .18f, BRASS_DARK);
            box(vc, ms.last().pose(), -.24f, 2.4f, -.24f, .24f, 2.8f, .24f, BRASS);
            box(vc, ms.last().pose(), -.16f, 2.81f, -.16f, .16f, 2.83f, .16f, LENS);
            ms.popPose();
        }

        // Fase 4: haz de luz
        if (phase >= 4) {
            int alpha = 0x60 + (int) (0x20 * Mth.sin(t * 2));
            int beam = (alpha << 24) | 0xBFF4FF;
            box(vc, ms.last().pose(), -.3f, CENTER, -.3f, .3f, 320, .3f, beam);
        }
        ms.popPose();
    }

    /** Anillo plano en el plano XZ, de radio exterior {@code r}. */
    private static void ring(VertexConsumer vc, Matrix4f pose, float r, float thickness, float height, int color) {
        int n = 40;
        float in = r - thickness, h = height / 2;
        int top = shade(color, 1f), side = shade(color, .82f), inner = shade(color, .6f), bottom = shade(color, .5f);
        for (int i = 0; i < n; i++) {
            float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            quad(vc, pose, r * c0, -h, r * s0, r * c1, -h, r * s1, r * c1, h, r * s1, r * c0, h, r * s0, side);
            quad(vc, pose, in * c0, -h, in * s0, in * c1, -h, in * s1, in * c1, h, in * s1, in * c0, h, in * s0, inner);
            quad(vc, pose, in * c0, h, in * s0, in * c1, h, in * s1, r * c1, h, r * s1, r * c0, h, r * s0, top);
            quad(vc, pose, in * c0, -h, in * s0, in * c1, -h, in * s1, r * c1, -h, r * s1, r * c0, -h, r * s0, bottom);
        }
    }

    /** Engranaje plano en el plano XZ con {@code teeth} dientes. */
    private static void gear(VertexConsumer vc, Matrix4f pose, float r, float height, int teeth, int color) {
        ring(vc, pose, r, r * .35f, height, color);
        ring(vc, pose, r * .25f, r * .25f, height * 1.4f, shade(color, .8f));
        float h = height / 2, depth = r * .18f, half = Mth.PI / teeth * .5f;
        int top = shade(color, 1f), side = shade(color, .8f);
        for (int i = 0; i < teeth; i++) {
            float a = Mth.TWO_PI * i / teeth;
            float c0 = Mth.cos(a - half), s0 = Mth.sin(a - half), c1 = Mth.cos(a + half), s1 = Mth.sin(a + half);
            float ro = r + depth;
            quad(vc, pose, r * c0, h, r * s0, r * c1, h, r * s1, ro * c1, h, ro * s1, ro * c0, h, ro * s0, top);
            quad(vc, pose, r * c0, -h, r * s0, r * c1, -h, r * s1, ro * c1, -h, ro * s1, ro * c0, -h, ro * s0, top);
            quad(vc, pose, ro * c0, -h, ro * s0, ro * c1, -h, ro * s1, ro * c1, h, ro * s1, ro * c0, h, ro * s0, side);
            quad(vc, pose, r * c0, -h, r * s0, ro * c0, -h, ro * s0, ro * c0, h, ro * s0, r * c0, h, r * s0, side);
            quad(vc, pose, r * c1, -h, r * s1, ro * c1, -h, ro * s1, ro * c1, h, ro * s1, r * c1, h, r * s1, side);
        }
        // Radios
        for (int i = 0; i < 4; i++) {
            float a = Mth.HALF_PI * i, c = Mth.cos(a), s = Mth.sin(a), w = r * .08f;
            float px = -s * w, pz = c * w, ri = r * .25f, ro = r * .66f;
            quad(vc, pose, ri * c + px, h * .6f, ri * s + pz, ri * c - px, h * .6f, ri * s - pz,
                    ro * c - px, h * .6f, ro * s - pz, ro * c + px, h * .6f, ro * s + pz, shade(color, .9f));
        }
    }

    private static void box(VertexConsumer vc, Matrix4f pose, float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        int top = shade(color, 1f), x = shade(color, .8f), z = shade(color, .7f), bottom = shade(color, .5f);
        quad(vc, pose, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, top);
        quad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, bottom);
        quad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, z);
        quad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, z);
        quad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, x);
        quad(vc, pose, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, x);
    }

    /** Cuadrilátero visible por las dos caras. */
    private static void quad(VertexConsumer vc, Matrix4f pose, float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3, int color) {
        int light = LightTexture.FULL_BRIGHT;
        vc.addVertex(pose, x0, y0, z0).setColor(color).setLight(light);
        vc.addVertex(pose, x1, y1, z1).setColor(color).setLight(light);
        vc.addVertex(pose, x2, y2, z2).setColor(color).setLight(light);
        vc.addVertex(pose, x3, y3, z3).setColor(color).setLight(light);
        vc.addVertex(pose, x3, y3, z3).setColor(color).setLight(light);
        vc.addVertex(pose, x2, y2, z2).setColor(color).setLight(light);
        vc.addVertex(pose, x1, y1, z1).setColor(color).setLight(light);
        vc.addVertex(pose, x0, y0, z0).setColor(color).setLight(light);
    }

    private static int shade(int argb, float factor) {
        int a = argb >>> 24, r = (int) (((argb >> 16) & 0xFF) * factor), g = (int) (((argb >> 8) & 0xFF) * factor),
                b = (int) ((argb & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    public boolean shouldRenderOffScreen(AstrolabeTerminalBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
