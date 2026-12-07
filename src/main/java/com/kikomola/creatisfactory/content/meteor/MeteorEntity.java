package com.kikomola.creatisfactory.content.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Roca en llamas que cae en línea recta y al tocar suelo abre un cráter. */
public class MeteorEntity extends Entity {
    private static final int MAX_LIFE = 400;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        setPos(position().add(motion));
        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                double f = random.nextDouble();
                level().addParticle(i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE,
                        getX() - motion.x * f + random.nextGaussian() * .4, getY() - motion.y * f + random.nextGaussian() * .4,
                        getZ() - motion.z * f + random.nextGaussian() * .4, 0, 0, 0);
            }
            return;
        }
        BlockPos pos = blockPosition();
        BlockState state = level().getBlockState(pos);
        boolean hit = !state.isAir() && (state.blocksMotion() || !state.getFluidState().isEmpty());
        if (hit || getY() < level().getMinBuildHeight()) {
            if (hit && level() instanceof ServerLevel server)
                Meteors.impact(server, pos);
            discard();
        } else if (tickCount > MAX_LIFE) {
            discard();
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public boolean isOnFire() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setDeltaMovement(tag.getDouble("MX"), tag.getDouble("MY"), tag.getDouble("MZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        Vec3 m = getDeltaMovement();
        tag.putDouble("MX", m.x);
        tag.putDouble("MY", m.y);
        tag.putDouble("MZ", m.z);
    }
}
