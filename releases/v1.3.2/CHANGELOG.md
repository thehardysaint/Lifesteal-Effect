![Fun update note](https://img.shields.io/badge/%F0%9F%A4%9D_Three_loaders%2C_one_config%2C_zero_drift-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.2 — Forge, Fabric & NeoForge

A parity release. v1.3.1 shipped three loaders; this one makes sure they actually behave the same. The Forge and NeoForge builds were already identical, so almost everything here is Fabric catching up to the behaviour its documentation already promised — plus a couple of packaging fixes that affected all three jars.

**No gameplay balance changes.** The effect, the healing maths and the HUD look feel exactly as they did in 1.3.1.

## What's New

**One config vocabulary for all three loaders.** The Fabric build used to write `visualOverlayEnabled`, `visualPopupColor` and friends, while the README documented the Forge names (`overlayEnabled`, `popupColor`, …). Fabric now reads and writes the same key names as `config/lifesteal-common.toml`, flattened instead of nested under sections. Existing Fabric configs are **not** reset: the old `visual…` keys are still read and renamed on load.

**The same value ranges everywhere.** Forge and NeoForge clamp out-of-range values through `ForgeConfigSpec#defineInRange`; Fabric silently accepted them, so `healPercentageOfDamage = 3.5` meant 3.5 on Fabric and 1.0 on Forge. Fabric now enforces identical bounds and logs what it corrected.

## Fixed

*   **Fabric: `popupColor: 0xFF0000` no longer wipes the config.** Hex literals are valid in TOML but not in JSON, so one hex colour made the whole file unparseable and every option silently reverted to its default. Hex literals are now expanded before parsing, exactly as documented.
*   **Fabric: an unreadable config is no longer overwritten.** If the file cannot be parsed, the original is kept as `config/lifesteal.json5.broken` beside the regenerated defaults, so a typo costs nothing.
*   **Fabric: nested damage could corrupt the heal amount.** The mixin kept the pre-hit health in a single per-thread slot; damage resolved inside another entity's damage pass could overwrite it. It is now a per-instance field.
*   **Forge and NeoForge jars were missing `LICENSE.md`.** The Fabric jar already shipped it; all three now carry the All Rights Reserved terms.
*   **Fabric overlay now clears queued popups in the same situation Forge does** (`overlayEnabled = false`), instead of only while a player entity existed.

## Changed

*   `fabric/README.md` rewritten — it still described the 1.2.1 build, listed a jar filename that no longer exists, required Fabric Loader 0.15.0 and claimed `onlySelf` was unsupported.
*   The root `README.md` configuration section now states that all three loaders accept the same option names and ranges, and documents the Fabric key migration.
*   `mod_version` bumped to `1.3.2` in all three modules.

## Features

*   **Lifesteal status effect** — when a player with the effect deals damage to a living entity, they are healed by a configurable amount based on the effect's amplifier.
*   **Two heal modes** — `FLAT` (classic behaviour) and `LINEAR` (scales smoothly with amplifier).
*   **Damage-based bonus** — optionally heal an extra percentage of the damage dealt.
*   **Source filtering** — toggle whether melee, projectiles (arrows, tridents, snowballs, fireballs) and indirect sources (thorns, TNT) trigger lifesteal.
*   **Target filtering** — blacklist PvP (other players) and/or vanilla bosses (Ender Dragon, Wither, Elder Guardian).
*   **Heal caps** — per-hit hard cap, amplifier cap (0–255), minimum damage threshold, and a no-overheal clamp.
*   **Pure HUD overlay** — a bouncing heart indicator and a "+N" HP popup next to the health bar. Screen draw only: no potion effect, so no "Regeneration" icon in your inventory. `onlySelf = false` also shows the popup to players within 32 blocks.
*   **Fully configurable** — 21 options across general, healing, sources, limits and visual sections, with the same names and ranges on every loader.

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
    *   Forge → `lifesteal-1.3.2-forge.jar`
    *   Fabric → `lifesteal-1.3.2-fabric.jar`
    *   NeoForge → `lifesteal-1.3.2-neoforge.jar`
3.  Place it in your `mods/` folder.
4.  Launch the game.

Upgrading from 1.3.1 needs no action: existing `config/lifesteal-common.toml` and `config/lifesteal.json5` files keep working, including the old `visual…` key names on Fabric.

## How to Use

Give yourself the effect in-game:

```
/effect give @s lifesteal:lifesteal 600 0
```

The first number is the duration in ticks (600 = 30 seconds), the second is the amplifier (0 = level I). Config files are generated on first launch:

*   Forge and NeoForge — `config/lifesteal-common.toml`
*   Fabric — `config/lifesteal.json5` (`//` comments and `0xRRGGBB` colours both accepted)

## Technical Notes

*   **Forge / NeoForge** hook `LivingDamageEvent` at `EventPriority.LOWEST`, so the heal uses the final post-armor, post-potion damage value.
*   **Fabric** hooks `LivingEntity#actuallyHurt` with a Mixin (HEAD + TAIL), capturing the real HP lost per hit.
*   Verified for this release: the Forge and NeoForge jars contain **byte-identical bytecode** for every class and differ only in `META-INF/mods.toml` (loader version pin) — the two files are the same mod built two ways. The Fabric build shares the same healing, filtering and overlay code, with a platform-specific entry point.
*   The one intentional gameplay difference: Forge/NeoForge read the damage before it is applied to health, Fabric reads the health actually lost. They only diverge on a killing blow that overkills.
*   Out-of-range config values are clamped with a log warning on all three loaders, so a typo cannot quietly mean something different per platform.
*   The HUD overlay is driven by a server-to-client packet, so nothing is applied as a status effect and the heal itself is unchanged.

## Feedback

Found a bug or have a suggestion? Open an issue on the project page. The mod is also on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) and [Modrinth](https://modrinth.com/mod/lifesteal-effect).
