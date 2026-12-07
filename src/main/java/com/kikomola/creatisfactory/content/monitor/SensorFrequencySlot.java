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
 * Las dos ranuras de frecuencia de un sensor, una junto a la otra sobre una cara del bloque.
 * En caras laterales van una encima de otra; en la de arriba, a lo largo del eje que se indique.
 */
public class SensorFrequencySlot extends ValueBoxTransform.Dual {
    private final Function<BlockState, Direction> face;
    private final Function<BlockState, Direction.Axis> topAxis;
    private final float spread;
    private final float scale;

    public SensorFrequencySlot(boolean first, Function<BlockState, Direction> face,
                               Function<BlockState, Direction.Axis> topAxis, float spread, float scale) {
        super(first);
        this.face = face;
        this.topAxis = topAxis;
        this.spread = spread;
        this.scale = scale;
    }

    /** Ranuras sobre una cara fija o que depende del estado, separadas 2.5 píxeles del centro. */
    public static SensorFrequencySlot onFace(boolean first, Function<BlockState, Direction> face) {
        return new SensorFrequencySlot(first, face, s -> Direction.Axis.X, 2.75f, .4f);
    }

    @Override
    public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
        Direction side = face.apply(state);
        float offset = isFirst() ? spread : -spread;
        if (side.getAxis().isVertical()) {
            boolean alongX = topAxis.apply(state) == Direction.Axis.X;
            Vec3 location = VecHelper.voxelSpace(alongX ? 8 - offset : 8, 16.05f, alongX ? 8 : 8 - offset);
            if (side == Direction.DOWN)
                location = VecHelper.rotateCentered(location, 180, Direction.Axis.Z);
            return location;
        }
        Vec3 location = VecHelper.voxelSpace(8, 8 + offset, 16.05f);
        return VecHelper.rotateCentered(location, AngleHelper.horizontalAngle(side), Direction.Axis.Y);
    }

    @Override
    public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
        Direction side = face.apply(state);
        if (side.getAxis().isVertical()) {
            float yRot = topAxis.apply(state) == Direction.Axis.X ? 0 : 90;
            TransformStack.of(ms).rotateYDegrees(yRot).rotateXDegrees(side == Direction.UP ? 90 : 270);
            return;
        }
        TransformStack.of(ms).rotateYDegrees(AngleHelper.horizontalAngle(side) + 180);
    }

    @Override
    public float getScale() {
        return scale;
    }
}
