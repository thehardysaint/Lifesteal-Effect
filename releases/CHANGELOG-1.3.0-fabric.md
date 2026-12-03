# Lifesteal Effect 1.3.0 — Fabric 1.20.1

**Loader:** Fabric Loader 0.16.10+ + Fabric API 0.92.12 · **Minecraft:** 1.20.1 · **License:** All Rights Reserved

## Fixed
- **Startup crash fixed.** The `actuallyHurt` mixin declared a
  `CallbackInfoReturnable<Boolean>` callback on a `void` method, so the mixin
  could not be applied and Fabric refused to load earlier builds. Both injectors
  now use `CallbackInfo`.
- **Wrong Loader requirement fixed.** Fabric API 0.92.12+1.20.1 requires Fabric
  Loader 0.16.10 or newer, but the build declared 0.15.11 and the mod metadata
  asked only for 0.15.0. The game refused to start with "Incompatible mods".
  The build and `fabric.mod.json` now require Loader 0.16.10+.
- Thrown projectiles and fireballs are classified as projectiles, matching the
  Forge build.
- Self-inflicted damage can no longer trigger lifesteal.
- The HUD overlay keeps a heal event alive until both the popup and the heart
  bounce finish, so a longer bounce is no longer cut short.

## Added
- `visualOnlySelf` config option. With `false`, the popup is broadcast to the
  attacker plus every player within 32 blocks in the same dimension — the same
  behaviour the Forge build has.

## Changed
- HUD overlay rewritten as a single pass per frame with the "+N" label formatted
  once when the heal arrives. Earlier builds called `String.format` and built a
  `Component` for every active popup on every frame, and walked the event queue
  three times per frame.
- Config loading strips `//` comments in one pass. The old code rebuilt the whole
  file once per line (`reduce` over `String` concatenation), which was quadratic
  in the file size.
- The mixin no longer boxes a `Float` on every damage event.
- Removed the empty `ModMessages.register()` no-op; the receiver is registered
  client-side only.
- Version bumped to 1.3.0.

## Install
1. Install Fabric Loader 0.16.10+ for Minecraft 1.20.1 and Fabric API 0.92.12+1.20.1.
2. Drop `lifesteal-1.3.0-fabric.jar` into `.minecraft/mods/`.
3. Give yourself the effect: `/effect give @s lifesteal:lifesteal 300 0`.
4. Tune `config/lifesteal.json5`, then restart the world/server (or `/reload`).
