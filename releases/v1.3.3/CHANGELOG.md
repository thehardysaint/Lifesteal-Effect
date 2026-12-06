![Fun update note](https://img.shields.io/badge/%F0%9F%A7%AE_Now_on_1.12.2%2C_1.16.5_and_1.20.1-FFD700?style=flat-square&labelColor=FFD700&color=FFD700)

# Lifesteal Effect v1.3.3 — 1.12.2, 1.16.5 and 1.20.1

The effect travels back in time: Minecraft 1.12.2 and 1.16.5 join 1.20.1, with the same effect, maths, 21 options and overlay.

## Changelog

- **Added Minecraft 1.12.2 (Forge 14.23.5.2847+, Java 8):** effect registered as a `Potion`, heal from `LivingDamageEvent`, overlay from `RenderGameOverlayEvent.Post`, config in `config/lifesteal.cfg`. 1.12.2 has no per-effect icons, so the effect uses a vanilla atlas cell; config is read at startup.
- **Added Minecraft 1.16.5 (Forge 36.2.39+ and Fabric Loader 0.14+, Java 8):** same hooks as 1.20.1, config in `lifesteal-common.toml` / `lifesteal.json5` with identical keys and ranges.
- **Changed:** every jar carries its game version — `lifesteal-<version>-<loader>-<mc>.jar` — including 1.20.1, which no longer ships without a suffix.
- **Changed:** CI builds all six module/loader/version combinations with the JDK each toolchain needs.

## Downloads

| Minecraft | Loader | File |
|:---|:---|:---|
| 1.12.2 | Forge 14.23.5.2847+ | `lifesteal-1.3.3-forge-1.12.2.jar` |
| 1.16.5 | Forge 36.2.39+ | `lifesteal-1.3.3-forge-1.16.5.jar` |
| 1.16.5 | Fabric Loader 0.14+ + API 0.42.0+1.16 | `lifesteal-1.3.3-fabric-1.16.5.jar` |
| 1.20.1 | Forge 47.4.27+ | `lifesteal-1.3.3-forge-1.20.1.jar` |
| 1.20.1 | Fabric Loader 0.16.10+ + API 0.92.12+1.20.1 | `lifesteal-1.3.3-fabric-1.20.1.jar` |
| 1.20.1 | NeoForge 47.1.106+ | `lifesteal-1.3.3-neoforge-1.20.1.jar` |

Java 8 for 1.12.2 and 1.16.5, Java 17 for 1.20.1. Install one jar, not two.

## Usage

```mcfunction
# 1.20.1 / 1.16.5
/effect give @s lifesteal:lifesteal 6000 1

# 1.12.2
/effect @s lifesteal 600 1
```

---

Full changelog: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.3  
Source code: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.3  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
