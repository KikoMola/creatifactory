package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CSCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Creatisfactory.ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Creatisfactory.ID + ".main"))
                    .withTabsBefore(ResourceKeyHolder.CREATE_PALETTES)
                    .icon(CSCreativeTabs::icon)
                    .displayItems((params, output) -> {
                        for (RegistryEntry<Item, Item> entry : Creatisfactory.REGISTRATE.getAll(Registries.ITEM)) {
                            if (CreateRegistrate.isInCreativeTab(entry, CSCreativeTabs.MAIN))
                                output.accept(entry.get());
                        }
                    })
                    .build());

    static {
        Creatisfactory.REGISTRATE.setCreativeTab(MAIN);
        Creatisfactory.REGISTRATE.addRawLang("itemGroup." + Creatisfactory.ID + ".main", "Create: Creatisfactory");
    }

    private static ItemStack icon() {
        return AllBlocks.ANDESITE_TUNNEL.asStack();
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }

    private static final class ResourceKeyHolder {
        static final net.minecraft.resources.ResourceKey<CreativeModeTab> CREATE_PALETTES = net.minecraft.resources.ResourceKey.create(
                Registries.CREATIVE_MODE_TAB, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "palettes"));
    }

    private CSCreativeTabs() {
    }
}
