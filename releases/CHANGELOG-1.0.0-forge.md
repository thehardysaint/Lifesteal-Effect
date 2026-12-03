# Lifesteal Effect — Changelog (Forge)

## 1.0.0 — 2026-11-30

**What you see is what's in the jar.** This entry describes the actual contents
of `lifesteal-1.0.0-forge.jar` (7,057 bytes, built 2026-11-30 17:47 +05:00), the
original release. Verified by inspecting the compiled classes, `META-INF/mods.toml`,
the manifest and the bundled assets.

> **Source note:** the 1.0.0 source tree predates the project's git history (the
> first commit `b3127d5` on 2026-12-01 02:10 contains no source). No source zip
> ships for this version — only the jar, which is the authoritative artifact.
> The class list and behaviour below are reconstructed from the jar itself.

### Target

- Minecraft **1.20.1**
- Forge **47.4.27+** (mods.toml `loaderVersion = "[47,)"`, `forge` dep `"[47.4.27,)"`, MC dep `"[1.20.1,1.20.2)"`)
- Java 17

### What's in the jar (compiled classes — verified)

```
com/hardysaint/lifesteal/LifestealMod.class          910 B
com/hardysaint/lifesteal/effect/LifestealEffect.class  543 B
com/hardysaint/lifesteal/effect/ModEffects.class    2030 B
com/hardysaint/lifesteal/event/LifestealEvents.class 2529 B
```

4 classes, no `config/` package, no `client/` package, no `network/` package.
Assets: `icon.png` (absent — no `logoFile` in mods.toml),
`assets/lifesteal/lang/en_us.json` (`{"effect.lifesteal.lifesteal": "Lifesteal"}` —
note the display name is **"Lifesteal"**, not "Lifesteal Effect"),
`assets/lifesteal/textures/mob_effect/lifesteal.png` (870 B), `pack.mcmeta`
(`pack_format: 15`, description `"Lifesteal mod resources"`).

### What it did

The original, minimal implementation:

- **Effect:** `lifesteal:lifesteal`, registered via `DeferredRegister` on the
  mod event bus. Display name "Lifesteal". Category `BENEFICIAL`.
- **Heal trigger:** `@SubscribeEvent` on `LivingDamageEvent`. When a `Player`
  with the lifesteal effect deals damage to a `LivingEntity`, the player is
  healed.
- **Heal amount:** flat — `amplifier + 1` HP per hit (amplifier 0 = 1 HP / half
  a heart, amplifier 1 = 2 HP, etc.). Hardcoded, no config.
- **No filtering:** melee, projectiles, thorns — anything caused by the player
  triggered lifesteal. No boss/player blacklist. No damage threshold.
- **No caps:** heal was not clamped to missing health (overheal possible),
  no per-hit cap, no amplifier cap.
- **No visual feedback** beyond the vanilla health bar filling up.

The `LifestealEvents.class` is 2,529 B — roughly half the size of the 1.1.0
version (4,870 B), reflecting the absence of source/target filtering and
configurable heal modes. `LifestealMod.class` at 910 B is the smallest of any
version (no config registration, no networking setup).

### Getting the effect

```
/effect give @s lifesteal:lifesteal 600 0
```

### Files

- `lifesteal-1.0.0-forge.jar` — the loadable mod (drop in `mods/`).
- **No source zip** — predates git history. The jar is the canonical artifact.
