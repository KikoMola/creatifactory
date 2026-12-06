package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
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
                    // El contenido lo añade Registrate (defaultCreativeTab más abajo). Si además se rellenara
                    // aquí con displayItems, los items saldrían dos veces en la búsqueda y el juego crashea.
                    .build());

    static {
        // Registrate mete por defecto todo en la pestaña de búsqueda; se redirige a la nuestra.
        Creatisfactory.REGISTRATE.defaultCreativeTab(MAIN.getKey());
        Creatisfactory.REGISTRATE.setCreativeTab(MAIN);
        Creatisfactory.REGISTRATE.addRawLang("itemGroup." + Creatisfactory.ID + ".main", "Create: Creatisfactory");
    }

    private static ItemStack icon() {
        return CSBlocks.BELT_COUNTER.asStack();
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
