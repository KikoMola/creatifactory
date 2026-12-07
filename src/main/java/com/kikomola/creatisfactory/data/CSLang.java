package com.kikomola.creatisfactory.data;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.client.ponder.CSPonderPlugin;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

/** Textos en_us que no salen de un builder de Registrate (tooltips, interfaz, gafas...). */
public final class CSLang {
    public static void register() {
        CreateRegistrate r = Creatisfactory.REGISTRATE;

        // Textos de las escenas de Ponder (solo en datagen: el plugin es de cliente)
        if (DatagenModLoader.isRunningDataGen())
            r.addDataGenerator(ProviderType.LANG, prov -> {
                PonderIndex.addPlugin(new CSPonderPlugin());
                PonderIndex.getLangAccess().provideLang(Creatisfactory.ID, prov::add);
            });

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
        // Progresión y Mesa de hitos
        r.addRawLang("block.creatisfactory.milestone_table.tooltip.summary",
                "Accepts the _deliveries_ of the current tier. Completing them unlocks the _next tier_.");
        r.addRawLang("block.creatisfactory.milestone_table.tooltip.condition1",
                "When R-clicked with an item");
        r.addRawLang("block.creatisfactory.milestone_table.tooltip.behaviour1",
                "Delivers the stack if the current tier needs it. _Sneak_ to deliver every matching item in your inventory.");
        r.addRawLang("block.creatisfactory.milestone_table.tooltip.condition2",
                "With belts, funnels or hoppers");
        r.addRawLang("block.creatisfactory.milestone_table.tooltip.behaviour2",
                "Takes only what the tier still needs.");
        r.addRawLang("creatisfactory.tier.0",
                "Startup");
        r.addRawLang("creatisfactory.tier.1",
                "Mechanization");
        r.addRawLang("creatisfactory.tier.2",
                "Brass");
        r.addRawLang("creatisfactory.tier.3",
                "Precision");
        r.addRawLang("creatisfactory.tier.4",
                "Heavy Industry");
        r.addRawLang("creatisfactory.tier.5",
                "Automation");
        r.addRawLang("creatisfactory.tier.6",
                "Optics");
        r.addRawLang("creatisfactory.tier.7",
                "Celestial");
        r.addRawLang("creatisfactory.progress.tier_completed",
                "Tier completed: %s");
        r.addRawLang("creatisfactory.progress.needs_phase",
                "Requires phase %s of the Great Astrolabe");
        r.addRawLang("creatisfactory.progress.locked",
                "%s unlocks when you complete tier %s");
        r.addRawLang("creatisfactory.progress.all_done",
                "Every tier is complete!");
        r.addRawLang("creatisfactory.progress.current",
                "Tier %s (%s): %s%% delivered, Astrolabe phase %s");
        r.addRawLang("creatisfactory.milestone.tier_title",
                "Tier %s: %s");
        r.addRawLang("creatisfactory.milestone.no_tiers",
                "No tiers loaded. Check the datapacks.");
        r.addRawLang("creatisfactory.milestone.deliveries",
                "Deliveries");
        r.addRawLang("creatisfactory.milestone.unlocks",
                "Completing it unlocks");
        r.addRawLang("creatisfactory.milestone.unlocks_nothing",
                "No new blocks");
        r.addRawLang("creatisfactory.milestone.last_tier",
                "This is the last tier.");
        r.addRawLang("creatisfactory.milestone.next",
                "Next: tier %s, %s");


        // @lang-end
    }

    private CSLang() {
    }
}
