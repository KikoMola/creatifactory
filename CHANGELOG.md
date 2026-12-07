# Changelog

## Unreleased

- New **Proportional Splitter** (tier 2): splits a line between three outputs in an exact ratio set with a weight per output.
- New **Priority Merger** (tier 4): joins up to three lines, always emptying the back input before the sides.
- Both accept items from belts, funnels, chutes and hoppers, and push into belts, Create machines and inventories.

## 0.7.1

- Fixed: the Belt Counter didn't show up in its Ponder scene.
- New Steel Ingot texture, based on the iron ingot but darker.
- New automated test: several energy buffers on a small network share the spare stress without ever overstressing it.

## 0.7.0

- Ponder scenes for every block: Fluid Meter, Network Monitor, Storage Sensor, Control Display, Inertia Flywheel, Spring Battery, Priority Clutch, Centrifugal Governor, Cylinder Analyzer, Card Punch, Astrolabe Terminal and Meteor Detector.
- Complete Spanish translation.
- README with an overview of the progression, the commands, the configuration options and compatibility notes.

## 0.6.0 — Meteors and the ending

- After the Optics phase, meteors fall near players: a chat warning, a particle marker at the impact point, a visible fall and a small crater with Meteorite Fragments.
- Meteorite Fragments drop 1–3 Meteoric Iron (Fortune and Silk Touch work).
- Meteor Detector: shows the countdown and distance to the next impact and emits redstone while one is incoming. Right-click it for the coordinates.
- Celestial Alloy (superheated mixing) and Celestial Core (sequenced assembly); tier 7 and phases 3–4 of the Great Astrolabe.
- Lighting the core ends the game with titles, credits and creative-tier recipes (creative motor, fluid tank and crate).
- Config: meteors on/off, interval and warning time; a global delivery multiplier; an option to stop locking blocks from tiers you haven't reached.
- `/creatisfactory meteor` drops a meteor ahead of you (op only).

## 0.5.0 — Astrolabe Terminal, phases 1–2

- Astrolabe Terminal: takes phase deliveries by hand, belt, funnel or Create packages. The Great Astrolabe above it grows with each phase.
- Phases 1 and 2 gate the step between tier groups.
- Card Punch and Punched Cards, Optical Glass, Polished Lens and Main Lens.

## 0.4.0 — Exploration and memory cylinders

- Abandoned Workshop and Fallen Probe Balloon structures, with Memory Cylinders in their loot.
- Cylinder Analyzer: uses rotation to analyse a cylinder and offers a choice of three world-wide upgrades.
- Upgrade pool in datapack JSON: alternative recipes, machine upgrades and cosmetics.
- Centrifugal Governor: doubles the speed after it, at double the stress.

## 0.3.0 — Energy

- Inertia Flywheel and Spring Battery: store spare stress and give it back when the source stops or the network is overstressed.
- Priority Clutch: cuts off its branch when the network is overstressed and reconnects when there is room.
- Steel Ingot (`c:ingots/steel`), Tempered Spring and Precision Gear.

## 0.2.0 — Monitoring

- Fluid Meter, Network Monitor and Storage Sensor.
- Control Display (multiblock with history and alerts) and Engineer's Tablet.
- Frequencies with two items, like Redstone Links, to link sensors with displays.

## 0.1.0 — Milestones and tiers

- Milestone Table and data-driven tiers 0–2 in datapack JSON.
- Blocks from tiers you haven't reached can't be placed in survival.
- Progress saved per world and synced to clients.

## 0.1.0-alpha

- Belt Counter and Ball Bearing.
