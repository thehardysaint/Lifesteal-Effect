# Lifesteal Effect 1.3.0 — Forge 1.20.1

**Loader:** Forge 47.4.27 · **Minecraft:** 1.20.1 · **License:** All Rights Reserved

This is the first release published from the consolidated repository for the
Forge build, so it includes the gameplay fixes that landed after 1.2.1 along
with the 1.3.0 optimisation pass.

## Added
- `onlySelf = false` in `[visual]` now actually does something: the heal popup is
  broadcast to the attacker plus every player within 32 blocks in the same
  dimension. In 1.2.1 the option was dead — the packet always went to the
  attacker only.

## Fixed
- Thrown projectiles (snowballs, eggs, ender pearls) and fireballs now count as
  projectiles, so the `allowProjectile` gate treats them like arrows and
  tridents instead of falling through to `allowIndirect`.
- Self-inflicted damage can no longer trigger lifesteal, even from modded
  damage sources.
- The HUD overlay keeps a heal event alive until *both* the popup and the heart
  bounce have finished, so a bounce configured longer than the popup is no
  longer cut short.
- Config comments no longer reference options that do not exist.

## Changed
- Broadcast heals reuse one packet instance per heal instead of allocating a
  new one per nearby viewer.
- Version bumped to 1.3.0.

## Install
1. Install Minecraft Forge 47.4.27 for 1.20.1.
2. Drop `lifesteal-1.3.0-forge.jar` into `.minecraft/mods/`.
3. Give yourself the effect: `/effect give @s lifesteal:lifesteal 300 0`.
4. Tune `config/lifesteal-common.toml`, then restart the world/server.
