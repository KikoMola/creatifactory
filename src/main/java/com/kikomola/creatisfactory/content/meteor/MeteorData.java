package com.kikomola.creatisfactory.content.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/** Próximo meteorito del mundo: cuándo cae, dónde y si ya se ha lanzado. */
public class MeteorData extends SavedData {
    public static final String NAME = "creatisfactory_meteors";
    private static final Factory<MeteorData> FACTORY = new Factory<>(MeteorData::new, MeteorData::load);

    long nextImpact = -1;
    @Nullable
    BlockPos target;
    boolean launched;
    int fallen;

    public static MeteorData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    private static MeteorData load(CompoundTag tag, HolderLookup.Provider registries) {
        MeteorData data = new MeteorData();
        data.nextImpact = tag.getLong("NextImpact");
        data.target = NbtUtils.readBlockPos(tag, "Target").orElse(null);
        data.launched = tag.getBoolean("Launched");
        data.fallen = tag.getInt("Fallen");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("NextImpact", nextImpact);
        if (target != null)
            tag.put("Target", NbtUtils.writeBlockPos(target));
        tag.putBoolean("Launched", launched);
        tag.putInt("Fallen", fallen);
        return tag;
    }

    /** Olvida el meteorito pendiente (pruebas y comandos). */
    public void reset() {
        nextImpact = -1;
        target = null;
        launched = false;
        setDirty();
    }

    public long nextImpact() {
        return nextImpact;
    }

    @Nullable
    public BlockPos target() {
        return target;
    }

    public int fallen() {
        return fallen;
    }
}
