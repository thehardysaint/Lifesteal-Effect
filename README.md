<div align="center">

<img src="lifesteal_effect_icon.png" alt="Lifesteal Effect Logo" width="250">

# 🩸 Lifesteal Effect
### A lightweight, amplifier-driven Lifesteal status effect for Minecraft 1.20.1.

![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-green?style=flat-square)
![Forge 47.4.27](https://img.shields.io/badge/Forge-47.4.27+-orange?style=flat-square)
![Fabric 0.16.10](https://img.shields.io/badge/Fabric-0.16.10+-1bd96a?style=flat-square)
![NeoForge 47.1.106](https://img.shields.io/badge/NeoForge-47.1.106+-ffa200?style=flat-square)
![Java 17](https://img.shields.io/badge/Java-17-blue?style=flat-square)
![License: ARR](https://img.shields.io/badge/License-All_Rights_Reserved-red?style=flat-square)

[![Latest release](https://img.shields.io/github/v/release/thehardysaint/Lifesteal-Effect?style=flat-square&label=latest)](https://github.com/thehardysaint/Lifesteal-Effect/releases/latest)

</div>

---

## Overview

**Lifesteal Effect** introduces a single, highly refined combat mechanic to Minecraft: a native status effect that restores health based on the damage you deal to living entities.

When a player with the `lifesteal:lifesteal` effect active deals damage to a living entity, they are healed by a configurable amount. The healing is driven by the effect's amplifier level, calculated server-side, and visualised on the attacker's screen with a bouncing heart indicator and a "+N" HP popup — no vanilla Regeneration effect is applied, so no stray potion icon appears in your inventory.

Available for **Forge**, **Fabric** and **NeoForge** on Minecraft 1.20.1. All three builds share the same effect ID, the same gameplay logic and the same 21 config options, so a world can move between loaders without losing anything.

---

## Download

| Where | Link |
|:---|:---|
| **GitHub Releases** | [thehardysaint/Lifesteal-Effect/releases](https://github.com/thehardysaint/Lifesteal-Effect/releases) — only the loader jars are attached |
| **CurseForge** | [lifesteal-effect](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) |
| **Modrinth** | [lifesteal-effect](https://modrinth.com/mod/lifesteal-effect) (awaiting review) |

Pick the **one** jar that matches the loader you launch with. They are the same mod; do not install two of them.

| Loader | File |
|:---|:---|
| Forge | `lifesteal-<version>-forge.jar` |
| Fabric | `lifesteal-<version>-fabric.jar` |
| NeoForge | `lifesteal-<version>-neoforge.jar` |

Source archives per version live in [`releases/`](releases/) (see [`releases/README.md`](releases/README.md)); they are deliberately not attached to the release pages.

---

## Versions

All released versions, in chronological order.

| # | Build date | Version | Loaders | Key change |
|:---:|:---|:---|:---|:---|
| 1 | 2026-11-30 | **1.0.0** | Forge | Initial release — 4 classes, flat heal, no config |
| 2 | 2026-12-01 | **1.1.0** | Forge | Config system (13 options), renamed to "Lifesteal Effect" |
| 3 | 2026-12-01 | **1.2.0** | Forge | Heart-bounce visual via a hidden Regeneration effect (19 options) |
| 4 | 2026-12-01 | **1.2.1** | Forge | Pure HUD overlay — removed regen, added the packet-driven "+N" popup |
| 5 | 2026-12-02 | **1.2.1** | Fabric | First Fabric port — mixin damage hook, parity with Forge 1.2.1 |
| 6 | 2026-12-03 | **1.3.0** | Forge, Fabric | Fabric startup crash + loader pin fixed, optimisation pass |
| 7 | 2026-12-04 | **1.3.1** | Forge, Fabric, NeoForge | **NeoForge 1.20.1 added**, unified release pipeline |
| 8 | 2026-12-04 | **1.3.2** | Forge, Fabric, NeoForge | Loader parity pass — one config vocabulary and one set of value ranges |

Per-version changelogs live in [`releases/`](releases/), one combined file per release; the master changelog is [`CHANGELOG.md`](CHANGELOG.md).

### Version numbering

From 1.0.0 onward the patch number counts up to `.9` and then rolls the minor version:

`1.3.1 → 1.3.2 → … → 1.3.9 → 1.4.0 → 1.4.1 → …`

There is no `1.3.10`.

---

## Mechanics & Healing

The heal per hit is computed from the effect's amplifier:

- **`FLAT`** (default) — amplifier 0 heals `healBaseAmount` (0.5 HP by default); amplifier *N* heals *N* HP. This is the original 1.0.0 behaviour, kept for compatibility.
- **`LINEAR`** — heal = `healBaseAmount + healPerAmplifier × amplifier`, a smooth curve for higher levels.

On top of that, `healPercentageOfDamage` can add a bonus equal to a fraction of the damage actually dealt (0 disables it), `maxHealPerHit` hard-caps each heal, and `respectMaxHealth` stops any overheal.

| Amplifier | FLAT (default) | Typical use |
|:---------:|:---------------|:------------|
| 0 | 0.5 HP (¼ heart) | Subtle passive sustain |
| 1 | 1.0 HP (½ heart) | Standard balanced lifesteal |
| 2 | 2.0 HP (1 heart) | Sustained combat healing |
| 5 | 5.0 HP (2½ hearts) | High-tier enchantment equivalent |
| 10 | 10.0 HP (5 hearts) | Boss-fight sustain |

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

| Loader | Needs |
|:---|:---|
| **Forge** | Minecraft 1.20.1, Forge **47.4.27+**, Java 17 |
| **Fabric** | Minecraft 1.20.1, Fabric Loader **0.16.10+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.92.12+1.20.1**, Java 17 |
| **NeoForge** | Minecraft 1.20.1, NeoForge **47.1.106+**, Java 17 |

Fabric Loader 0.16.10 is a hard requirement because Fabric API 0.92.12 refuses to start on anything older.

---

## Installation

1. Install Minecraft **1.20.1** with **Forge**, **Fabric** (plus Fabric API) or **NeoForge**.
2. Download the matching `lifesteal-<version>-<loader>.jar`.
3. Drop the jar into your `mods/` folder — install exactly one.
4. Launch the game.

---

## Configuration

Config files are generated on first launch and are read server-side, so on a dedicated server you edit the server's copy.

| Loader | File | Format |
|:---|:---|:---|
| Forge / NeoForge | `config/lifesteal-common.toml` | TOML, comments included |
| Fabric | `config/lifesteal.json5` | JSON with `//` comments |

**21 options** across five sections:

| Section | Options |
|:---|:---|
| `general` | `enabled` |
| `healing` | `healMode`, `healBaseAmount`, `healPerAmplifier`, `healPercentageOfDamage`, `maxHealPerHit`, `amplifierCap`, `minDamageToTrigger` |
| `sources` | `allowProjectile`, `allowIndirect`, `blacklistBosses`, `blacklistPlayers` |
| `limits` | `respectMaxHealth` |
| `visual` | `overlayEnabled`, `popupColor`, `popupDurationTicks`, `popupRisePixels`, `heartBounceEnabled`, `heartBounceDurationTicks`, `popupShowDecimal`, `onlySelf` |

All three builds use the **same option names, defaults and ranges** — only the file format differs: Forge/NeoForge nest the keys under the five TOML tables above, Fabric's `lifesteal.json5` is a flat JSON object with identical key names. Values outside a range are clamped to it (with a log warning) on every loader, so a bad edit cannot silently change gameplay differently per platform. Fabric still reads the `visual…`-prefixed key names written by the 1.2.1–1.3.1 builds and migrates them on load.

Restart the world (or the server) after editing. Every option is documented in the generated file itself.

---

## Building from Source

Requires **JDK 17**. Each loader is an independent Gradle project:

```bash
git clone https://github.com/thehardysaint/Lifesteal-Effect.git
cd Lifesteal-Effect/forge      # or fabric, or neoforge
./gradlew build
```

The jar appears in `build/libs/lifesteal-<version>-<loader>.jar`.

- `forge/` — ForgeGradle 6, Forge 47.4.27
- `fabric/` — Fabric Loom 1.6, Loader 0.16.10, Fabric API 0.92.12+1.20.1
- `neoforge/` — NeoGradle 7 (userdev), NeoForge 47.1.106 for 1.20.1, Gradle 8.13

`./gradlew runClient` / `runServer` are available in `forge/` and `fabric/`; the NeoForge module is built with the NeoGradle userdev plugin and compiled against the NeoForge 47.1.106 dev bundle.

---

## Repository Structure

```
Lifesteal-Effect/
├── README.md                    ← you are here
├── CHANGELOG.md                 ← master changelog (all versions)
├── LICENSE.md                   ← All Rights Reserved
├── CONTRIBUTING.md
├── lifesteal_effect_icon.png
├── .github/workflows/           ← CI: build.yml (3 loaders) + release.yml (tag-driven)
├── forge/                       ← Forge 1.20.1 project
├── fabric/                      ← Fabric 1.20.1 project
├── neoforge/                    ← NeoForge 1.20.1 project
├── releases/                    ← per-version changelog + source archives
│   ├── README.md                ← index of every version
│   ├── v1.0.0/ … v1.3.1/
│   └── …
├── historical/                  ← original 1.0.0–1.2.1 artifacts (byte-for-byte)
└── docs/HISTORICAL-RELEASES.md   ← provenance and SHA-256 checksums
```

---

## Links

- **CurseForge:** [lifesteal-effect](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect)
- **Modrinth:** [lifesteal-effect](https://modrinth.com/mod/lifesteal-effect)
- **Issues:** [GitHub Issues](https://github.com/thehardysaint/Lifesteal-Effect/issues)
- **Release archive:** [`releases/`](releases/)

---

## License & Credits

**Developer:** hardysaint (Tanat)
**License:** All Rights Reserved. See [`LICENSE.md`](LICENSE.md) for full terms.

*Minecraft is a trademark of Mojang Studios. This project is entirely unofficial and is not affiliated with or endorsed by Mojang Studios or Microsoft.*
