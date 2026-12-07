package com.kikomola.creatisfactory.content.controldisplay;

import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Pinta toda la pantalla desde el panel controlador. Cada sensor ocupa una fila: color de su tipo, nombre,
 * valor y barra; con dos bloques o más de ancho, además, la gráfica de los últimos 10 minutos.
 */
public class ControlDisplayRenderer extends SmartBlockEntityRenderer<ControlDisplayBlockEntity> {
    /** Píxeles de pantalla por bloque. */
    private static final int PX_PER_BLOCK = 64;
    private static final float PX = 1f / PX_PER_BLOCK;
    private static final int MARGIN = 3;
    private static final int HEADER = 11;
    private static final int BG = 0xFF101418;
    private static final int ROW_BG = 0xFF1A2026;
    private static final int ALERT_BG = 0xFF4A1414;
    private static final int TEXT = 0xFFDDE6EE;
    private static final int DIM = 0xFF7A8794;
    private static final int RED = 0xFFFF5A4A;
    private static final int BAR_BACK = 0xFF2C343C;

    public ControlDisplayRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(ControlDisplayBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (!be.isController())
            return;
        Direction facing = be.getBlockState().getValue(ControlDisplayBlock.FACING);
        int width = be.getWidth() * PX_PER_BLOCK;
        int height = be.getHeight() * PX_PER_BLOCK;

        ms.pushPose();
        ms.translate(.5, .5, .5);
        ms.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        ms.translate(-.5, -.5, -.5);
        ms.translate(0, be.getHeight(), ControlDisplayBlock.DEPTH / 16f + 0.001f);
        ms.scale(PX, -PX, PX);
        Matrix4f pose = ms.last().pose();
        Font font = Minecraft.getInstance().font;

        quad(buffer, pose, 1, 1, width - 2, height - 2, BG, 0);

        List<SensorReading> readings = be.getReadings();
        long alerts = readings.stream().filter(SensorReading::alert).count();
        Component title = readings.isEmpty()
                ? Component.translatable("creatisfactory.control_display.empty")
                : Component.translatable("creatisfactory.control_display.title", readings.size());
        text(font, buffer, pose, fit(font, title.getString(), width - 2 * MARGIN - 30), MARGIN + 1, MARGIN, DIM);
        if (alerts > 0) {
            String alertText = "⚠ " + alerts;
            text(font, buffer, pose, alertText, width - MARGIN - font.width(alertText), MARGIN, RED);
        }

        boolean wide = be.getWidth() >= 2;
        int rowHeight = wide ? 24 : 17;
        int top = MARGIN + HEADER;
        int rows = Math.max(0, (height - top - MARGIN) / rowHeight);
        int shown = Math.min(rows, readings.size());
        boolean overflow = readings.size() > rows && rows > 0;
        if (overflow)
            shown = rows - 1;

        for (int i = 0; i < shown; i++)
            renderRow(font, buffer, pose, readings.get(i), MARGIN, top + i * rowHeight, width - 2 * MARGIN,
                    rowHeight - 2, wide);
        if (overflow) {
            String more = "+" + (readings.size() - shown);
            text(font, buffer, pose, more, MARGIN + 2, top + shown * rowHeight + 3, DIM);
        }
        ms.popPose();
    }

    private static void renderRow(Font font, MultiBufferSource buffer, Matrix4f pose, SensorReading reading,
                                  int x, int y, int w, int h, boolean wide) {
        quad(buffer, pose, x, y, w, h, reading.alert() ? ALERT_BG : ROW_BG, 0.1f);
        quad(buffer, pose, x, y, 2, h, reading.kind().color, 0.2f);

        int infoWidth = wide ? w / 2 - 4 : w - 4;
        String value = reading.valueText();
        int valueWidth = font.width(value);
        text(font, buffer, pose, fit(font, reading.label().getString(), infoWidth - valueWidth - 6), x + 5, y + 2, TEXT);
        text(font, buffer, pose, value, x + 4 + infoWidth - valueWidth, y + 2, reading.alert() ? RED : reading.kind().color);

        float fraction = reading.fraction();
        if (fraction >= 0) {
            int barY = y + h - 5;
            quad(buffer, pose, x + 5, barY, infoWidth - 3, 3, BAR_BACK, 0.2f);
            quad(buffer, pose, x + 5, barY, (infoWidth - 3) * fraction, 3, reading.alert() ? RED : reading.kind().color, 0.3f);
        }

        if (wide)
            sparkline(buffer, pose, reading, x + w / 2 + 2, y + 2, w / 2 - 4, h - 4);
    }

    /** Barras verticales con las muestras del histórico, escaladas al máximo del sensor o del propio histórico. */
    private static void sparkline(MultiBufferSource buffer, Matrix4f pose, SensorReading reading, float x, float y,
                                  float w, float h) {
        quad(buffer, pose, x, y, w, h, BAR_BACK, 0.2f);
        List<Float> history = reading.history();
        if (history.isEmpty())
            return;
        double max = reading.max();
        for (float value : history)
            max = Math.max(max, value);
        if (max <= 0)
            return;
        float step = w / 60f;
        float start = x + w - history.size() * step;
        for (int i = 0; i < history.size(); i++) {
            float bar = (float) (h * Math.min(1, history.get(i) / max));
            if (bar <= 0)
                continue;
            quad(buffer, pose, start + i * step, y + h - bar, Math.max(step - .4f, .6f), bar, reading.kind().color, 0.3f);
        }
    }

    private static String fit(Font font, String text, int width) {
        if (width <= 0)
            return "";
        if (font.width(text) <= width)
            return text;
        return font.plainSubstrByWidth(text, width - font.width("…")) + "…";
    }

    private static void text(Font font, MultiBufferSource buffer, Matrix4f pose, String text, float x, float y, int color) {
        // El texto va por delante de las barras
        Matrix4f front = new Matrix4f(pose).translate(0, 0, 0.5f);
        font.drawInBatch(text, x, y, color, false, front, buffer, Font.DisplayMode.POLYGON_OFFSET, 0,
                LightTexture.FULL_BRIGHT);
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
    public boolean shouldRenderOffScreen(ControlDisplayBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
