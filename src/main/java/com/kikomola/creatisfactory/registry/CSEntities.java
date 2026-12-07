package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.meteor.MeteorEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CSEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Creatisfactory.ID);

    public static final DeferredHolder<EntityType<?>, EntityType<MeteorEntity>> METEOR = ENTITIES.register("meteor",
            () -> EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                    .sized(1.5f, 1.5f)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build(Creatisfactory.ID + ":meteor"));

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    private CSEntities() {
    }
}
