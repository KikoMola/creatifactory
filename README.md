# Create: Creatisfactory

[![Build](https://github.com/KikoMola/creatifactory/actions/workflows/build.yml/badge.svg)](https://github.com/KikoMola/creatifactory/actions/workflows/build.yml)

An addon for [Create](https://www.curseforge.com/minecraft/mc-mods/create) that gives your factory goals. Produce materials, deliver them to a central project (the **Great Astrolabe**), and unlock the next tier. Everything is measured in real time with sensors and a control room.

> **Status:** early alpha (`0.1.0-alpha`). The mod is playable but content is still very limited. Expect breaking changes between versions.

## Features

### Belt Counter

A sensor that sits on a belt like a tunnel and measures throughput.

- Counts items by type over a sliding 60-second window and reports **items per minute**.
- Shows the current flow on both of its side screens and through **Engineer's Goggles** (per-item breakdown included).
- Emits a **redstone signal** (0–15) proportional to the flow. The flow that gives a full signal is set per counter with the value box on top; the default comes from the server config.
- Works as a **Display Link source**, so the flow can be shown on Display Boards and other displays.

Recipe: Andesite Tunnel + Ball Bearing + Electron Tube (shapeless).

### Ball Bearing

The first intermediate material. Press an **iron nugget** to get an *Unpolished Ball Bearing*, then **sand** it.

## Planned

- Milestone table and data-driven tiers (0–7), defined in datapack JSON
- Monitoring: flow meter for pipes, kinetic network monitor, storage sensor and a multiblock control screen
- Mechanical energy storage: flywheel, spring battery and priority clutch, all using Create's stress (SU)
- Memory cylinders found while exploring, unlocking alternative recipes and upgrades
- The Great Astrolabe: a multiblock that grows in four phases and ends the game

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

## Languages

English and Spanish.

## License

All rights reserved. Create is © simibubi and the Create team; this addon is not affiliated with them.
