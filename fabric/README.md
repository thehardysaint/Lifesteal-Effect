# Lifesteal Effect (Fabric)

A lightweight, configurable **Lifesteal** status effect for Minecraft **1.20.1 (Fabric)**.

When a player carrying the Lifesteal Effect deals positive damage to a living
entity, the player is healed by a configurable amount based on the effect's
amplifier. Supports melee attacks and player-owned projectiles. All gameplay
values are tunable through a JSON config file.

This is the **Fabric** build of a mod that also ships for Forge and NeoForge.
Behaviour, config option names, defaults and accepted ranges are identical
across the three loaders (only the config file format differs). See the
[root README](../README.md) for the full feature list, version history and FAQ.

## Requirements

| Component     | Version                                        |
| ------------- | ---------------------------------------------- |
| Minecraft     | 1.20.1                                          |
| Fabric Loader | >= 0.16.10                                      |
| Fabric API    | 0.92.12+1.20.1 (any 0.92.x for 1.20.1)          |
| Java          | 17                                              |

Fabric Loader 0.16.10 is a hard minimum: Fabric API 0.92.12 refuses to start on
anything older.

## Install

1. Install **Fabric Loader** 0.16.10+ for Minecraft 1.20.1.
2. Download **Fabric API** for 1.20.1 and drop it in `mods/`.
3. Drop `lifesteal-<version>-fabric-1.20.1.jar` in `mods/` — install exactly one loader jar.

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

On first launch the mod writes `config/lifesteal.json5` with defaults.
Edit it, then restart the world/server (or run `/reload`) to apply changes.

The file is a flat JSON object. Key names, defaults and value ranges are the
same as the Forge/NeoForge `config/lifesteal-common.toml`, which nests the same
keys under the tables below.

| Section    | Option                      | Default | Meaning |
| ---------- | --------------------------- | ------- | ------- |
| general    | `enabled`                   | `true`  | Master toggle. |
| healing    | `healMode`                  | `FLAT`  | `FLAT` (amp 0 → base, amp N → N) or `LINEAR` (heal = base + amp × perAmplifier). |
| healing    | `healBaseAmount`            | `0.5`   | Base heal (HP; 1 HP = half a heart). Range 0+. |
| healing    | `healPerAmplifier`          | `1.0`   | LINEAR only: extra heal per amplifier. Range 0+. |
| healing    | `healPercentageOfDamage`    | `0.0`   | Bonus heal = this fraction of damage dealt. Range 0–1. |
| healing    | `maxHealPerHit`             | `0.0`   | Hard cap per hit (0 = uncapped). Range 0+. |
| healing    | `amplifierCap`              | `255`   | Clamp amplifier before computing heal. Range 0–255. |
| healing    | `minDamageToTrigger`        | `0.0`   | Damage below this does not trigger lifesteal. Range 0+. |
| sources    | `allowProjectile`           | `true`  | Allow arrows/tridents/mob projectiles. |
| sources    | `allowIndirect`             | `true`  | Allow thorns/TNT/etc. |
| sources    | `blacklistBosses`           | `false` | Skip Ender Dragon / Wither / Elder Guardian. |
| sources    | `blacklistPlayers`          | `false` | Skip other players (PvP). |
| limits     | `respectMaxHealth`          | `true`  | Clamp heal to missing health (no overheal). |
| visual     | `overlayEnabled`            | `true`  | Master toggle for the HUD overlay. |
| visual     | `popupColor`                | `0xFF0000` | RGB int for the "+N" popup (red default). Range 0x000000–0xFFFFFF. |
| visual     | `popupDurationTicks`        | `40`    | How long the popup lasts (20 t = 1 s). Range 10–200. |
| visual     | `popupRisePixels`           | `16.0`  | Pixels the popup rises + fades. Range 0–64. |
| visual     | `heartBounceEnabled`        | `true`  | Heart-bounce on heal (like hunger regen). |
| visual     | `heartBounceDurationTicks`  | `10`    | Heart-bounce duration. Range 2–60. |
| visual     | `popupShowDecimal`          | `false` | Show `+0.5` instead of `+1`. |
| visual     | `onlySelf`                  | `true`  | `false` also shows the popup to players within 32 blocks in the same dimension. |

Out-of-range values are clamped to the bound above and logged, matching the
Forge/NeoForge behaviour.

> **Upgrading from 1.2.1–1.3.1:** those Fabric builds wrote `visual`-prefixed
> keys (`visualOverlayEnabled`, `visualPopupColor`, …). They are still read and
> renamed to the canonical names on load, so your tuning is preserved.

## HUD overlay

On a lifesteal heal the attacker sees, in the top-right corner of their
health-bar row:

- a **bouncing heart** icon (the same wobble natural hunger-regen gives), and
- a **"+N"** HP popup that rises a few pixels and fades out.

This is purely a HUD draw — **no potion effect is applied**, so the player's
inventory never shows a "Regeneration" icon. The actual heal already happened
server-side; the overlay just makes it feel good to land.

## Build from source

```bash
./gradlew build
```

Output: `build/libs/lifesteal-<version>-fabric-1.20.1.jar` (the loadable jar) and
`build/libs/lifesteal-<version>-fabric-sources.jar` (sources).

Toolchain: Fabric Loom 1.6.11, Gradle 8.8, JDK 17+, Mojang official mappings.

## Architecture (Fabric vs Forge/NeoForge)

| Concern              | Forge / NeoForge                              | Fabric                                              |
| -------------------- | --------------------------------------------- | --------------------------------------------------- |
| Effect registration  | `DeferredRegister` on the mod event bus        | `Registry.register(BuiltInRegistries.MOB_EFFECT)`   |
| Damage hook          | `@SubscribeEvent LivingDamageEvent` (LOWEST)   | Mixin `@Inject` on `LivingEntity#actuallyHurt`      |
| Damage semantics     | `event.getAmount()` (final post-armor)         | `healthBefore - healthAfter` across `actuallyHurt`  |
| Config               | `ForgeConfigSpec` → `config/lifesteal-common.toml` | Gson → `config/lifesteal.json5`                 |
| Networking           | `SimpleChannel` + `LifestealHealPacket`        | `ServerPlayNetworking` / `ClientPlayNetworking`     |
| HUD overlay          | `RegisterGuiOverlaysEvent` + `GuiGraphics`     | `HudRenderCallback` + `GuiGraphics`                 |
| Dist safety          | `FMLEnvironment.dist == Dist.CLIENT` guard     | `client` entrypoint (Fabric loads it only on client) |

The healing/filtering logic in `LifestealEvents` is identical on all three
loaders; only the damage-hook call site differs.

The one intentional gameplay difference: Forge/NeoForge read the damage
*before* it is applied to health, while Fabric reads the health actually lost.
They only diverge on a killing blow that overkills (Forge would compute a
percentage heal from the full damage number, Fabric from the remaining health).

## License

All Rights Reserved. See the root [LICENSE.md](../LICENSE.md) for full terms.
