# Lifesteal Effect (Fabric)

A lightweight, configurable **Lifesteal** status effect for Minecraft **1.20.1 (Fabric)**.

When a player carrying the Lifesteal Effect deals positive damage to a living
entity, the player is healed by a configurable amount based on the effect's
amplifier. Supports melee attacks and player-owned projectiles. All gameplay
values are tunable through a JSON config file.

This is the **Fabric** port of the Forge 1.2.1 build. The behaviour, config
options and defaults are identical between the two loaders; only the config
file format differs (Forge: `config/lifesteal-common.toml`; Fabric:
`config/lifesteal.json5`).

## Requirements

| Component        | Version              |
| ---------------- | -------------------- |
| Minecraft        | 1.20.1               |
| Fabric Loader    | >= 0.15.0            |
| Fabric API       | any (recommended latest for 1.20.1: `0.92.x`) |
| Java             | 17+                  |

## Install

1. Install **Fabric Loader** for Minecraft 1.20.1.
2. Download **Fabric API** for 1.20.1 and drop it in `mods/`.
3. Drop `lifesteal-1.2.1-fabric.jar` in `mods/`.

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

| Section    | Option                      | Default | Meaning |
| ---------- | --------------------------- | ------- | ------- |
| general    | `enabled`                   | `true`  | Master toggle. |
| healing    | `healMode`                  | `FLAT`  | `FLAT` (amp 0 → base, amp N → N) or `LINEAR` (heal = base + amp × perAmplifier). |
| healing    | `healBaseAmount`            | `0.5`   | Base heal (HP; 1 HP = half a heart). |
| healing    | `healPerAmplifier`          | `1.0`   | LINEAR only: extra heal per amplifier. |
| healing    | `healPercentageOfDamage`    | `0.0`   | Bonus heal = this fraction of damage dealt. |
| healing    | `maxHealPerHit`             | `0.0`   | Hard cap per hit (0 = uncapped). |
| healing    | `amplifierCap`              | `255`   | Clamp amplifier before computing heal. |
| healing    | `minDamageToTrigger`        | `0.0`   | Damage below this does not trigger lifesteal. |
| sources    | `allowProjectile`           | `true`  | Allow arrows/tridents/mob projectiles. |
| sources    | `allowIndirect`             | `true`  | Allow thorns/TNT/etc. |
| sources    | `blacklistBosses`           | `false` | Skip Ender Dragon / Wither / Elder Guardian. |
| sources    | `blacklistPlayers`          | `false` | Skip other players (PvP). |
| limits     | `respectMaxHealth`          | `true`  | Clamp heal to missing health (no overheal). |
| visual     | `visualOverlayEnabled`      | `true`  | Master toggle for the HUD overlay. |
| visual     | `visualPopupColor`          | `0xFF0000` | RGB int for the "+N" popup (red default). |
| visual     | `visualPopupDurationTicks`  | `40`    | How long the popup lasts (20 t = 1 s). |
| visual     | `visualPopupRisePixels`     | `16.0`  | Pixels the popup rises + fades. |
| visual     | `visualHeartBounceEnabled`  | `true`  | Heart-bounce on heal (like hunger regen). |
| visual     | `visualHeartBounceDurationTicks` | `10` | Heart-bounce duration. |
| visual     | `visualPopupShowDecimal`    | `false` | Show `+0.5` instead of `+1`. |

> The Forge 1.2.1 build had a `visualOnlySelf` option that was dead code
> (the packet was already sent only to the attacker, so the flag did
> nothing). It is intentionally omitted here.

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

Output: `build/libs/lifesteal-fabric-1.2.1.jar` (the loadable jar) and
`build/libs/lifesteal-fabric-1.2.1-sources.jar` (sources).

Toolchain: Fabric Loom 1.6.11, Gradle 8.8, JDK 17+, Mojang official mappings.

## Architecture (Fabric vs Forge)

| Concern              | Forge 1.2.1                                | Fabric 1.2.1                                        |
| -------------------- | ------------------------------------------ | --------------------------------------------------- |
| Effect registration  | `DeferredRegister` on the mod event bus    | `Registry.register(BuiltInRegistries.MOB_EFFECT)`  |
| Damage hook          | `@SubscribeEvent LivingDamageEvent`        | Mixin `@Inject` on `LivingEntity#actuallyHurt`     |
| Damage semantics     | `event.getAmount()` (final post-armor)     | `healthBefore - healthAfter` across `actuallyHurt` |
| Config               | `ForgeConfigSpec` → `config/lifesteal-common.toml` | Gson → `config/lifesteal.json5`             |
| Networking           | `SimpleChannel` + `LifestealHealPacket`    | `ServerPlayNetworking` / `ClientPlayNetworking`    |
| HUD overlay          | `RegisterGuiOverlaysEvent` + `GuiGraphics` | `HudRenderCallback` + `GuiGraphics`                |
| Dist safety          | `FMLEnvironment.dist == Dist.CLIENT` guard | `client` entrypoint (Fabric loads it only on client) |

The healing/filtering logic in `LifestealEvents` is byte-for-byte identical
between the two builds; only the call site differs.

## License

All Rights Reserved. See the root [LICENSE.md](../LICENSE.md) for full terms.
