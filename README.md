<div align="center">

<img src="lifesteal_effect_icon.png" alt="Lifesteal Effect Logo" width="250">

# 🩸 Lifesteal Effect
### A lightweight, amplifier-driven Lifesteal status effect for Minecraft 1.12.2 through 1.21.1.

![Minecraft 1.12.2-1.21.1](https://img.shields.io/badge/Minecraft-1.12.2%20%E2%86%92%201.21.1-green?style=flat-square)
![Forge 52.1.21](https://img.shields.io/badge/Forge-52.1.21+-orange?style=flat-square)
![Fabric 0.16.10](https://img.shields.io/badge/Fabric-0.16.10+-1bd96a?style=flat-square)
![NeoForge 21.1.268](https://img.shields.io/badge/NeoForge-21.1.268+-ffa200?style=flat-square)
![Java 8-21](https://img.shields.io/badge/Java-8%20%E2%86%92%2021-blue?style=flat-square)
![License: ARR](https://img.shields.io/badge/License-All_Rights_Reserved-red?style=flat-square)

[![Latest release](https://img.shields.io/github/v/release/thehardysaint/Lifesteal-Effect?style=flat-square&label=latest)](https://github.com/thehardysaint/Lifesteal-Effect/releases/latest)

</div>

---

## Overview

**Lifesteal Effect** introduces a single, highly refined combat mechanic to Minecraft: a native status effect that restores health based on the damage you deal to living entities.

When a player with the `lifesteal:lifesteal` effect active deals damage to a living entity, they are healed by a configurable amount. The healing is driven by the effect's amplifier level, calculated server-side, and visualised on the attacker's screen with a bouncing heart indicator and a "+N" HP popup — no vanilla Regeneration effect is applied, so no stray potion icon appears in your inventory.

Available for **Forge** on Minecraft **1.12.2** and **1.16.5**, for **Forge**, **Fabric** and **NeoForge** on **1.20.1**, **1.21** and **1.21.1**, and for **Fabric** on **1.16.5**. Every build shares the same effect ID, the same gameplay logic and the same 21 config options, so a world can move between loaders without losing anything.

---

## Download

**Quick download links:**

| Forge | Fabric | NeoForge |
|:---|:---|:---|
| [1.12.2](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-forge-1.12.2.jar) | | |
| [1.16.5](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-forge-1.16.5.jar) | [1.16.5](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-fabric-1.16.5.jar) | |
| [1.20.1](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-forge-1.20.1.jar) | [1.20.1](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-fabric-1.20.1.jar) | [1.20.1](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-neoforge-1.20.1.jar) |
| [1.21](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-forge-1.21.jar) | [1.21](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-fabric-1.21.jar) | [1.21](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-neoforge-1.21.jar) |
| [1.21.1](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-forge-1.21.1.jar) | [1.21.1](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-fabric-1.21.1.jar) | [1.21.1](https://github.com/thehardysaint/Lifesteal-Effect/releases/download/v1.3.5/lifesteal-1.3.5-neoforge-1.21.1.jar) |

Those are the current release (**1.3.5**); each link goes straight to the jar on the release page. Pick the row for your Minecraft version and the column for your loader — install exactly one jar. Older versions are listed on the [Releases](https://github.com/thehardysaint/Lifesteal-Effect/releases) page.

Minecraft has no 1.21.0 release. The 1.21 line is published as **1.21** and **1.21.1**, the two real versions in that line.

Every jar is pinned to one Minecraft version. A 1.21 jar does not start on 1.21.1, and a 1.21.1 jar does not start on 1.21. Use the jar that matches your game exactly.

| Where | Link |
|:---|:---|
| **GitHub Releases** | [thehardysaint/Lifesteal-Effect/releases](https://github.com/thehardysaint/Lifesteal-Effect/releases) — only the loader jars are attached |
| **CurseForge** | [lifesteal-effect](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) |
| **Modrinth** | [lifesteal-effect](https://modrinth.com/mod/lifesteal-effect) (awaiting review) |

Pick the **one** jar that matches the loader you launch with. They are the same mod; do not install two of them.

| Minecraft | Loader | File |
|:---|:---|:---|
| 1.12.2 | Forge | `lifesteal-<version>-forge-1.12.2.jar` |
| 1.16.5 | Forge | `lifesteal-<version>-forge-1.16.5.jar` |
| 1.16.5 | Fabric | `lifesteal-<version>-fabric-1.16.5.jar` |
| 1.20.1 | Forge | `lifesteal-<version>-forge-1.20.1.jar` |
| 1.20.1 | Fabric | `lifesteal-<version>-fabric-1.20.1.jar` |
| 1.20.1 | NeoForge | `lifesteal-<version>-neoforge-1.20.1.jar` |
| 1.21 | Forge | `lifesteal-<version>-forge-1.21.jar` |
| 1.21 | Fabric | `lifesteal-<version>-fabric-1.21.jar` |
| 1.21 | NeoForge | `lifesteal-<version>-neoforge-1.21.jar` |
| 1.21.1 | Forge | `lifesteal-<version>-forge-1.21.1.jar` |
| 1.21.1 | Fabric | `lifesteal-<version>-fabric-1.21.1.jar` |
| 1.21.1 | NeoForge | `lifesteal-<version>-neoforge-1.21.1.jar` |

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
| 9 | 2026-12-05 | **1.3.3** | Forge 1.12.2, Forge + Fabric 1.16.5, Forge + Fabric + NeoForge 1.20.1 | **Minecraft 1.12.2 and 1.16.5 support** — same effect, logic and 21 options on every version |
| 10 | 2026-12-10 | **1.3.4** | Forge 1.12.2/1.16.5/1.20.1/1.21/1.21.1, Fabric 1.16.5/1.20.1/1.21/1.21.1, NeoForge 1.20.1/1.21/1.21.1 | **Minecraft 1.21 and 1.21.1 support** on all three loaders, every version re-published in one release (12 jars) |
| 11 | 2026-12-10 | **1.3.5** | Forge 1.12.2/1.16.5/1.20.1/1.21/1.21.1, Fabric 1.16.5/1.20.1/1.21/1.21.1, NeoForge 1.20.1/1.21/1.21.1 | **Version pins** — the 1.21 and 1.21.1 jars no longer load on each other's game version |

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

On Minecraft 1.12.2 the command has no effect namespace:

```mcfunction
/effect @s lifesteal 600 1
```

---

## Requirements

| Minecraft | Loader | Needs |
|:---|:---|:---|
| 1.12.2 | **Forge** | Forge **14.23.5.2847+**, Java 8 |
| 1.16.5 | **Forge** | Forge **36.2.39+**, Java 8 |
| 1.16.5 | **Fabric** | Fabric Loader **0.14.0+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.42.0+1.16**, Java 8 |
| 1.20.1 | **Forge** | Forge **47.4.27+**, Java 17 |
| 1.20.1 | **Fabric** | Fabric Loader **0.16.10+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.92.12+1.20.1**, Java 17 |
| 1.20.1 | **NeoForge** | NeoForge **47.1.106+**, Java 17 |
| 1.21 | **Forge** | Forge **51.0.33+**, Java 21 |
| 1.21 | **Fabric** | Fabric Loader **0.16.10+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.102.0+1.21**, Java 21 |
| 1.21 | **NeoForge** | NeoForge **21.0.167+**, Java 21 |
| 1.21.1 | **Forge** | Forge **52.1.21+**, Java 21 |
| 1.21.1 | **Fabric** | Fabric Loader **0.16.10+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.116.19+1.21.1**, Java 21 |
| 1.21.1 | **NeoForge** | NeoForge **21.1.268+**, Java 21 |

Minecraft 1.20.5 and newer run on Java 21, so the 1.21 builds target Java 21. Fabric Loader 0.16.10 is a hard requirement on 1.20.1 because Fabric API 0.92.12 refuses to start on anything older.

---

## Installation

1. Install the Minecraft version you want (**1.12.2**, **1.16.5**, **1.20.1**, **1.21** or **1.21.1**) with the matching loader — Forge, and on 1.16.5 and newer also Fabric (plus Fabric API) or, from 1.20.1, NeoForge.
2. Download the jar for that game version **and** loader from the quick links above.
3. Drop the jar into your `mods/` folder — install exactly one.
4. Launch the game.

---

## Configuration

Config files are generated on first launch and are read server-side, so on a dedicated server you edit the server's copy.

| Build | File | Format |
|:---|:---|:---|
| Forge 1.20.1 / 1.21 / 1.21.1, NeoForge 1.20.1 / 1.21 / 1.21.1 | `config/lifesteal-common.toml` | TOML, comments included |
| Fabric 1.20.1 / 1.21 / 1.21.1, Fabric 1.16.5 | `config/lifesteal.json5` | JSON with `//` comments |
| Forge 1.16.5 | `config/lifesteal-common.toml` | TOML, comments included |
| Forge 1.12.2 | `config/lifesteal.cfg` | Classic 1.12.2 `Configuration` file, same categories |

**21 options** across five sections:

| Section | Options |
|:---|:---|
| `general` | `enabled` |
| `healing` | `healMode`, `healBaseAmount`, `healPerAmplifier`, `healPercentageOfDamage`, `maxHealPerHit`, `amplifierCap`, `minDamageToTrigger` |
| `sources` | `allowProjectile`, `allowIndirect`, `blacklistBosses`, `blacklistPlayers` |
| `limits` | `respectMaxHealth` |
| `visual` | `overlayEnabled`, `popupColor`, `popupDurationTicks`, `popupRisePixels`, `heartBounceEnabled`, `heartBounceDurationTicks`, `popupShowDecimal`, `onlySelf` |

Every build uses the **same option names, defaults and ranges** — only the file format differs: Forge/NeoForge nest the keys under the five TOML tables above, Fabric's `lifesteal.json5` is a flat JSON object with identical key names. Values outside a range are clamped to it (with a log warning) on every loader, so a bad edit cannot silently change gameplay differently per platform. Fabric still reads the `visual…`-prefixed key names written by the 1.2.1–1.3.1 builds and migrates them on load.

Restart the world (or the server) after editing. Every option is documented in the generated file itself.

---

## Building from Source

Requires **JDK 21** for the 1.21 modules and **JDK 17** for the 1.20.1 modules. Each loader is an independent Gradle project:

```bash
git clone https://github.com/thehardysaint/Lifesteal-Effect.git
cd Lifesteal-Effect/forge-1.21      # or fabric-1.21, neoforge-1.21, forge, fabric, neoforge, …
./gradlew build
```

The jar appears in `build/libs/lifesteal-<version>-<loader>-<mc>.jar`.

| Module | Game | Toolchain | Needs |
|:---|:---|:---|:---|
| `forge/` | 1.20.1 Forge | ForgeGradle 6, Forge 47.4.27 | JDK 17 |
| `fabric/` | 1.20.1 Fabric | Loom 1.6.11, Loader 0.16.10, API 0.92.12+1.20.1 | JDK 17 to run Gradle |
| `neoforge/` | 1.20.1 NeoForge | NeoGradle 7, NeoForge 47.1.106, Gradle 8.13 | JDK 17 |
| `forge-1.21/` | 1.21 Forge | ForgeGradle 6.x, Forge 51.0.33 | JDK 21 |
| `fabric-1.21/` | 1.21 Fabric | Loom 1.7.4, Loader 0.16.10, API 0.102.0+1.21 | JDK 21 |
| `neoforge-1.21/` | 1.21 NeoForge | NeoGradle 7.0.192, NeoForge 21.0.167, Gradle 8.13 | JDK 21 |
| `forge-1.21.1/` | 1.21.1 Forge | ForgeGradle 6.x, Forge 52.1.21 | JDK 21 |
| `fabric-1.21.1/` | 1.21.1 Fabric | Loom 1.7.4, Loader 0.16.10, API 0.116.19+1.21.1 | JDK 21 |
| `neoforge-1.21.1/` | 1.21.1 NeoForge | NeoGradle 7.0.192, NeoForge 21.1.268, Gradle 8.13 | JDK 21 |

`./gradlew runClient` / `runServer` are available in the Forge, Fabric and NeoForge projects of every supported Minecraft version.

Older Minecraft versions are separate Gradle projects with their own toolchains:

| Module | Game | Toolchain | Needs |
|:---|:---|:---|:---|
| `forge-1.16.5/` | 1.16.5 Forge | ForgeGradle 5.1, Gradle 7.1.1 | **JDK 8** |
| `fabric-1.16.5/` | 1.16.5 Fabric | Loom 1.6, Gradle 8.8, `--release 8` | JDK 17 to run Gradle |
| `forge-1.12.2/` | 1.12.2 Forge | ForgeGradle 2.3, Gradle 4.10.3 | **JDK 8** |

---

## Repository Structure

```
Lifesteal-Effect/
├── README.md                    ← you are here
├── CHANGELOG.md                 ← master changelog (all versions)
├── LICENSE.md                   ← All Rights Reserved
├── CONTRIBUTING.md
├── lifesteal_effect_icon.png
├── .github/workflows/           ← CI: build.yml (all modules) + release.yml (tag-driven)
├── forge/                       ← Forge 1.20.1 project
├── fabric/                      ← Fabric 1.20.1 project
├── neoforge/                    ← NeoForge 1.20.1 project
├── forge-1.21/                  ← Forge 1.21 project
├── fabric-1.21/                 ← Fabric 1.21 project
├── neoforge-1.21/               ← NeoForge 1.21 project
├── forge-1.21.1/                ← Forge 1.21.1 project
├── fabric-1.21.1/               ← Fabric 1.21.1 project
├── neoforge-1.21.1/             ← NeoForge 1.21.1 project
├── forge-1.16.5/                ← Forge 1.16.5 project
├── fabric-1.16.5/               ← Fabric 1.16.5 project
├── forge-1.12.2/                ← Forge 1.12.2 project
├── releases/                    ← per-version changelog + source archives
│   ├── README.md                ← index of every version
│   ├── v1.0.0/ … v1.3.4/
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
