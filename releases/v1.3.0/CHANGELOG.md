![Fun update note](https://img.shields.io/badge/%F0%9F%8E%89_Fabric_stopped_crashing%2C_apology_accepted-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.0 — Forge & Fabric

Fabric loads again. Hardening and performance only, no balance changes.

## Changelog

- **Fixed Fabric startup crash:** the `actuallyHurt` mixin used `CallbackInfoReturnable<Boolean>` on a `void` method, so Mixin rejected it.
- **Fixed "Incompatible mods":** Fabric Loader is now required at 0.16.10+, matching Fabric API 0.92.12.
- **Fixed:** snowballs, eggs and fireballs count as projectiles on Fabric, as on Forge.
- **Fixed:** self-inflicted damage no longer heals on either loader.
- **Fixed:** a heal visual stays until both the popup and the heart bounce finish.
- **Fixed:** `onlySelf = false` now actually broadcasts the popup to players within 32 blocks.
- **Added:** Fabric `visualOnlySelf` option — both loaders expose the same 21 options.
- **Changed:** Fabric overlay is one pass per frame with the "+N" label formatted once; config comments strip in one pass; the mixin no longer boxes a `Float` per hit.
- **Changed:** Forge broadcast reuses one packet per heal instead of one per viewer.

## Downloads

| Minecraft | Loader | File |
|:---|:---|:---|
| 1.20.1 | Forge 47.4.27+ | `lifesteal-1.3.0-forge-1.20.1.jar` |
| 1.20.1 | Fabric Loader 0.16.10+ + API 0.92.12+1.20.1 | `lifesteal-1.3.0-fabric-1.20.1.jar` |

Java 17.

---

Full changelog: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.0  
Source code: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.0  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
