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


        // Monitorización (hito 3)
        r.addRawLang("block.creatisfactory.fluid_meter.tooltip.summary",
                "A straight _pipe_ section that measures how much _fluid per minute_ flows through it.");
        r.addRawLang("block.creatisfactory.fluid_meter.tooltip.condition1",
                "With a frequency");
        r.addRawLang("block.creatisfactory.fluid_meter.tooltip.behaviour1",
                "Sends its reading to _Control Displays_ and _Engineer's Tablets_ on the same frequency.");
        r.addRawLang("block.creatisfactory.network_monitor.tooltip.summary",
                "Sits on a _shaft_ and reads the whole _kinetic network_: capacity, usage and the biggest consumers.");
        r.addRawLang("block.creatisfactory.network_monitor.tooltip.condition1",
                "When the network is overstressed");
        r.addRawLang("block.creatisfactory.network_monitor.tooltip.behaviour1",
                "Raises an _alert_ on its frequency.");
        r.addRawLang("block.creatisfactory.storage_sensor.tooltip.summary",
                "Attach it to a _vault_, _tank_, chest or _Stock Keeper_ to read how much it holds.");
        r.addRawLang("block.creatisfactory.storage_sensor.tooltip.condition1",
                "Below its threshold or when full");
        r.addRawLang("block.creatisfactory.storage_sensor.tooltip.behaviour1",
                "Emits _redstone_ and raises an _alert_ on its frequency. The _filter_ slot counts only one item.");
        r.addRawLang("block.creatisfactory.control_display.tooltip.summary",
                "Wall panels that join into a big screen showing every _sensor_ on their frequencies, with _10 minutes of history_.");
        r.addRawLang("block.creatisfactory.control_display.tooltip.condition1",
                "When a sensor raises an alert");
        r.addRawLang("block.creatisfactory.control_display.tooltip.behaviour1",
                "Marks it in _red_ and emits a _redstone_ signal.");
        r.addRawLang("item.creatisfactory.engineers_tablet.tooltip.summary",
                "Shows the _sensors_ of a frequency wherever you are.");
        r.addRawLang("item.creatisfactory.engineers_tablet.tooltip.condition1",
                "R-click on a sensor or display");
        r.addRawLang("item.creatisfactory.engineers_tablet.tooltip.behaviour1",
                "Copies its _frequency_. R-click in the air to open the readings.");
        r.addRawLang("creatisfactory.fluid_meter.goggles.flow",
                "Flow: %s mB/min");
        r.addRawLang("creatisfactory.sensor.alert.stopped",
                "Alert: the flow has stopped");
        r.addRawLang("creatisfactory.sensor.alert.overstressed",
                "Alert: the network is overstressed");
        r.addRawLang("creatisfactory.sensor.alert.full",
                "Alert: storage is full");
        r.addRawLang("creatisfactory.sensor.alert.low",
                "Alert: below the threshold");
        r.addRawLang("creatisfactory.network_monitor.label",
                "Kinetic network");
        r.addRawLang("creatisfactory.network_monitor.usage",
                "Stress: %s / %s SU (%s)");
        r.addRawLang("creatisfactory.network_monitor.stored",
                "Stored: %s / %s SU·s");
        r.addRawLang("creatisfactory.network_monitor.top",
                "Biggest consumers:");
        r.addRawLang("creatisfactory.storage_sensor.threshold",
                "Alert below (% full)");
        r.addRawLang("creatisfactory.storage_sensor.no_target",
                "Nothing to read behind it");
        r.addRawLang("creatisfactory.control_display.empty",
                "No sensors on its frequencies");
        r.addRawLang("creatisfactory.control_display.title",
                "%s sensors");
        r.addRawLang("creatisfactory.tablet.linked",
                "Tablet linked to this frequency");
        r.addRawLang("creatisfactory.tablet.unlinked",
                "R-click a sensor to link it");
        r.addRawLang("creatisfactory.tablet.frequency",
                "Frequency: %s + %s");
        r.addRawLang("creatisfactory.tablet.loading",
                "Reading sensors...");
        r.addRawLang("creatisfactory.tablet.empty",
                "No loaded sensors on this frequency. R-click a sensor to link the tablet to its frequency.");
        r.addRawLang("creatisfactory.display_source.sensor",
                "Sensor Reading");

        // Energía (hito 4)
        r.addRawLang("block.creatisfactory.flywheel.tooltip.summary",
                "A small, fast _energy buffer_. Stores spare _stress_ while the network has it and gives it back in peaks or when the source stops.");
        r.addRawLang("block.creatisfactory.flywheel.tooltip.condition1",
                "When powered by redstone");
        r.addRawLang("block.creatisfactory.flywheel.tooltip.behaviour1",
                "Stops charging and discharging.");
        r.addRawLang("block.creatisfactory.spring_battery.tooltip.summary",
                "A big, slow _energy buffer_. _Stack_ up to 8 to multiply its capacity; the needle shows the charge.");
        r.addRawLang("block.creatisfactory.spring_battery.tooltip.condition1",
                "When the wind stops");
        r.addRawLang("block.creatisfactory.spring_battery.tooltip.behaviour1",
                "Keeps the network turning at its last speed until it runs out.");
        r.addRawLang("block.creatisfactory.priority_clutch.tooltip.summary",
                "Cuts off its _branch_ when the network is _overstressed_, so the rest keeps working.");
        r.addRawLang("block.creatisfactory.priority_clutch.tooltip.condition1",
                "When there is spare stress again");
        r.addRawLang("block.creatisfactory.priority_clutch.tooltip.behaviour1",
                "Reconnects the branch on its own.");
        r.addRawLang("creatisfactory.buffer.stored",
                "Stored: %s / %s SU·s (%s)");
        r.addRawLang("creatisfactory.buffer.charging",
                "Charging: %s SU");
        r.addRawLang("creatisfactory.buffer.discharging",
                "Discharging: %s SU");
        r.addRawLang("creatisfactory.buffer.idle",
                "Idle");
        r.addRawLang("creatisfactory.priority_clutch.connected",
                "Branch connected");
        r.addRawLang("creatisfactory.priority_clutch.disconnected",
                "Branch cut off: network overstressed");
        r.addRawLang("creatisfactory.priority_clutch.branch",
                "Branch needs %s SU to reconnect");

        // @lang-end
    }

    private CSLang() {
    }
}
