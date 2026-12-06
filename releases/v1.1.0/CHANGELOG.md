# Lifesteal Effect v1.1.0 — Forge

The healing became configurable: one TOML file, two heal modes, and the filtering you still use today.

## Changelog

- **Added config** (`config/lifesteal-common.toml`): 13 options across `general`, `healing`, `sources`, `limits`.
- **Added heal modes:** `FLAT` (1.0.0 behaviour) and `LINEAR` (`healBaseAmount + amplifier × healPerAmplifier`).
- **Added damage bonus:** `healPercentageOfDamage` heals a fraction of the damage dealt.
- **Added caps:** `maxHealPerHit`, `amplifierCap`, `minDamageToTrigger`.
- **Added filtering:** `allowProjectile`, `allowIndirect`, `blacklistPlayers`, `blacklistBosses`.
- **Added no-overheal:** `respectMaxHealth` clamps the heal to missing HP.
- **Changed:** effect name is now "Lifesteal Effect"; the mod ships an icon.

## Download

| Minecraft | Loader | File |
|:---|:---|:---|
| 1.20.1 | Forge 47.4.27+ | `lifesteal-1.1.0-forge-1.20.1.jar` |

Java 17.

---

Full changelog: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.1.0  
Source code: https://github.com/thehardysaint/Lifesteal-Effect/tree/main/releases/v1.1.0  
All releases: https://github.com/thehardysaint/Lifesteal-Effect/releases
