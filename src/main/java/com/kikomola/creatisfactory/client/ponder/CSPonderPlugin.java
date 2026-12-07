package com.kikomola.creatisfactory.client.ponder;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Registra las escenas de Ponder del mod. Las escenas se definen en {@link CSPonderScenes}. */
public class CSPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return Creatisfactory.ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.addStoryBoard(CSBlocks.BELT_COUNTER, "belt_counter", CSPonderScenes::beltCounter);
        h.addStoryBoard(CSBlocks.MILESTONE_TABLE, "milestone_table", CSPonderScenes::milestoneTable);
    }
}
