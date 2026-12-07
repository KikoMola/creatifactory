package com.kikomola.creatisfactory.registry;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.tablet.EngineersTabletItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.world.item.Item;

public final class CSItems {
    /** Paso intermedio: pepita de hierro prensada, antes de lijarla. */
    public static final ItemEntry<Item> UNPOLISHED_BALL_BEARING = Creatisfactory.REGISTRATE
            .item("unpolished_ball_bearing", Item::new)
            .lang("Unpolished Ball Bearing")
            .register();

    public static final ItemEntry<Item> BALL_BEARING = Creatisfactory.REGISTRATE
            .item("ball_bearing", Item::new)
            .lang("Ball Bearing")
            .register();

    public static final ItemEntry<EngineersTabletItem> ENGINEERS_TABLET = Creatisfactory.REGISTRATE
            .item("engineers_tablet", EngineersTabletItem::new)
            .properties(p -> p.stacksTo(1))
            .lang("Engineer's Tablet")
            .register();

    public static void register() {
    }

    private CSItems() {
    }
}
