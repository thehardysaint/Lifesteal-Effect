![Now on 1.21 and 1.21.1](https://img.shields.io/badge/%F0%9F%8C%B1_Now_on_1.21_and_1.21.1-1bd96a?style=flat-square)

# Lifesteal Effect v1.3.4 — 1.12.2 through 1.21.1, every loader

The effect moves to Minecraft 1.21 and 1.21.1 on Forge, Fabric and NeoForge. This release re-publishes 1.12.2, 1.16.5 and 1.20.1 too, so all twelve jars sit on one page.

## Changelog

- **Added Minecraft 1.21** (Forge 51.0.33+, Fabric Loader 0.16.10+ with Fabric API 0.102.0+1.21, NeoForge 21.0.167+, Java 21): the same effect, maths, 21 options and overlay, ported to the 1.20.5+ payload, GUI-layer and effect-holder APIs.
- **Added Minecraft 1.21.1** (Forge 52.1.21+, Fabric API 0.116.19+1.21.1, NeoForge 21.1.268+, Java 21): a second build for the 1.21 line.
- **Changed:** the heal notification now travels as a typed payload, and the HUD heart asks the game for its `hud/heart/full` sprite. Both are required on 1.20.5+ and are invisible in play.
- **Changed:** every jar on the page carries its game version — `lifesteal-1.3.4-<loader>-<mc>.jar` — so no file can be mistaken for another version.
- **Note:** Minecraft has no 1.21.0 release. The 1.21 line ships as 1.21 and 1.21.1.

## Downloads

| Minecraft | Forge | Fabric | NeoForge |
|:---|:---|:---|:---|
| 1.12.2 | `lifesteal-1.3.4-forge-1.12.2.jar` | — | — |
| 1.16.5 | `lifesteal-1.3.4-forge-1.16.5.jar` | `lifesteal-1.3.4-fabric-1.16.5.jar` | — |
| 1.20.1 | `lifesteal-1.3.4-forge-1.20.1.jar` | `lifesteal-1.3.4-fabric-1.20.1.jar` | `lifesteal-1.3.4-neoforge-1.20.1.jar` |
| 1.21 | `lifesteal-1.3.4-forge-1.21.jar` | `lifesteal-1.3.4-fabric-1.21.jar` | `lifesteal-1.3.4-neoforge-1.21.jar` |
| 1.21.1 | `lifesteal-1.3.4-forge-1.21.1.jar` | `lifesteal-1.3.4-fabric-1.21.1.jar` | `lifesteal-1.3.4-neoforge-1.21.1.jar` |

Java 8 for 1.12.2 and 1.16.5, Java 17 for 1.20.1, Java 21 for 1.21 and 1.21.1. Install exactly one jar.

---

Full changelog and source archives: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.4  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
