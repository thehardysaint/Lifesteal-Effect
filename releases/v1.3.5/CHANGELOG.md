![Every loader, every version](https://img.shields.io/badge/%F0%9F%94%A7_Version_pins-ffa200?style=flat-square)

# Lifesteal Effect v1.3.5 — 1.12.2 through 1.21.1, every loader

A safety release. Every jar is rebuilt at 1.3.5, and the 1.21 and 1.21.1 builds can no longer load on each other's game version. No gameplay changes.

## Changelog

- **Fixed:** the 1.21 and 1.21.1 jars accepted each other's version. The loader and Minecraft ranges overlapped (Forge `51.0.33+`, NeoForge `21.0.0+`, Fabric `~1.21`), so a 1.21 jar could start on 1.21.1, or the reverse, and break later at runtime. Each jar now declares exactly one game version: Forge `51.0.33–52`, `52.1.21–53`; NeoForge `21.0.0–21.1.0`, `21.1.0–22.0.0`; Minecraft `1.21`, `1.21.1`; Fabric `>=1.21 <1.21.1`, `>=1.21.1 <1.22`.
- **Fixed:** on Forge 1.21 the HUD layer install now logs a message and stops when the game window is not ready. Before, that case could throw.
- **Changed:** the NeoForge 1.21 config file comments said "Forge". They now say NeoForge.
- **Note:** installs keep the same 21 options, the same defaults, the same ranges and the effect id `lifesteal:lifesteal`. A wrong-version jar now gets Minecraft's normal version error instead of a crash.

## Downloads

| Minecraft | Forge | Fabric | NeoForge |
|:---|:---|:---|:---|
| 1.12.2 | `lifesteal-1.3.5-forge-1.12.2.jar` | — | — |
| 1.16.5 | `lifesteal-1.3.5-forge-1.16.5.jar` | `lifesteal-1.3.5-fabric-1.16.5.jar` | — |
| 1.20.1 | `lifesteal-1.3.5-forge-1.20.1.jar` | `lifesteal-1.3.5-fabric-1.20.1.jar` | `lifesteal-1.3.5-neoforge-1.20.1.jar` |
| 1.21 | `lifesteal-1.3.5-forge-1.21.jar` | `lifesteal-1.3.5-fabric-1.21.jar` | `lifesteal-1.3.5-neoforge-1.21.jar` |
| 1.21.1 | `lifesteal-1.3.5-forge-1.21.1.jar` | `lifesteal-1.3.5-fabric-1.21.1.jar` | `lifesteal-1.3.5-neoforge-1.21.1.jar` |

Java 8 for 1.12.2 and 1.16.5, Java 17 for 1.20.1, Java 21 for 1.21 and 1.21.1. Install exactly one jar, for your own game version.

---

Full changelog and source archives: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.3.5  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
