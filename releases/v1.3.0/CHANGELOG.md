![Fun update note](https://img.shields.io/badge/%F0%9F%8E%89_Fabric_stopped_crashing%2C_apology_accepted-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.0 — Forge & Fabric

First release published for both loaders at once. Mostly a hardening release: the Fabric build had two shipping blockers that are now fixed, and both loaders got an optimisation pass. No gameplay balance changes.

## What's New

**Fabric starts again.** 1.2.1's Fabric jar could not load: the damage mixin declared a `CallbackInfoReturnable<Boolean>` callback on a `void` method, so Mixin rejected it, and the declared Fabric Loader version was older than Fabric API requires. Both are fixed, and the Fabric build was verified on a dev server.

## Fixed

*   **Fabric: startup crash.** The `actuallyHurt` mixin declared a `CallbackInfoReturnable<Boolean>` callback on a `void` method, so the injector rejected it and the game failed to load the mod. Both injectors now use `CallbackInfo`.
*   **Fabric: "Incompatible mods".** Fabric API `0.92.12+1.20.1` requires Fabric Loader 0.16.10 or newer, but the build declared `0.15.11` and `fabric.mod.json` asked only for `0.15.0`. Build and metadata now require Loader 0.16.10+.
*   **Fabric:** thrown items (snowballs, eggs) and fireballs are now classified as projectiles, matching Forge.
*   **Fabric:** self-inflicted damage no longer triggers lifesteal.
*   **Both loaders:** the HUD event is kept until both the popup and the heart bounce finish, so a longer bounce is no longer cut short.
*   **Forge:** `onlySelf = false` now actually broadcasts the popup to players within 32 blocks in the same dimension (the option was dead in 1.2.1).

## Added

*   Fabric: `visualOnlySelf` config option, so both loaders expose the same 21 options.

## Changed

*   Fabric: the HUD overlay is a single pass per frame and the "+N" label is formatted once when the heal arrives (previously `String.format` + `Component.literal` ran for every active popup on every frame, and the queue was walked three times).
*   Fabric: config loading strips `//` comments in one pass (was quadratic in file size).
*   Fabric: the mixin no longer boxes a `Float` per damage event.
*   Forge: broadcast heals reuse one packet instance per heal instead of one per viewer.
*   Fabric: removed the empty `ModMessages.register()` no-op.

## Compatibility

*   Minecraft 1.20.1, Forge 47.4.27+, Fabric Loader 0.16.10+ / Fabric API 0.92.12+1.20.1, Java 17.
*   No gameplay balance changes.

---

<details>
<summary>Per-loader notes as published with this release (kept verbatim)</summary>

### Forge 1.3.0

**Loader:** Forge 47.4.27 · **Minecraft:** 1.20.1 · **License:** All Rights Reserved

This is the first release published from the consolidated repository for the Forge build, so it includes the gameplay fixes that landed after 1.2.1 along with the 1.3.0 optimisation pass.

#### Added
- `onlySelf = false` in `[visual]` now actually does something: the heal popup is broadcast to the attacker plus every player within 32 blocks in the same dimension. In 1.2.1 the option was dead — the packet always went to the attacker only.

#### Fixed
- Thrown projectiles (snowballs, eggs, ender pearls) and fireballs now count as projectiles, so the `allowProjectile` gate treats them like arrows and tridents instead of falling through to `allowIndirect`.
- Self-inflicted damage can no longer trigger lifesteal, even from modded damage sources.
- The HUD overlay keeps a heal event alive until *both* the popup and the heart bounce have finished, so a bounce configured longer than the popup is no longer cut short.
- Config comments no longer reference options that do not exist.

#### Changed
- Broadcast heals reuse one packet instance per heal instead of allocating a new one per nearby viewer.
- Version bumped to 1.3.0.

#### Install
1. Install Minecraft Forge 47.4.27 for 1.20.1.
2. Drop `lifesteal-1.3.0-forge.jar` into `.minecraft/mods/`.
3. Give yourself the effect: `/effect give @s lifesteal:lifesteal 300 0`.
4. Tune `config/lifesteal-common.toml`, then restart the world/server.

### Fabric 1.3.0

**Loader:** Fabric Loader 0.16.10+ + Fabric API 0.92.12 · **Minecraft:** 1.20.1 · **License:** All Rights Reserved

#### Fixed
- **Startup crash fixed.** The `actuallyHurt` mixin declared a `CallbackInfoReturnable<Boolean>` callback on a `void` method, so the mixin could not be applied and Fabric refused to load earlier builds. Both injectors now use `CallbackInfo`.
- **Wrong Loader requirement fixed.** Fabric API 0.92.12+1.20.1 requires Fabric Loader 0.16.10 or newer, but the build declared 0.15.11 and the mod metadata asked only for 0.15.0. The game refused to start with "Incompatible mods". The build and `fabric.mod.json` now require Loader 0.16.10+.
- Thrown projectiles and fireballs are classified as projectiles, matching the Forge build.
- Self-inflicted damage can no longer trigger lifesteal.
- The HUD overlay keeps a heal event alive until both the popup and the heart bounce finish, so a longer bounce is no longer cut short.

#### Added
- `visualOnlySelf` config option. With `false`, the popup is broadcast to the attacker plus every player within 32 blocks in the same dimension — the same behaviour the Forge build has.

#### Changed
- HUD overlay rewritten as a single pass per frame with the "+N" label formatted once when the heal arrives. Earlier builds called `String.format` and built a `Component` for every active popup on every frame, and walked the event queue three times per frame.
- Config loading strips `//` comments in one pass. The old code rebuilt the whole file once per line (`reduce` over `String` concatenation), which was quadratic in the file size.
- The mixin no longer boxes a `Float` on every damage event.
- Removed the empty `ModMessages.register()` no-op; the receiver is registered client-side only.
- Version bumped to 1.3.0.

#### Install
1. Install Fabric Loader 0.16.10+ for Minecraft 1.20.1 and Fabric API 0.92.12+1.20.1.
2. Drop `lifesteal-1.3.0-fabric.jar` into `.minecraft/mods/`.
3. Give yourself the effect: `/effect give @s lifesteal:lifesteal 300 0`.
4. Tune `config/lifesteal.json5`, then restart the world/server (or `/reload`).

</details>

## Install

1. Install Minecraft 1.20.1 with Forge 47.4.27+ or Fabric Loader 0.16.10+ (with Fabric API 0.92.12+1.20.1).
2. Drop the matching jar into `.minecraft/mods/`:
   * Forge → `lifesteal-1.3.0-forge.jar`
   * Fabric → `lifesteal-1.3.0-fabric.jar`
3. Give yourself the effect: `/effect give @s lifesteal:lifesteal 300 0`.
