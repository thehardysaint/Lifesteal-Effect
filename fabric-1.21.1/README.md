# Lifesteal Effect (Fabric, Minecraft 1.21.1)

A lightweight, configurable **Lifesteal** status effect for Minecraft **1.21.1 (Fabric)**.

When a player carrying the Lifesteal Effect deals positive damage to a living
entity, the player is healed by a configurable amount based on the effect's
amplifier. Supports melee attacks and player-owned projectiles. All gameplay
values are tunable through a JSON config file.

This is the **Fabric 1.21.1** build of a mod that also ships for Forge and
NeoForge, and for Minecraft 1.12.2, 1.16.5, 1.20.1 and 1.21. Behaviour, config
option names, defaults and accepted ranges are identical across all of them
(only the config file format differs). See the [root README](../README.md) for
the full feature list, version history and FAQ.

## Requirements

| Component     | Version                              |
| ------------- | ------------------------------------ |
| Minecraft     | 1.21.1                                |
| Fabric Loader | >= 0.16.10                            |
| Fabric API    | 0.116.19+1.21.1 (any 0.116.x for 1.21.1) |
| Java          | 21                                    |

This jar loads on Minecraft 1.21.1 only. For 1.21 use the separate
`lifesteal-<version>-fabric-1.21.jar` build.

## Install

1. Install **Fabric Loader** 0.16.10+ for Minecraft 1.21.1.
2. Download **Fabric API** for 1.21.1 and drop it in `mods/`.
3. Drop `lifesteal-<version>-fabric-1.21.1.jar` in `mods/` — install exactly one loader jar.

## Getting the effect

The effect is registered as `lifesteal:lifesteal` and is obtainable with:

```
/effect give @s lifesteal:lifesteal 600 0
```

(amplifier `0` = base heal; higher amplifiers heal more, see the `healMode`
config option). The effect is a marker — it has no vanilla behaviour of its
own; the healing is applied by the mod when you deal damage while the effect
is active.

## Configuration

On first launch the mod writes `config/lifesteal.json5` with defaults. Edit it,
then restart the world/server (or run `/reload`) to apply changes.

The file is a flat JSON object. Key names, defaults and value ranges are the
same as the Forge/NeoForge `config/lifesteal-common.toml`, which nests the same
keys under the `general`, `healing`, `sources`, `limits` and `visual` tables.
The full option table is in the [root README](../README.md#configuration).

Out-of-range values are clamped to the documented bounds and logged, matching
the Forge/NeoForge behaviour. Files from the 1.2.1–1.3.1 Fabric builds that used
`visual`-prefixed keys are still read and migrated on load.

## HUD overlay

On a lifesteal heal the attacker sees, in the top-right corner of their
health-bar row, a bouncing heart and a "+N" HP popup that rises and fades. This
is purely a HUD draw — no potion effect is applied, so the inventory never shows
a "Regeneration" icon.

## Build from source

```bash
./gradlew build
```

Output: `build/libs/lifesteal-<version>-fabric-1.21.1.jar` (the loadable jar) and
`build/libs/lifesteal-<version>-fabric-sources.jar`.

Toolchain: Fabric Loom 1.7.4, Gradle 8.8, JDK 21, Mojang official mappings.

## Architecture notes for 1.20.5+

Minecraft 1.20.5 changed three APIs this mod uses. The 1.21 build therefore
differs from the 1.20.1 Fabric build in exactly these places:

| Concern      | 1.20.1 Fabric                     | 1.21.1 Fabric                                                 |
| ------------ | --------------------------------- | ------------------------------------------------------------- |
| Networking   | `Identifier` + `PacketByteBuf`    | `CustomPacketPayload` + `StreamCodec`, registered with `PayloadTypeRegistry.playS2C()` |
| Hud render   | `HudRenderCallback` (float delta) | `HudRenderCallback` with a `RenderTickCounter`                |
| Effect lookup| `getEffect(MobEffect)`            | `getEffect(Holder<MobEffect>)`, found via `getActiveEffects()` |
| Heart sprite | slice of `textures/gui/icons.png` | `minecraft:hud/heart/full` sprite                             |

Healing, filtering and the mixin damage hook are unchanged.

## License

All Rights Reserved. See the root [LICENSE.md](../LICENSE.md) for full terms.
