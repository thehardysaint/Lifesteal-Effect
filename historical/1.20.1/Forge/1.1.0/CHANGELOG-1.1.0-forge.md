# Lifesteal Effect — Changelog (Forge)

## 1.1.0 — 2026-12-01

**What you see is what's in the jar.** This entry describes the actual contents
of `lifesteal-1.1.0-forge.jar` (19,045 bytes, built 2026-12-01 03:31), verified
against the jar's compiled classes, `mods.toml`, manifest, assets, and the
committed source tree at git `3c4735e` (5 java files).

### Target

- Minecraft **1.20.1** · Forge **47.4.27+** · Java 17

### Added (vs 1.0.0)

- **Forge config file** (`config/lifesteal-common.toml`) — 13 tunable options
  across 4 sections. The entire healing pipeline is now data-driven.
- **Two heal modes** via `healMode`: `FLAT` (1.0.0 behaviour, backward compatible)
  and `LINEAR` (`healBaseAmount + amplifier × healPerAmplifier`).
- **Damage-percentage bonus** — `healPercentageOfDamage` adds a fraction of the
  damage dealt on top of the base heal.
- **Heal caps** — `maxHealPerHit` (per-hit hard cap), `amplifierCap` (clamps
  the effect amplifier 0–255 before computing the heal),
  `minDamageToTrigger` (damage floor below which lifesteal doesn't fire).
- **Source filtering** — `allowProjectile` (arrows/tridents/mob projectiles),
  `allowIndirect` (thorns, player-caused fire, TNT, etc.). Melee is always allowed.
- **Target filtering** — `blacklistPlayers` (skip PvP), `blacklistBosses`
  (skip Ender Dragon / Wither / Elder Guardian, via `instanceof`).
- **No-overheal** — `respectMaxHealth` clamps the heal to the attacker's missing HP.
- **Display name** renamed from "Lifesteal" → **"Lifesteal Effect"** (lang key
  unchanged: `effect.lifesteal.lifesteal`).
- **Mod icon** — `icon.png` (6709 B) added, referenced via `logoFile` in mods.toml.

### What's in the jar (compiled classes — verified)

```
com/hardysaint/lifesteal/LifestealMod.class                   1515 B
com/hardysaint/lifesteal/config/LifestealConfig$HealMode.class 1332 B
com/hardysaint/lifesteal/config/LifestealConfig.class          6337 B
com/hardysaint/lifesteal/effect/LifestealEffect.class           543 B
com/hardysaint/lifesteal/effect/ModEffects.class              2030 B
com/hardysaint/lifesteal/event/LifestealEvents.class          4870 B
```

6 classes (up from 4 in 1.0.0 — the new `config/` package adds
`LifestealConfig` + the `HealMode` enum). Still no `client/` or `network/`
packages — those arrive in 1.2.1. `LifestealEvents.class` nearly doubles to
4,870 B, reflecting the added source/target filtering logic.

### How it works

| Concern | Implementation |
| --- | --- |
| Damage hook | `@SubscribeEvent` on `LivingDamageEvent`, reads `event.getAmount()` (post-armor/post-potion). |
| Attacker | `source.getEntity()` must be a server-side, alive `Player`. |
| Source filter | Melee (`PLAYER_ATTACK`) always; projectiles (`ARROW`/`TRIDENT`/`MOB_PROJECTILE`) gated by `allowProjectile`; other indirect gated by `allowIndirect`. |
| Target filter | `blacklistPlayers` skips `Player` targets; `blacklistBosses` skips Ender Dragon / Wither / Elder Guardian. |
| Heal math | `FLAT`: amp 0 → `healBaseAmount`, amp N>0 → N. `LINEAR`: `healBaseAmount + amp × healPerAmplifier`. Plus optional `healPercentageOfDamage × damage`. |
| Caps | `amplifierCap` (0–255) before math; `maxHealPerHit` hard cap; `respectMaxHealth` clamps to missing HP. |

### Config (`config/lifesteal-common.toml`, 13 options)

```toml
[general]
  enabled = true

[healing]
  healMode = FLAT                  # FLAT | LINEAR
  healBaseAmount = 0.5
  healPerAmplifier = 1.0           # LINEAR only
  healPercentageOfDamage = 0.0
  maxHealPerHit = 0.0              # 0 = uncapped
  amplifierCap = 255
  minDamageToTrigger = 0.0

[sources]
  allowProjectile = true
  allowIndirect = true
  blacklistBosses = false
  blacklistPlayers = false

[limits]
  respectMaxHealth = true
```

### Files

- `lifesteal-1.1.0-forge.jar` — the loadable mod.
- `lifesteal-1.1.0-forge-src.zip` — full source tree (`LifestealEffect/`), 5 java files, buildable with `./gradlew build`.
