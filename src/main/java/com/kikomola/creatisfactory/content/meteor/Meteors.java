package com.kikomola.creatisfactory.content.meteor;

import com.kikomola.creatisfactory.CSConfig;
import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.progress.ProgressData;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.kikomola.creatisfactory.registry.CSEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Lluvia de meteoritos: empieza con la fase 3 (Óptica) del Astrolabio. Cada cierto tiempo se elige un punto cerca
 * de un jugador del Overworld, se avisa, el Detector de meteoritos lo marca y al final cae un meteorito que deja
 * un cráter con fragmentos de hierro meteórico.
 */
@EventBusSubscriber(modid = Creatisfactory.ID)
public final class Meteors {
    public static final int REQUIRED_PHASE = 3;
    /** Espera hasta el primer meteorito tras construir la fase 3. */
    public static final int FIRST_DELAY = 6000;
    /** Ticks que tarda en caer desde que aparece. */
    public static final int FALL_TICKS = 100;
    public static final int CRATER_RADIUS = 4;

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.overworld().getGameTime() % 20 == 0)
            tick(server);
    }

    public static boolean isActive(MinecraftServer server) {
        boolean enabled;
        try {
            enabled = CSConfig.METEORS_ENABLED.get();
        } catch (IllegalStateException e) {
            enabled = true;
        }
        return enabled && ProgressData.get(server).phase() >= REQUIRED_PHASE;
    }

    private static int warningTicks() {
        try {
            return CSConfig.METEOR_WARNING.get();
        } catch (IllegalStateException e) {
            return 2400;
        }
    }

    private static int interval(RandomSource random) {
        int base;
        try {
            base = CSConfig.METEOR_INTERVAL.get();
        } catch (IllegalStateException e) {
            base = 24000;
        }
        return (int) (base * (0.75 + random.nextDouble() * 0.5));
    }

    /** Ticks que faltan para el impacto, o -1 si no hay ninguno anunciado. */
    public static long ticksUntilImpact(MinecraftServer server) {
        MeteorData data = MeteorData.get(server);
        if (data.target == null)
            return -1;
        return Math.max(0, data.nextImpact - server.overworld().getGameTime());
    }

    public static void tick(MinecraftServer server) {
        if (!isActive(server))
            return;
        ServerLevel level = server.overworld();
        MeteorData data = MeteorData.get(server);
        long now = level.getGameTime();

        if (data.nextImpact < 0) {
            data.nextImpact = now + FIRST_DELAY;
            data.setDirty();
            return;
        }
        if (data.target == null) {
            if (now < data.nextImpact - warningTicks())
                return;
            BlockPos target = pickTarget(level);
            if (target == null) {
                data.nextImpact = now + warningTicks() + 1200;
                data.setDirty();
                return;
            }
            data.target = target;
            data.nextImpact = Math.max(data.nextImpact, now + 200);
            data.launched = false;
            data.setDirty();
            level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("creatisfactory.meteor.warning")
                    .withStyle(ChatFormatting.GOLD), false);
            return;
        }
        // Marca: columna de partículas sobre el punto de impacto
        BlockPos t = data.target;
        for (int y = 0; y < 40; y += 2)
            level.sendParticles(ParticleTypes.END_ROD, t.getX() + .5, t.getY() + 1 + y, t.getZ() + .5, 1, .05, .3, .05, 0);

        if (!data.launched && now >= data.nextImpact - FALL_TICKS) {
            if (level.isLoaded(t)) {
                launch(level, t);
            } else {
                // Nadie cerca: el meteorito cae sin cargar el chunk, así que se da por perdido
                Creatisfactory.LOGGER.info("Meteorito en {} sin cargar: se pierde", t);
            }
            data.launched = true;
            data.setDirty();
        }
        if (data.launched && now >= data.nextImpact + 200) {
            data.target = null;
            data.launched = false;
            data.fallen++;
            data.nextImpact = now + interval(level.random);
            data.setDirty();
        }
    }

    /** Punto de superficie a 48-128 bloques de un jugador al azar del Overworld. */
    @Nullable
    static BlockPos pickTarget(ServerLevel level) {
        List<ServerPlayer> players = level.players().stream().filter(p -> !p.isSpectator()).toList();
        if (players.isEmpty())
            return null;
        ServerPlayer player = players.get(level.random.nextInt(players.size()));
        double angle = level.random.nextDouble() * Mth.TWO_PI;
        double distance = 48 + level.random.nextDouble() * 80;
        int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
        if (!level.isLoaded(new BlockPos(x, level.getSeaLevel(), z)))
            return null;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y - 1, z);
        if (!level.getFluidState(pos.above()).isEmpty() || !level.getFluidState(pos).isEmpty())
            return null;
        return pos;
    }

    /** Lanza un meteorito que cae sobre {@code target} en {@link #FALL_TICKS} ticks. */
    public static MeteorEntity launch(ServerLevel level, BlockPos target) {
        Vec3 end = Vec3.atCenterOf(target);
        double angle = level.random.nextDouble() * Mth.TWO_PI;
        Vec3 start = end.add(Math.cos(angle) * 70, Math.min(140, level.getMaxBuildHeight() - 4 - end.y), Math.sin(angle) * 70);
        MeteorEntity meteor = new MeteorEntity(CSEntities.METEOR.get(), level);
        meteor.setPos(start);
        meteor.setDeltaMovement(end.subtract(start).scale(1.0 / FALL_TICKS));
        level.addFreshEntity(meteor);
        level.playSound(null, target, SoundEvents.FIRECHARGE_USE, SoundSource.AMBIENT, 8, .5f);
        return meteor;
    }

    private static boolean canBreak(Level level, BlockPos pos, BlockState state) {
        return !state.isAir() && state.getDestroySpeed(level, pos) >= 0 && level.getBlockEntity(pos) == null;
    }

    /** Explosión y cráter. Devuelve cuántos fragmentos ha dejado. */
    public static int impact(ServerLevel level, BlockPos center) {
        level.explode(null, center.getX() + .5, center.getY() + 1, center.getZ() + .5, 3, false, Level.ExplosionInteraction.NONE);
        level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 6, .6f);
        RandomSource random = level.random;
        int r = CRATER_RADIUS;
        BlockPos c = center.above();
        // Hueco esférico achatado
        for (int dx = -r; dx <= r; dx++)
            for (int dy = -r; dy <= r; dy++)
                for (int dz = -r; dz <= r; dz++) {
                    double d = Math.sqrt(dx * dx + dy * dy * 2.2 + dz * dz);
                    if (d > r - random.nextDouble() * .6)
                        continue;
                    BlockPos p = c.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(p);
                    if (canBreak(level, p, state) || !state.getFluidState().isEmpty())
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
        // Fondo del cráter: fragmentos en el centro, roca quemada alrededor y algo de fuego
        int fragments = 0;
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > r + .5)
                    continue;
                BlockPos p = c.offset(dx, 0, dz);
                int steps = 0;
                while (level.getBlockState(p).isAir() && steps++ < r + 3)
                    p = p.below();
                BlockState floor = level.getBlockState(p);
                if (floor.isAir() || !canBreak(level, p, floor))
                    continue;
                BlockState place;
                if (d <= 1.5 || (d <= 2.5 && random.nextFloat() < .5f)) {
                    place = CSBlocks.METEORITE_FRAGMENT.getDefaultState();
                    fragments++;
                } else {
                    float roll = random.nextFloat();
                    place = roll < .55f ? Blocks.BLACKSTONE.defaultBlockState()
                            : roll < .8f ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.BASALT.defaultBlockState();
                }
                level.setBlock(p, place, 3);
                if (d > 1.5 && random.nextFloat() < .15f && level.getBlockState(p.above()).isAir())
                    level.setBlock(p.above(), Blocks.FIRE.defaultBlockState(), 3);
            }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, c.getX() + .5, c.getY() + 1, c.getZ() + .5, 60, 2, 1, 2, .05);
        level.sendParticles(ParticleTypes.LAVA, c.getX() + .5, c.getY(), c.getZ() + .5, 30, 1.5, .5, 1.5, 0);
        return fragments;
    }

    private Meteors() {
    }
}
