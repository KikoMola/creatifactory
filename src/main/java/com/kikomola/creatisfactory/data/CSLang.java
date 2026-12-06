package com.kikomola.creatisfactory.data;

import com.kikomola.creatisfactory.Creatisfactory;
import com.simibubi.create.foundation.data.CreateRegistrate;

/** Textos en_us que no salen de un builder de Registrate (tooltips, interfaz, gafas...). */
public final class CSLang {
    public static void register() {
        CreateRegistrate r = Creatisfactory.REGISTRATE;

        r.addRawLang("item.creatisfactory.unpolished_ball_bearing.tooltip.summary",
                "A pressed iron nugget. _Sand_ it to get a _Ball Bearing_.");
        r.addRawLang("item.creatisfactory.ball_bearing.tooltip.summary",
                "Basic part of _sensors_ and the Astrolabe. Made by _pressing_ an iron nugget and _sanding_ the result.");

        r.addRawLang("block.creatisfactory.belt_counter.tooltip.summary",
                "Sits on a _belt_ like a tunnel and measures how many _items per minute_ pass through it.");
        r.addRawLang("block.creatisfactory.belt_counter.tooltip.condition1", "With items on the belt");
        r.addRawLang("block.creatisfactory.belt_counter.tooltip.behaviour1",
                "Shows the flow on its screens and through _Engineer's Goggles_, and emits a _redstone_ signal proportional to it.");
        r.addRawLang("block.creatisfactory.belt_counter.tooltip.condition2", "With a Display Link");
        r.addRawLang("block.creatisfactory.belt_counter.tooltip.behaviour2",
                "Sends the flow to displays and _Display Boards_.");

        r.addRawLang("creatisfactory.belt_counter.max_rate", "Flow for full signal (items/min)");
        r.addRawLang("creatisfactory.belt_counter.max_rate.fine", "Up to 100");
        r.addRawLang("creatisfactory.belt_counter.max_rate.coarse", "Up to 1000");
        r.addRawLang("creatisfactory.belt_counter.goggles.title", "Belt Counter:");
        r.addRawLang("creatisfactory.belt_counter.goggles.total", "Flow: %s items/min");
        r.addRawLang("creatisfactory.belt_counter.goggles.empty", "Nothing is passing");
        r.addRawLang("creatisfactory.belt_counter.goggles.signal", "Redstone %s/15 (full at %s/min)");
        r.addRawLang("creatisfactory.display_source.belt_counter", "Belt Flow");
    }

    private CSLang() {
    }
}
