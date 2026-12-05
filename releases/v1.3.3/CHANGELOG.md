![Fun update note](https://img.shields.io/badge/%F0%9F%A7%AE_Now_on_1.12.2%2C_1.16.5_and_1.20.1-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.3 — Forge 1.12.2, Forge + Fabric 1.16.5, Forge + Fabric + NeoForge 1.20.1

The effect finally travels back in time. v1.3.3 adds **Minecraft 1.12.2 (Forge)** and **Minecraft 1.16.5 (Forge and Fabric)** alongside the existing 1.20.1 builds — same effect id (`lifesteal:lifesteal`), same healing maths, same 21 options, same HUD overlay on every version.

**No gameplay balance changes.** If you already run 1.3.2 on 1.20.1, nothing you configured changes; this release is about the two new game versions.

## What's New

**Minecraft 1.12.2 (Forge).** A complete port to the 1.12.2 API: the effect is a `Potion` registered through `RegistryEvent.Register<Potion>`, healing runs from `LivingDamageEvent` at `LOWEST` priority, the HUD overlay draws from `RenderGameOverlayEvent.Post`, and the server→client notification uses a `SimpleNetworkWrapper` channel. Config lives in the classic `config/lifesteal.cfg` with the same `general` / `healing` / `sources` / `limits` / `visual` categories and identical option names.

**Minecraft 1.16.5 (Forge).** ForgeGradle 5 port compiled against Forge 36.2.39 and Java 8. Effects register through `ForgeRegistries.POTIONS`, the heal runs from `LivingDamageEvent`, and the overlay draws from `RenderGameOverlayEvent.Post`. Config is `config/lifesteal-common.toml` with the same keys and ranges as the 1.20.1 build.

**Minecraft 1.16.5 (Fabric).** Same mixin-based hook as the 1.20.1 Fabric build — health is sampled at the head of `LivingEntity#actuallyHurt` and the real post-armor damage is handed to the heal handler at the tail. Config is `config/lifesteal.json5` with the same keys, clamping and legacy-key migration.

## Changed

*   Every release asset now carries its game version, so a jar on the release page can never be mistaken for another Minecraft version: `lifesteal-<version>-<loader>-<mc>.jar`. The 1.20.1 jars that used to be named without one (`lifesteal-1.3.3-forge-1.20.1.jar`, `-fabric.jar`, `-neoforge.jar`) were republished as `lifesteal-1.3.3-forge-1.20.1.jar`, `-fabric-1.20.1.jar` and `-neoforge-1.20.1.jar`.
*   CI builds all six module/loader/Minecraft-version combinations, each with the JDK its toolchain needs (8 for the older Forge toolchains, 17 for the modern ones).
*   `mod_version` bumped to `1.3.3` in all six modules.

## Features

*   **Lifesteal status effect** — when a player with the effect deals damage to a living entity, they are healed by a configurable amount based on the effect's amplifier.
*   **Two heal modes** — `FLAT` (classic behaviour) and `LINEAR` (scales smoothly with amplifier).
*   **Damage-based bonus** — optionally heal an extra percentage of the damage dealt.
*   **Source filtering** — toggle whether melee, projectiles (arrows, tridents, snowballs, fireballs) and indirect sources (thorns, TNT) trigger lifesteal.
*   **Target filtering** — blacklist PvP (other players) and/or vanilla bosses (Ender Dragon, Wither, Elder Guardian).
*   **Heal caps** — per-hit hard cap, amplifier cap (0–255), minimum damage threshold, and a no-overheal clamp.
*   **Pure HUD overlay** — a bouncing heart indicator and a "+N" HP popup next to the health bar. Screen draw only: no potion effect, so no "Regeneration" icon in your inventory. `onlySelf = false` also shows the popup to players within 32 blocks.
*   **Fully configurable** — 21 options across general, healing, sources, limits and visual sections, with the same names and ranges on every build.

## Requirements

| Minecraft | Loader | Needs |
|:---|:---|:---|
| 1.12.2 | **Forge** | Forge **14.23.5.2847+**, Java 8 |
| 1.16.5 | **Forge** | Forge **36.2.39+**, Java 8 |
| 1.16.5 | **Fabric** | Fabric Loader **0.14.0+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.42.0+1.16**, Java 8 |
| 1.20.1 | **Forge** | Forge **47.4.27+**, Java 17 |
| 1.20.1 | **Fabric** | Fabric Loader **0.16.10+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.92.12+1.20.1**, Java 17 |
| 1.20.1 | **NeoForge** | NeoForge **47.1.106+**, Java 17 |

Pick the **one** jar that matches both your game version and your loader. They are the same mod; do not install two of them.

## How to Install

1.  Install the Minecraft version you want (1.12.2, 1.16.5 or 1.20.1) with the matching loader.
2.  Download the matching jar from this release:
    *   1.12.2 Forge → `lifesteal-1.3.3-forge-1.12.2.jar`
    *   1.16.5 Forge → `lifesteal-1.3.3-forge-1.16.5.jar`
    *   1.16.5 Fabric → `lifesteal-1.3.3-fabric-1.16.5.jar`
    *   1.20.1 Forge → `lifesteal-1.3.3-forge-1.20.1.jar`
    *   1.20.1 Fabric → `lifesteal-1.3.3-fabric-1.20.1.jar`
    *   1.20.1 NeoForge → `lifesteal-1.3.3-neoforge-1.20.1.jar`
3.  Place it in your `mods/` folder.
4.  Launch the game.

## Usage

```mcfunction
# 1.20.1 / 1.16.5 — standard lifesteal (amplifier 1) for 5 minutes
/effect give @s lifesteal:lifesteal 6000 1

# 1.12.2 — the same effect, with the 1.12.2 command syntax
/effect @s lifesteal 600 1
```

## Technical Notes

*   **Same config options everywhere.** 21 options, same names, same defaults, same ranges. Forge/NeoForge use TOML, Fabric uses JSON5, and 1.12.2 uses the classic `.cfg` — but the categories and keys line up one-to-one, and out-of-range values are clamped identically.
*   **Same damage semantics.** Every build heals from post-armor damage: `LivingDamageEvent` on Forge/NeoForge, and the health delta across `LivingEntity#actuallyHurt` on Fabric.
*   **1.12.2 effect icon.** 1.12.2 has no per-effect icon files, so the 1.12.2 build points at the vanilla effect atlas cell instead of shipping the custom 1.20.1 sprite. Behaviour, healing and the popup overlay are unaffected.
*   **1.12.2 config is read at startup.** 1.12.2 has no live config spec, so edit `config/lifesteal.cfg` and restart. Every other build reloads on world/server start.

## Feedback

Found a version-specific difference between the builds? Please open an issue with your game version, loader version and the config file you used: [GitHub Issues](https://github.com/thehardysaint/Lifesteal-Effect/issues).
