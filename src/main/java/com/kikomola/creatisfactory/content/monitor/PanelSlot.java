package com.kikomola.creatisfactory.content.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * Ranura en una posición concreta (u, v en píxeles) de la cara frontal de un bloque orientable, a {@code surface}
 * píxeles del centro. Sirve para paneles con varias ranuras (frecuencia, filtro, umbral).
 * Con {@code second} distinto de {@code first} funciona como ranura doble.
 */
public class PanelSlot extends ValueBoxTransform.Dual {
    private final Function<BlockState, Direction> facing;
    private final float u, v, u2, v2, surface, scale;

    public PanelSlot(boolean first, Function<BlockState, Direction> facing, float u, float v, float u2, float v2,
                     float surface, float scale) {
        super(first);
        this.facing = facing;
        this.u = u;
        this.v = v;
        this.u2 = u2;
        this.v2 = v2;
        this.surface = surface;
        this.scale = scale;
    }

    public static PanelSlot single(Function<BlockState, Direction> facing, float u, float v, float surface, float scale) {
        return new PanelSlot(true, facing, u, v, u, v, surface, scale);
    }

    @Override
    public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        Direction side = facing.apply(state);
        float x = isFirst() ? u : u2;
        float y = isFirst() ? v : v2;
        float depth = 8 + surface + .05f;
        if (side == Direction.UP)
            return VecHelper.voxelSpace(x, depth, 16 - y);
        if (side == Direction.DOWN)
            return VecHelper.voxelSpace(x, 16 - depth, y);
        Vec3 location = VecHelper.voxelSpace(x, y, depth);
        return VecHelper.rotateCentered(location, AngleHelper.horizontalAngle(side), Direction.Axis.Y);
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
        Direction side = facing.apply(state);
        if (side.getAxis().isVertical()) {
            TransformStack.of(ms).rotateYDegrees(180).rotateXDegrees(side == Direction.UP ? 90 : 270);
            return;
        }
        TransformStack.of(ms).rotateYDegrees(AngleHelper.horizontalAngle(side) + 180);
    }

    @Override
    public float getScale() {
        return scale;
    }
}
