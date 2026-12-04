# Lifesteal Effect — Changelog (Forge)

## 1.2.0 — 2026-12-01

**What you see is what's in the jar.** This entry describes the actual contents
of `lifesteal-1.2.0-forge.jar` (20,565 bytes, built 2026-12-01 04:56), verified
against the jar's compiled classes, `mods.toml`, manifest, assets, and the
committed source tree at git `fb3fc21` (5 java files — same class count as 1.1.0,
but `LifestealConfig` and `LifestealEvents` grew substantially).

### Target

- Minecraft **1.20.1** · Forge **47.4.27+** · Java 17

### Added (vs 1.1.0)

- **Heart-bounce visual** — golden-apple-style heart wobble on every lifesteal
  heal, the same bounce natural hunger-regen produces.
- **Visual Regeneration effect** — a brief, hidden `Regeneration` potion effect
  applied to the attacker on lifesteal, purely so the HUD hearts flash. Kept
  short enough (default 40 ticks / 2s, amplifier 0) that vanilla's 50-tick
  regen threshold never fires an actual heal tick — it's cosmetic only.
- **Visual Absorption effect** (off by default) — optional gold hearts
  (`Absorption`) for a golden-apple feel. Vanilla-capped at 16 HP.
- **6 new config options** under a new `[visual]` section.

> **Heads-up (reverted in 1.2.1):** the Regeneration approach had a side effect
> — a stray "Regeneration" potion icon appeared in the player's inventory. The
> 1.2.1 hotfix replaced this with a pure HUD overlay (no potion effect), so the
> icon no longer appears. This 1.2.0 jar is kept as the historical record.

### What's in the jar (compiled classes — verified)

```
com/hardysaint/lifesteal/LifestealMod.class                    1515 B
com/hardysaint/lifesteal/config/LifestealConfig$HealMode.class 1332 B
com/hardysaint/lifesteal/config/LifestealConfig.class          8813 B  (was 6337 in 1.1.0)
com/hardysaint/lifesteal/effect/LifestealEffect.class           543 B
com/hardysaint/lifesteal/effect/ModEffects.class              2030 B
com/hardysaint/lifesteal/event/LifestealEvents.class          5772 B  (was 4870 in 1.1.0)
```

Still 6 classes, same package layout as 1.1.0 — no new classes, but
`LifestealConfig` grew ~2.5 KB (6 new options) and `LifestealEvents` grew ~0.9 KB
(the regen/absorption application logic + the "don't overwrite stronger regen"
guard). No `client/` or `network/` packages yet.

### How the visual worked (verified in source)

In `LifestealEvents.onLivingDamage`, after the heal was applied:

1. **Regeneration guard:** read the attacker's existing `Regeneration` effect.
   Only (re)apply the short visual blip if the player has no regen, or the
   existing one would expire sooner — so a real golden apple or beacon regen is
   never overwritten or refreshed forever on rapid hits.
2. **Regeneration apply:** `attacker.addEffect(new MobEffectInstance(MobEffects.REGENERATION, visualRegenDuration, visualRegenAmplifier, false, visualRegenParticles, false))`. Ambient + visible-particles flags driven by config.
3. **Absorption apply** (if `visualAbsorptionEnabled`): `Absorption` for 200
   ticks (10s, vanilla golden-apple length), amplifier `(amount/4) - 1` so each
   level grants +4 HP, clamped to 1–16 HP.

### Config (`config/lifesteal-common.toml`, 19 options — 6 new)

New `[visual]` section (6 options), all other sections unchanged from 1.1.0:

```toml
[visual]
  visualRegenEnabled = true         # toggle the hidden regen blip
  visualRegenDuration = 40          # ticks (1–1200); <50 = cosmetic only
  visualRegenAmplifier = 0          # 0–255
  visualRegenParticles = false      # show regen sparkle particles
  visualAbsorptionEnabled = false   # toggle gold hearts
  visualAbsorptionAmount = 4        # HP (1–16)
```

### Files

- `lifesteal-1.2.0-forge.jar` — the loadable mod.
- `lifesteal-1.2.0-forge-src.zip` — full source tree (`LifestealEffect/`), 5 java files, buildable with `./gradlew build`.
