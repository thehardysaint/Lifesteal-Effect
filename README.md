<div align="center">

<img src="lifesteal_effect_icon.png" alt="Lifesteal Effect Logo" width="250">

# 🩸 Lifesteal Effect
### A lightweight, amplifier-driven Lifesteal status effect for Minecraft 1.20.1.

![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-green?style=flat-square)
![Forge 47.4.27](https://img.shields.io/badge/Forge-47.4.27-orange?style=flat-square)
![Fabric 0.15+](https://img.shields.io/badge/Fabric-0.15+-1bd96a?style=flat-square)
![Java 17](https://img.shields.io/badge/Java-17-blue?style=flat-square)
![License: ARR](https://img.shields.io/badge/License-All_Rights_Reserved-red?style=flat-square)

</div>

---

## Overview

**Lifesteal Effect** introduces a single, highly refined combat mechanic to Minecraft: a native status effect that restores health based on the damage you deal to living entities.

When a player with the `lifesteal:lifesteal` effect active deals damage to a living entity, they are healed by a configurable amount. The healing is driven by the effect's amplifier level, calculated server-side, and visualised on the attacker's screen with a bouncing heart indicator and a "+N" HP popup — no vanilla Regeneration effect is applied, so no stray potion icon appears in your inventory.

Available for both **Forge** and **Fabric** on Minecraft 1.20.1.

---

## Versions

All released versions, in chronological order. JAR filenames carry a `-forge` or `-fabric` suffix so the loader is always visible.

| # | Build date | Version | Loader | Key change |
|:---:|:---|:---|:---|:---|
| 1 | 2026-11-30 | **1.0.0** | Forge | Initial release — 4 classes, flat heal, no config |
| 2 | 2026-12-01 | **1.1.0** | Forge | Config system (13 options), renamed to "Lifesteal Effect" |
| 3 | 2026-12-01 | **1.2.0** | Forge | Heart-bounce visual via hidden Regeneration effect (19 options) |
| 4 | 2026-12-01 | **1.2.1** | Forge | Pure HUD overlay — removed regen, added packet-driven "+N" popup (18 options) |
| 5 | 2026-12-02 | **1.2.1** | Fabric | First Fabric port — mixin damage hook, full feature parity with Forge 1.2.1 (17 options) |

Per-version changelogs live in [`releases/`](releases/).

---

## Mechanics & Healing

The healing is driven by the effect's amplifier level. Two modes are available:

- **`FLAT`** — heals a fixed amount per hit (`healBaseAmount + healPerAmplifier × amplifier`).
- **`LINEAR`** — heals proportionally to the damage dealt (`damage × healPercentageOfDamage`, capped by `maxHealPerHit`).

| Amplifier | FLAT mode (default) | Use case |
|:---------:|:-------------------|:---------|
| 0 | 0.5 HP (¼ heart) | Subtle passive regeneration |
| 1 | 1.0 HP (½ heart) | Standard balanced lifesteal |
| 2 | 2.0 HP (1 heart) | Sustained combat healing |
| 5 | 5.0 HP (2½ hearts) | High-tier enchantment equivalent |
| 10 | 10.0 HP (5 hearts) | Boss-fight sustain |

Healing per hit is capped at the entity's maximum health pool (configurable via `respectMaxHealth`).

---

## Usage

Apply the effect with standard vanilla commands:

```mcfunction
# Standard lifesteal (amplifier 1) for 5 minutes
/effect give @s lifesteal:lifesteal 6000 1

# Massive lifesteal (amplifier 5) indefinitely
/effect give @s lifesteal:lifesteal infinite 5
```

---

## Requirements

### Forge build
| Requirement | Version |
|:---|:---|
| Minecraft | 1.20.1 |
| Forge | 47.4.27+ |
| Java | 17 |

### Fabric build
| Requirement | Version |
|:---|:---|
| Minecraft | 1.20.1 |
| Fabric Loader | 0.15.0+ |
| Fabric API | 0.92.x (for 1.20.1) |
| Java | 17 |

---

## Installation

1. Install Minecraft **1.20.1** with **Forge** or **Fabric**.
2. **Fabric only:** download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.20.1 and place it in your `mods/` folder.
3. Download the latest `lifesteal-<version>-<loader>.jar` from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) or [Modrinth](https://modrinth.com/mod/lifesteal-effect).
4. Drop the JAR into your `mods/` folder.
5. Launch the game.

---

## Building from Source

```bash
git clone https://github.com/thehardysaint/Lifesteal-Effect.git
cd Lifesteal-Effect/forge   # or fabric
./gradlew build
```

The compiled JAR appears in `build/libs/`.

---

## Repository Structure

```
Lifesteal-Effect/
├── README.md                    ← you are here
├── CHANGELOG.md                 ← master changelog (all versions)
├── LICENSE.md                   ← All Rights Reserved
├── CONTRIBUTING.md
├── lifesteal_effect_icon.png
├── .github/workflows/           ← CI (build + release)
├── forge/                       ← Forge 1.2.1 source (latest)
│   ├── build.gradle
│   ├── gradle.properties
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   ├── gradle/wrapper/
│   ├── CHANGELOG.md
│   └── src/main/
│       ├── java/com/hardysaint/lifesteal/
│       └── resources/
├── fabric/                      ← Fabric 1.2.1 source
│   ├── build.gradle
│   ├── gradle.properties
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   ├── gradle/wrapper/
│   ├── CHANGELOG.md
│   └── src/main/
│       ├── java/com/hardysaint/lifesteal/
│       └── resources/
└── releases/                    ← per-version WYSIWYG changelogs
    ├── CHANGELOG-1.0.0-forge.md
    ├── CHANGELOG-1.1.0-forge.md
    ├── CHANGELOG-1.2.0-forge.md
    ├── CHANGELOG-1.2.1-forge.md
    └── CHANGELOG-1.2.1-fabric.md
```

---

## Configuration

### Forge
Config file: `config/lifesteal-common.toml` (auto-generated on first launch). 18 options across general, healing, source filtering, limits, and visual sections.

### Fabric
Config file: `config/lifesteal.json5` (auto-generated on first launch). 17 options — identical to Forge minus the no-op `onlySelf` option. Supports `//` comments.

See [`forge/CHANGELOG.md`](forge/CHANGELOG.md) and [`fabric/CHANGELOG.md`](fabric/CHANGELOG.md) for the full option list.

---

## Links

- **CurseForge:** [lifesteal-effect](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect)
- **Modrinth:** [lifesteal-effect](https://modrinth.com/mod/lifesteal-effect)
- **Issues:** [GitHub Issues](https://github.com/thehardysaint/Lifesteal-Effect/issues)

---

## License & Credits

**Developer:** hardysaint (Tanat)
**License:** All Rights Reserved. See [`LICENSE.md`](LICENSE.md) for full terms.

*Minecraft is a trademark of Mojang Studios. This project is entirely unofficial and is not affiliated with or endorsed by Mojang Studios or Microsoft.*
