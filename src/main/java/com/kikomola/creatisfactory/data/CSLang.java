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

        // Cilindros de memoria (hito 5)
        r.addRawLang("item.creatisfactory.memory_cylinder.tooltip.summary",
                "An old engineer's notes punched into brass. Found in _abandoned workshops_ and _fallen probe balloons_.");
        r.addRawLang("item.creatisfactory.memory_cylinder.tooltip.condition1",
                "In a Cylinder Analyzer");
        r.addRawLang("item.creatisfactory.memory_cylinder.tooltip.behaviour1",
                "Reveals _three upgrades_ to choose from.");
        r.addRawLang("block.creatisfactory.cylinder_analyzer.tooltip.summary",
                "Deciphers _Memory Cylinders_ using _rotational force_ from a shaft below. Pauses without enough stress.");
        r.addRawLang("block.creatisfactory.cylinder_analyzer.tooltip.condition1",
                "When the analysis finishes");
        r.addRawLang("block.creatisfactory.cylinder_analyzer.tooltip.behaviour1",
                "R-click to _choose one upgrade_ for the whole world.");
        r.addRawLang("block.creatisfactory.centrifugal_governor.tooltip.summary",
                "Overclock: the side _away from the source_ spins _twice as fast_, at the cost of extra _stress_.");
        r.addRawLang("creatisfactory.analyzer.choose",
                "Choose an upgrade");
        r.addRawLang("creatisfactory.analyzer.ready",
                "Analysis complete: R-click to choose");
        r.addRawLang("creatisfactory.analyzer.empty",
                "Insert a Memory Cylinder");
        r.addRawLang("creatisfactory.analyzer.paused",
                "Paused: needs rotation");
        r.addRawLang("creatisfactory.analyzer.progress",
                "Analysing: %s");
        r.addRawLang("creatisfactory.analyzer.taken",
                "Someone already chose that upgrade");
        r.addRawLang("creatisfactory.upgrade.unlocked",
                "New upgrade: %s");
        r.addRawLang("creatisfactory.upgrade.type.recipe",
                "Alternative recipe");
        r.addRawLang("creatisfactory.upgrade.type.modifier",
                "Machine upgrade");
        r.addRawLang("creatisfactory.upgrade.type.item",
                "Supplies");
        r.addRawLang("creatisfactory.upgrade.alt_ball_bearing",
                "Grinder's Shortcut");
        r.addRawLang("creatisfactory.upgrade.alt_ball_bearing.desc",
                "Craft 6 Ball Bearings from an iron ingot and sandpaper.");
        r.addRawLang("creatisfactory.upgrade.alt_steel",
                "Cementation");
        r.addRawLang("creatisfactory.upgrade.alt_steel.desc",
                "Craft 4 Steel Ingots from 4 iron ingots and a block of coal.");
        r.addRawLang("creatisfactory.upgrade.alt_tempered_spring",
                "Quench Bath");
        r.addRawLang("creatisfactory.upgrade.alt_tempered_spring.desc",
                "Craft 2 Tempered Springs from 2 steel ingots and a water bucket.");
        r.addRawLang("creatisfactory.upgrade.alt_precision_gear",
                "Hobbing Notes");
        r.addRawLang("creatisfactory.upgrade.alt_precision_gear.desc",
                "Craft a Precision Gear from 2 steel ingots, a cogwheel and a ball bearing.");
        r.addRawLang("creatisfactory.upgrade.reinforced_springs",
                "Reinforced Springs");
        r.addRawLang("creatisfactory.upgrade.reinforced_springs.desc",
                "Flywheels and Spring Batteries store 25% more energy.");
        r.addRawLang("creatisfactory.upgrade.fast_reader",
                "Fast Reader");
        r.addRawLang("creatisfactory.upgrade.fast_reader.desc",
                "Cylinder Analyzers work 50% faster.");
        r.addRawLang("creatisfactory.upgrade.workshop_cache",
                "Workshop Cache");
        r.addRawLang("creatisfactory.upgrade.workshop_cache.desc",
                "16 brass ingots and 16 ball bearings, straight to your inventory.");
        r.addRawLang("creatisfactory.upgrade.engineers_stash",
                "Engineer's Stash");
        r.addRawLang("creatisfactory.upgrade.engineers_stash.desc",
                "8 precision mechanisms and 8 electron tubes, straight to your inventory.");

        // Astrolabio (hito 6)
        r.addRawLang("block.creatisfactory.astrolabe_terminal.tooltip.summary",
                "The heart of the _Great Astrolabe_. Deliver each _phase_ here by hand, belt, funnel or Create _packages_; the Astrolabe grows above it.");
        r.addRawLang("block.creatisfactory.astrolabe_terminal.tooltip.condition1",
                "R-click with an empty hand");
        r.addRawLang("block.creatisfactory.astrolabe_terminal.tooltip.behaviour1",
                "Lists what the next phase still needs.");
        r.addRawLang("block.creatisfactory.card_punch.tooltip.summary",
                "Punches _paper_ into _Punched Cards_ using rotation from a shaft below.");
        r.addRawLang("item.creatisfactory.main_lens.tooltip.summary",
                "The lens of the Astrolabe's _telescope_. Needed for the _Optics_ phase.");
        r.addRawLang("creatisfactory.card_punch.status",
                "Paper: %s · Cards: %s");
        r.addRawLang("creatisfactory.astrolabe.built",
                "Phases built: %s");
        r.addRawLang("creatisfactory.astrolabe.phase_title",
                "Phase %s: %s");
        r.addRawLang("creatisfactory.astrolabe.needs_tier",
                "Available when you reach tier %s");
        r.addRawLang("creatisfactory.astrolabe.complete",
                "The Great Astrolabe is complete");
        r.addRawLang("creatisfactory.astrolabe.phase_completed",
                "The Great Astrolabe grows! Phase %s complete: %s");
        r.addRawLang("creatisfactory.astrolabe.phase.1",
                "Foundations");
        r.addRawLang("creatisfactory.astrolabe.phase.1.desc",
                "Armillary rings on a solid base. Opens tiers 3 and 4.");
        r.addRawLang("creatisfactory.astrolabe.phase.2",
                "Mechanism");
        r.addRawLang("creatisfactory.astrolabe.phase.2.desc",
                "Astronomical gears that move the rings. Opens tiers 5 and 6.");
        r.addRawLang("creatisfactory.astrolabe.phase.3",
                "Optics");
        r.addRawLang("creatisfactory.astrolabe.phase.3.desc",
                "A telescope that watches the sky. Starts the meteor showers and opens tier 7.");
        r.addRawLang("creatisfactory.astrolabe.phase.4",
                "Ignition");
        r.addRawLang("creatisfactory.astrolabe.phase.4.desc",
                "Light the Celestial Core and finish the Great Astrolabe.");

        // Meteoritos y final (hito 7)
        r.addRawLang("block.creatisfactory.meteorite_fragment.tooltip.summary",
                "Left behind by a _meteor_. Mine it with an _iron pickaxe_ or better for _Meteoric Iron_.");
        r.addRawLang("block.creatisfactory.meteor_detector.tooltip.summary",
                "Watches the sky once the Astrolabe has its _telescope_. Shows the _countdown_ and _distance_ to the next impact.");
        r.addRawLang("block.creatisfactory.meteor_detector.tooltip.condition1",
                "While a meteor is incoming");
        r.addRawLang("block.creatisfactory.meteor_detector.tooltip.behaviour1",
                "Emits _redstone_. R-click it for the exact coordinates.");
        r.addRawLang("item.creatisfactory.celestial_core.tooltip.summary",
                "The heart of a star, forged by hand. Deliver it to the _Astrolabe Terminal_ to light the Great Astrolabe.");
        r.addRawLang("entity.creatisfactory.meteor",
                "Meteor");
        r.addRawLang("creatisfactory.meteor.warning",
                "The Astrolabe's telescope has spotted a meteor heading this way!");
        r.addRawLang("creatisfactory.meteor_detector.inactive",
                "The sky is quiet. Meteors start after the Optics phase.");
        r.addRawLang("creatisfactory.meteor_detector.quiet",
                "No meteor in sight right now.");
        r.addRawLang("creatisfactory.meteor_detector.incoming",
                "Meteor incoming at %s %s %s (%s m away) in %s");
        r.addRawLang("creatisfactory.ending.title",
                "The Great Astrolabe");
        r.addRawLang("creatisfactory.ending.subtitle",
                "The core is lit. The sky answers.");
        r.addRawLang("creatisfactory.ending.creative",
                "Creative-tier recipes unlocked: creative motor, tank and crate.");
        r.addRawLang("creatisfactory.credits.0",
                "Create: Creatisfactory");
        r.addRawLang("creatisfactory.credits.1",
                "The factory hummed for the last time before dawn.");
        r.addRawLang("creatisfactory.credits.2",
                "Belts counted, springs wound, cylinders remembered.");
        r.addRawLang("creatisfactory.credits.3",
                "And at the top of it all, the Great Astrolabe turned its rings towards the sky.");
        r.addRawLang("creatisfactory.credits.4",
                "— Design and code —");
        r.addRawLang("creatisfactory.credits.5",
                "Kiko");
        r.addRawLang("creatisfactory.credits.6",
                "— Built on —");
        r.addRawLang("creatisfactory.credits.7",
                "Create, by the Creators of Create");
        r.addRawLang("creatisfactory.credits.8",
                "NeoForge and Registrate");
        r.addRawLang("creatisfactory.credits.9",
                "— Thanks to —");
        r.addRawLang("creatisfactory.credits.10",
                "Everyone who ever built a factory just to watch it run.");
        r.addRawLang("creatisfactory.credits.11",
                "The world is still yours. Keep building.");
        r.addRawLang("creatisfactory.credits.12",
                "");
        r.addRawLang("creatisfactory.credits.13",
                "Thank you for playing.");

        // Ponder (hito 8)


        // Logística de cintas
        r.addRawLang("block.creatisfactory.proportional_splitter.tooltip.summary",
                "Splits what enters from the _back_ between its _left_, _front_ and _right_ in an exact ratio, one item at a time.");
        r.addRawLang("block.creatisfactory.proportional_splitter.tooltip.condition1",
                "Weights on top");
        r.addRawLang("block.creatisfactory.proportional_splitter.tooltip.behaviour1",
                "Each output gets its share: 1:2:3 sends exactly 1, 2 and 3 of every 6 items. _0_ turns an output off.");
        r.addRawLang("block.creatisfactory.proportional_splitter.tooltip.condition2",
                "When an output is missing or jammed");
        r.addRawLang("block.creatisfactory.proportional_splitter.tooltip.behaviour2",
                "It's skipped, and the others keep their ratio.");
        r.addRawLang("block.creatisfactory.priority_merger.tooltip.summary",
                "Joins up to three lines. What enters from the _back_ always goes first; the _sides_ only get through when the back has nothing waiting.");
        r.addRawLang("block.creatisfactory.priority_merger.tooltip.condition1",
                "When the output is the bottleneck");
        r.addRawLang("block.creatisfactory.priority_merger.tooltip.behaviour1",
                "The main input takes all the room it needs, and the side inputs fill the rest.");
        r.addRawLang("creatisfactory.splitter.left",
                "Left");
        r.addRawLang("creatisfactory.splitter.front",
                "Front");
        r.addRawLang("creatisfactory.splitter.right",
                "Right");
        r.addRawLang("creatisfactory.splitter.weight.left",
                "Left output weight");
        r.addRawLang("creatisfactory.splitter.weight.front",
                "Front output weight");
        r.addRawLang("creatisfactory.splitter.weight.right",
                "Right output weight");
        r.addRawLang("creatisfactory.merger.primary",
                "Main (back)");
        r.addRawLang("creatisfactory.merger.secondary",
                "Secondary (sides)");
        r.addRawLang("creatisfactory.merger.empty",
                "empty");
        r.addRawLang("creatisfactory.merger.sent",
                "%s items sent");

        // Engranajes del Astrolabio
        r.addRawLang("item.creatisfactory.large_steel_cogwheel.tooltip.summary",
                "A Large Cogwheel clad in _steel_. One of the three gears of the _Great Astrolabe_ (phase 2).");
        r.addRawLang("item.creatisfactory.large_brass_cogwheel.tooltip.summary",
                "A Large Cogwheel clad in _brass_ with a _gold_ axle. One of the three gears of the _Great Astrolabe_ (phase 2).");

        // @lang-end
    }

    private CSLang() {
    }
}
