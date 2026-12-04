![Fun update note](https://img.shields.io/badge/%F0%9F%8E%89_NeoForge_crashed_the_party%2C_and_we_let_it_in-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.1 — Forge, Fabric & NeoForge

The Lifesteal Effect mod now ships for **three loaders** on Minecraft 1.20.1. NeoForge joins Forge and Fabric with the same gameplay behaviour, the same effect ID (`lifesteal:lifesteal`) and the same 21 config options, so a world can move between loaders without losing anything.

## What's New

**NeoForge 1.20.1 support** — built against NeoForge `47.1.106`, the 1.20.1 line NeoForge forked from Forge 47.1. NeoForge 1.20.1 still uses the `net.minecraftforge` package space, so the NeoForge build shares the exact damage hook, filtering and overlay code as the Forge build rather than a reimplementation. Feature parity is 1:1.

**One changelog for every loader** — Forge, Fabric and NeoForge are now developed at the same pace, so each release has a single combined changelog instead of one note per loader.

**Release pages now carry only the mod jars** — source archives and changelogs moved into the repository under [`releases/`](../..), which keeps the release page focused on the three files you actually install.

## Features

*   **Lifesteal status effect** — when a player with the effect deals damage to a living entity, they are healed by a configurable amount based on the effect's amplifier.
*   **Two heal modes** — `FLAT` (classic behaviour) and `LINEAR` (scales smoothly with amplifier).
*   **Damage-based bonus** — optionally heal an extra percentage of the damage dealt.
*   **Source filtering** — toggle whether melee, projectiles (arrows, tridents, snowballs, fireballs) and indirect sources (thorns, TNT) trigger lifesteal.
*   **Target filtering** — blacklist PvP (other players) and/or vanilla bosses (Ender Dragon, Wither, Elder Guardian).
*   **Heal caps** — per-hit hard cap, amplifier cap (0–255), minimum damage threshold, and a no-overheal clamp.
*   **Pure HUD overlay** — a bouncing heart indicator and a "+N" HP popup appear next to the health bar on every lifesteal heal. This is a screen draw only — no potion effect is applied, so no "Regeneration" icon shows up in your inventory. `onlySelf = false` also shows the popup to players within 32 blocks.
*   **Fully configurable** — 21 options across general, healing, sources, limits and visual sections.

## Requirements

| Loader | Needs |
|:---|:---|
| **Forge** | Minecraft 1.20.1, Forge **47.4.27+**, Java 17 |
| **Fabric** | Minecraft 1.20.1, Fabric Loader **0.16.10+**, [Fabric API](https://modrinth.com/mod/fabric-api) **0.92.12+1.20.1**, Java 17 |
| **NeoForge** | Minecraft 1.20.1, NeoForge **47.1.106+**, Java 17 |

Pick the **one** jar that matches the loader you launch with. They are the same mod; do not install two of them.

## How to Install

1.  Install Minecraft 1.20.1 with Forge, Fabric (plus Fabric API) or NeoForge.
2.  Download the matching jar from this release:
    *   Forge → `lifesteal-1.3.1-forge.jar`
    *   Fabric → `lifesteal-1.3.1-fabric.jar`
    *   NeoForge → `lifesteal-1.3.1-neoforge.jar`
3.  Place it in your `mods/` folder.
4.  Launch the game.

## How to Use

Give yourself the effect in-game:

```
/effect give @s lifesteal:lifesteal 600 0
```

The first number is the duration in ticks (600 = 30 seconds), the second is the amplifier (0 = level I). Config files are generated on first launch:

*   Forge and NeoForge — `config/lifesteal-common.toml`
*   Fabric — `config/lifesteal.json5` (supports `//` comments)

## Technical Notes

*   **Forge / NeoForge** hook `LivingDamageEvent` at `EventPriority.LOWEST`, so the heal uses the final post-armor, post-potion damage value.
*   **Fabric** hooks `LivingEntity#actuallyHurt` with a Mixin (HEAD + TAIL), capturing the real HP lost per hit.
*   All three loaders share the same filtering, cap and overlay logic; only the platform integration (events, networking, config, overlay registration) differs.
*   The HUD overlay is driven by a server-to-client packet, so nothing is applied as a status effect and the heal itself is unchanged.
*   No gameplay balance changes in this release.

## Feedback

Found a bug or have a suggestion? Open an issue on the project page. The mod is also on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) and [Modrinth](https://modrinth.com/mod/lifesteal-effect).
