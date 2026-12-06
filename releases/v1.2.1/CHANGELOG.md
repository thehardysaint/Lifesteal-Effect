# Lifesteal Effect v1.2.1 — Forge & Fabric

The overlay release, and the first Fabric build.

## Changelog

- **Fixed:** the stray Regeneration icon. The visual is now a pure HUD overlay — a bouncing heart and a "+N" popup drawn from a server-to-client packet. The heal itself is unchanged.
- **Added Fabric support**, ported from the Forge build with the same effect, maths, 17 config options and overlay.
- **Forge:** HUD overlay registers through `RegisterGuiOverlaysEvent`, packet sent only to the attacker.
- **Fabric:** hooks `LivingEntity#actuallyHurt` with a Mixin (HEAD + TAIL) for the real post-armor damage; config is `config/lifesteal.json5`.

## Known issue

The Fabric 1.2.1 jar does not load: its mixin declares the wrong callback type, and it asks for an older Fabric Loader than Fabric API requires. Use 1.3.0 or newer on Fabric.

## Downloads

| Minecraft | Loader | File |
|:---|:---|:---|
| 1.20.1 | Forge 47.4.27+ | `lifesteal-1.2.1-forge-1.20.1.jar` |
| 1.20.1 | Fabric Loader 0.15+ | `lifesteal-1.2.1-fabric-1.20.1.jar` |

Java 17.

---

Full changelog: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.2.1  
Source code: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.2.1  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
