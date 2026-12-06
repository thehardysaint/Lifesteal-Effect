![Fun update note](https://img.shields.io/badge/%F0%9F%A4%9D_Three_loaders%2C_one_config%2C_zero_drift-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.2 — Forge, Fabric & NeoForge

A parity release: the three loaders now read the same config keys with the same ranges.

## Changelog

- **Changed:** Fabric uses the same option names as `config/lifesteal-common.toml`. Existing `visual…` keys are still read and migrated on load, so no config is reset.
- **Fixed:** Fabric silently accepted out-of-range values; it now clamps them exactly like Forge and NeoForge and logs the correction.
- **Fixed:** a `0xFF0000` hex colour no longer makes the Fabric config unparseable and resets every option.
- **Fixed:** an unreadable Fabric config is kept as `config/lifesteal.json5.broken` instead of being overwritten.
- **Fixed:** nested damage could overwrite the pre-hit health snapshot in the Fabric mixin; it is now per-instance.
- **Fixed:** the Forge and NeoForge jars now ship `LICENSE.md`, as the Fabric jar already did.
- **Fixed:** the Fabric overlay clears queued popups on `overlayEnabled = false`, matching Forge.

## Downloads

| Minecraft | Loader | File |
|:---|:---|:---|
| 1.20.1 | Forge 47.4.27+ | `lifesteal-1.3.2-forge-1.20.1.jar` |
| 1.20.1 | Fabric Loader 0.16.10+ + API 0.92.12+1.20.1 | `lifesteal-1.3.2-fabric-1.20.1.jar` |
| 1.20.1 | NeoForge 47.1.106+ | `lifesteal-1.3.2-neoforge-1.20.1.jar` |

Java 17. Upgrading from 1.3.1 needs no action.

---

Full changelog: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.2  
Source code: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.2  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
