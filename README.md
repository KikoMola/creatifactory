# Create: Creatisfactory

[![Build](https://github.com/KikoMola/creatifactory/actions/workflows/build.yml/badge.svg)](https://github.com/KikoMola/creatifactory/actions/workflows/build.yml)

An addon for [Create](https://www.curseforge.com/minecraft/mc-mods/create) that gives your factory goals. Produce materials, deliver them to a central project (the **Great Astrolabe**), and unlock the next tier. Everything is measured in real time with sensors and a control room.

> **Status:** beta (`0.7.1`). All the planned content is in and covered by automated tests; balance, final textures and multiplayer testing are still pending. Expect changes between versions.

## How it plays

1. Build production lines with Create and deliver what each **tier** asks for at the **Milestone Table**. Every tier unlocks the next set of blocks; blocks from tiers you haven't reached can't be placed in survival.
2. Between stages, the **Great Astrolabe** needs a phase delivered at the **Astrolabe Terminal**. It grows above the terminal: armillary rings, astronomical gears, a telescope and finally a lit core.
3. Explore for **Memory Cylinders** and analyse them to pick world-wide upgrades and alternative recipes.
4. After the telescope is built, **meteors** start falling. Their fragments give **Meteoric Iron**, the base of the endgame **Celestial Core**.
5. Lighting the core ends the game: titles, credits and **creative-tier recipes** (creative motor, fluid tank and crate).

Tiers, phases and upgrades are plain datapack JSON (`data/<namespace>/creatisfactory/{tiers,phases,upgrades}`), so packs can rebalance everything without code. Every block has a Ponder scene (hold **W** over it).

## Features

### Monitoring

- **Belt Counter**: sits on a belt like a tunnel and reports items per minute, with redstone output and Display Link support.
- **Fluid Meter**: an inline pipe section that measures mB/min.
- **Network Monitor**: placed on a shaft, shows capacity, usage, stored energy and the five biggest consumers of the kinetic network.
- **Storage Sensor**: attached to chests, vaults, tanks or Stock Keepers, with a filter and an alert threshold.
- **Control Display**: a multiblock screen that lists every sensor on its frequencies, with 10 minutes of history and alerts.
- **Engineer's Tablet**: the same readings in your hand.

Sensors are linked to displays with two-item frequencies, like Redstone Links.

### Belt logistics

- **Proportional Splitter**: takes items from the back and splits them between left, front and right in an exact ratio, set with three weights on top (1:2:3 sends exactly 1, 2 and 3 of every 6). It waits for an output that is busy, like a slow belt between items or a machine still processing; an output that stays jammed for 10 seconds is skipped and the others keep their ratio.
- **Priority Merger**: joins the back and both sides into one output. The back always goes first; the sides fill whatever room is left.

### Mechanical energy

- **Inertia Flywheel**: a fast buffer that charges from spare stress and gives it back when the source stops or the network is overstressed.
- **Spring Battery**: stacks up to 8 high; slow to charge, large capacity, charge needle on the side.
- **Priority Clutch**: cuts off its branch when the network is overstressed and reconnects when there is room again.
- **Centrifugal Governor**: doubles the speed after it, at double the stress.

### Exploration and upgrades

- **Abandoned Workshops** and **Fallen Probe Balloons** generate in the world with Memory Cylinders in their chests.
- The **Cylinder Analyzer** uses rotation to read a cylinder and offers three upgrades: alternative recipes, machine upgrades and cosmetics.

### Endgame

- **Card Punch**, **Optical Glass**, **Polished Lens** and **Main Lens** for the Optics phase.
- Meteor showers with a warning, a visible fall and a small crater. The **Meteor Detector** shows the countdown and distance and emits redstone while one is incoming.
- **Meteoric Iron**, **Celestial Alloy** and the **Celestial Core**.

### Materials

Ball Bearing, Steel (tagged `c:ingots/steel`, so steel from other mods works too), Tempered Spring, Precision Gear and Punched Card, all made with Create machines.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/creatisfactory progress` | everyone | Current tier, deliveries and phase |
| `/creatisfactory tier complete` / `tier set <n>` | op | Skip or set the tier |
| `/creatisfactory phase set <n>` | op | Set the Astrolabe phase (0–4) |
| `/creatisfactory meteor` | op | Drop a meteor 20 blocks ahead |

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Create | 6.0.10 or newer (6.0.x) |

## Building from source

Requires JDK 21 (Gradle provisions it automatically if missing).

```sh
./gradlew build              # builds the jar into build/libs
./gradlew runClient          # launches a dev client with Create
./gradlew runData            # regenerates models, blockstates, lang, recipes and loot tables
./gradlew runGameTestServer  # runs the automated in-game tests
```

Generated resources live in `src/generated/resources` and are committed; run `runData` after changing anything registered through Registrate or the data providers.

Every push to GitHub builds the mod, runs the game tests and attaches the jar as a workflow artifact.

## Configuration

Server config: `serverconfig/creatisfactory-server.toml` inside the world folder.

| Option | Default | Description |
| --- | --- | --- |
| `beltCounter.defaultMaxRate` | `240` | Flow (items/min) at which a newly placed Belt Counter outputs redstone 15 |
| `meteors.enabled` | `true` | Whether meteors fall after the Optics phase |
| `meteors.interval` | `24000` | Average ticks between meteors (±25%) |
| `meteors.warningTicks` | `2400` | Ticks between the warning and the impact |
| `progression.deliveryMultiplier` | `1.0` | Multiplier for every tier and phase delivery amount |
| `progression.lockUnreachedTiers` | `true` | Whether blocks from tiers not reached yet can't be placed in survival |

Progress is shared by the whole world (no per-team progress yet).

## Compatibility

- **Create 6** packages can be delivered to the Astrolabe Terminal, and all sensors and batteries work as Display Link sources.
- Recipes that need steel use the `c:ingots/steel` tag.
- JEI/EMI show the Create recipes through Create's own integration; the alternative recipes from upgrades only work once unlocked in that world.

## Languages

English and Spanish.

## License

All rights reserved. Create is © simibubi and the Create team; this addon is not affiliated with them.
