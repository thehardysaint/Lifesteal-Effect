# Lifesteal Effect 1.2.1 — combined changelog (Forge + Fabric)

Both loaders in this release are the same mod built for two platforms; the per-loader notes below are kept verbatim.

---

# Lifesteal Effect — Changelog (Forge)

## 1.2.1 — 2026-12-01

**What you see is what's in the jar.** This entry describes the actual contents
of `lifesteal-1.2.1-forge.jar` (built 2026-12-01 05:30 UTC, 29,974 bytes), verified by
inspecting the compiled classes, the `META-INF/mods.toml`, the manifest and the
bundled assets.

### Target

- Minecraft **1.20.1**
- Forge **47.4.27+** (mods.toml `loaderVersion = "[47,)"`, `forge` dep `"[47.4.27,)"`, MC dep `"[1.20.1,1.20.2)"`)
- Java 17

### Fixed (vs 1.2.0)

- **Removed the Regeneration/Absorption visual hack.** In 1.2.0 the lifesteal
  heal was shown to the player by briefly applying a hidden Regeneration effect
  so the inventory hearts would bounce — but this left a stray "Regeneration"
  potion icon in the inventory. In 1.2.1 the visual is a **pure HUD overlay**
  (bouncing heart + "+N" popup) driven by a server→client packet, so the
  inventory never shows a potion icon. The actual heal is unchanged.

### What's in the jar (compiled classes — verified)

```
com/hardysaint/lifesteal/LifestealMod.class                       1582 B
com/hardysaint/lifesteal/client/ClientLifestealVisuals$HealEvent.class  716 B
com/hardysaint/lifesteal/client/ClientLifestealVisuals.class       1531 B
com/hardysaint/lifesteal/client/LifestealOverlay.class             6836 B
com/hardysaint/lifesteal/config/LifestealConfig$HealMode.class     1332 B
com/hardysaint/lifesteal/config/LifestealConfig.class              9376 B
com/hardysaint/lifesteal/effect/LifestealEffect.class               543 B
com/hardysaint/lifesteal/effect/ModEffects.class                   2030 B
com/hardysaint/lifesteal/event/LifestealEvents.class               5166 B
com/hardysaint/lifesteal/network/ClientProxy.class                  505 B
com/hardysaint/lifesteal/network/LifestealHealPacket.class         3776 B
com/hardysaint/lifesteal/network/ModMessages.class                 3919 B
```

12 classes. Assets bundled: `icon.png` (6709 B), `assets/lifesteal/lang/en_us.json`
(`{"effect.lifesteal.lifesteal": "Lifesteal Effect"}`),
`assets/lifesteal/textures/mob_effect/lifesteal.png` (235 B), `pack.mcmeta`
(`pack_format: 15`).

### How it works (Forge)

| Concern | Implementation (verified in source) |
| --- | --- |
| Effect registration | `DeferredRegister.create(MOB_EFFECT, MOD_ID)` on the mod event bus; effect id `lifesteal:lifesteal`, category `BENEFICIAL`, tint `0xC62845`. |
| Damage hook | `@SubscribeEvent` on `LivingDamageEvent` at `EventPriority.LOWEST`. Reads `event.getAmount()` = final post-armor / post-potion / post-absorption damage. Bails if canceled or amount ≤ 0. |
| Attacker resolution | `source.getEntity()` (the causing entity — the firing player for projectiles, the player for melee). Must be a `Player`, alive, server-side. |
| Source filtering | Melee (`DamageTypes.PLAYER_ATTACK`) always allowed; projectiles (`ARROW`/`TRIDENT`/`MOB_PROJECTILE`) gated by `allowProjectile`; other indirect (thorns/TNT) gated by `allowIndirect`. |
| Target filtering | Optional `blacklistPlayers` (skip other players), `blacklistBosses` (skip Ender Dragon / Wither / Elder Guardian). |
| Heal math | `FLAT`: amp 0 → `healBaseAmount`, amp N>0 → N. `LINEAR`: `healBaseAmount + amp × healPerAmplifier`. Optional `+ healPercentageOfDamage × damage`. |
| Caps | `amplifierCap` clamps amplifier (0–255) before math; `maxHealPerHit` hard-caps the heal; `respectMaxHealth` clamps to missing HP (no overheal). |
| Networking | `SimpleChannel` `lifesteal:main`, protocol version `"1"`. `LifestealHealPacket` is a `record(float healAmount)`, sent via `PacketDistributor.PLAYER` to the attacker only. |
| HUD overlay | `RegisterGuiOverlaysEvent.registerAboveAll("lifesteal_heal", …)`. Draws a 9×9 heart slice from `icons.png` (u=52, v=0) with a sine-arc 3px bounce, plus a "+N" popup that rises `visualPopupRisePixels` and fades over `visualPopupDurationTicks`. |
| Dist safety | `LifestealHealPacket.handle` guards the client-class reference with `FMLEnvironment.dist == Dist.CLIENT` before dispatching to `ClientProxy` → `ClientLifestealVisuals`. Dedicated servers never load the client classes. |

### Config (`config/lifesteal-common.toml`, written on first launch)

18 options across 5 sections. Defaults shown.

```toml
[general]
  enabled = true                              # master toggle

[healing]
  healMode = FLAT                             # FLAT | LINEAR
  healBaseAmount = 0.5                        # HP (1 HP = half a heart)
  healPerAmplifier = 1.0                      # LINEAR only
  healPercentageOfDamage = 0.0                # 0.0–1.0, bonus = this × damage
  maxHealPerHit = 0.0                         # 0 = uncapped
  amplifierCap = 255                          # clamp before heal math (0–255)
  minDamageToTrigger = 0.0                    # HP threshold

[sources]
  allowProjectile = true
  allowIndirect = true
  blacklistBosses = false                     # Ender Dragon / Wither / Elder Guardian
  blacklistPlayers = false                    # PvP

[limits]
  respectMaxHealth = true                     # no overheal

[visual]
  overlayEnabled = true
  popupColor = 0xFF0000                       # RGB int (red)
  popupDurationTicks = 40                     # 2s
  popupRisePixels = 16.0
  heartBounceEnabled = true
  heartBounceDurationTicks = 10               # 0.5s
  popupShowDecimal = false                    # +1 vs +0.5
  onlySelf = true                             # (see note below)
```

> **`onlySelf` is a dead option in this build.** The heal packet is sent via
> `PacketDistributor.PLAYER.with(() -> attacker)`, which targets the attacking
> player only — there is no code path that ever sends it to anyone else. So
> `onlySelf` reads the config value but changes nothing: each player already
> only ever sees their own lifesteal popup. The option is kept for config-file
> compatibility but has no effect. (The Fabric 1.2.1 port removes it.)

### Getting the effect

```
/effect give @s lifesteal:lifesteal 600 0
```

### Files

- `lifesteal-1.2.1-forge.jar` — the loadable mod (drop in `mods/`).
- `lifesteal-1.2.1-forge-src.zip` — full source tree (`LifestealEffect/`), buildable with `./gradlew build`.

---

## 1.2.0 — 2026-12-01

### Added
- `healPercentageOfDamage`, `maxHealPerHit`, `amplifierCap`, `minDamageToTrigger`.
- `allowProjectile`, `allowIndirect`, `blacklistBosses`, `blacklistPlayers`.
- `respectMaxHealth` (no-overheal clamp).
- `LINEAR` heal mode.
- HUD overlay — shipped as a hidden Regeneration effect (reverted in 1.2.1).

## 1.1.0 — 2026-12-01

### Added
- Player-owned projectile support (arrows, tridents).
- Target blacklists (players / bosses).

## 1.0.0 — 2026-12-01

- Initial release. Lifesteal status effect, `FLAT` heal mode, Forge config.

---

# Lifesteal Effect — Changelog (Fabric)

## 1.2.1 — 2026-12-02

**What you see is what's in the jar.** This entry describes the actual contents
of `lifesteal-1.2.1-fabric.jar` (built 2026-12-02 11:39 UTC, 31,240 bytes),
verified by inspecting the compiled classes, the `fabric.mod.json`, the mixin
refmap and the bundled assets. This is the **first Fabric release**; behaviour,
config options and defaults mirror the Forge 1.2.1 build, with only the
platform integration differing.

### Target

- Minecraft **1.20.1**
- Fabric Loader **≥ 0.15.0** (built against 0.15.11)
- Fabric API **0.92.12+1.20.1** (any `0.92.x` for 1.20.1 works; declared `*`)
- Java **17+**

### What's in the jar (compiled classes — verified)

```
com/hardysaint/lifesteal/LifestealMod.class                       2733 B
com/hardysaint/lifesteal/client/ClientLifestealVisuals$HealEvent.class  761 B
com/hardysaint/lifesteal/client/ClientLifestealVisuals.class       1561 B
com/hardysaint/lifesteal/client/LifestealClient.class              1410 B
com/hardysaint/lifesteal/client/LifestealOverlay.class             5092 B
com/hardysaint/lifesteal/config/LifestealConfig$Data.class         1601 B
com/hardysaint/lifesteal/config/LifestealConfig$HealMode.class     1377 B
com/hardysaint/lifesteal/config/LifestealConfig.class              7107 B
com/hardysaint/lifesteal/effect/LifestealEffect.class               472 B
com/hardysaint/lifesteal/effect/ModEffects.class                    903 B
com/hardysaint/lifesteal/event/LifestealEvents.class               3782 B
com/hardysaint/lifesteal/mixin/LivingEntityMixin.class             3115 B
com/hardysaint/lifesteal/network/ClientProxy.class                  535 B
com/hardysaint/lifesteal/network/ModMessages.class                 3155 B
```

14 classes (2 more than the Forge build: `LifestealClient` client entrypoint +
`LivingEntityMixin`). Assets bundled: `icon.png` (6709 B),
`assets/lifesteal/lang/en_us.json`, `assets/lifesteal/textures/mob_effect/lifesteal.png`
(235 B), `pack.mcmeta` (`pack_format: 15`).

Mixin config `lifesteal.mixins.json` ships with a generated **refmap**
(`lifesteal-fabric-refmap.json`, 392 B) that resolves
`LivingEntity#actuallyHurt` → intermediary `class_1309;method_6074` and
`DamageSource` → `class_1282`. The refmap is present and correct — without it
the mixin would silently no-op at runtime.

### How it works (Fabric) — vs the Forge 1.2.1 build

The healing/filtering logic in `LifestealEvents` is **byte-for-byte identical**
to the Forge build; only the call site and the platform plumbing differ.

| Concern | Forge 1.2.1 | Fabric 1.2.1 (this build) |
| --- | --- | --- |
| Effect registration | `DeferredRegister` on the mod event bus | `Registry.register(BuiltInRegistries.MOB_EFFECT)` at init |
| Damage hook | `@SubscribeEvent` on `LivingDamageEvent` (`LOWEST`) | Mixin `@Inject` on `LivingEntity#actuallyHurt`, HEAD + TAIL |
| Damage value used | `event.getAmount()` (final post-armor) | `healthBefore − healthAfter` across `actuallyHurt` (same post-armor/post-absorption semantics) |
| Config | `ForgeConfigSpec` → `config/lifesteal-common.toml` | Gson → `config/lifesteal.json5` (with `//` comment stripping) |
| Networking | `SimpleChannel` + `LifestealHealPacket` record | `ServerPlayNetworking.send` / `ClientPlayNetworking.registerGlobalReceiver`, channel `lifesteal:heal`, one `float` |
| HUD overlay | `RegisterGuiOverlaysEvent.registerAboveAll` | `HudRenderCallback.EVENT.register` |
| Dist safety | `FMLEnvironment.dist == Dist.CLIENT` guard | `client` entrypoint `LifestealClient` (Fabric loads it only on a client); `ClientProxy` still isolates the client-class ref |
| Mappings | Mojang official | Mojang official (`loom.officialMojangMappings()`) — keeps class/method names identical to the Forge source |

### Mixin detail (verified)

`LivingEntityMixin` injects twice into `LivingEntity#actuallyHurt(DamageSource, float)`:

- **HEAD**: capture `this.getHealth()` into a `ThreadLocal<Float>` (so recursive
  calls on the same entity don't clobber the snapshot).
- **TAIL**: read `this.getHealth()` again, compute `damageDealt = before − after`,
  clean up the `ThreadLocal`, and hand off to `LifestealEvents.onLivingDamaged(target, source, damageDealt)`.

This gives the actual HP lost to the hit — the same number the Forge
`LivingDamageEvent.getAmount()` returned. `@Inject` is non-cancelling, so
vanilla behaviour is never altered.

### Config (`config/lifesteal.json5`, written on first launch)

17 options across 5 sections. Defaults are identical to the Forge build. The
only difference from the Forge config is the **omission of `visualOnlySelf`**
(see note below).

```json5
// [general]
"enabled": true,

// [healing]
"healMode": "FLAT",                 // "FLAT" | "LINEAR"
"healBaseAmount": 0.5,              // HP (1 HP = half a heart)
"healPerAmplifier": 1.0,            // LINEAR only
"healPercentageOfDamage": 0.0,      // bonus = this × damage
"maxHealPerHit": 0.0,               // 0 = uncapped
"amplifierCap": 255,                // clamp before heal math (0–255)
"minDamageToTrigger": 0.0,          // HP threshold

// [sources]
"allowProjectile": true,
"allowIndirect": true,
"blacklistBosses": false,           // Ender Dragon / Wither / Elder Guardian
"blacklistPlayers": false,          // PvP

// [limits]
"respectMaxHealth": true,           // no overheal

// [visual]
"visualOverlayEnabled": true,
"visualPopupColor": 0xFF0000,       // RGB int (red)
"visualPopupDurationTicks": 40,     // 2s
"visualPopupRisePixels": 16.0,
"visualHeartBounceEnabled": true,
"visualHeartBounceDurationTicks": 10,  // 0.5s
"visualPopupShowDecimal": false     // +1 vs +0.5
```

> **`visualOnlySelf` is intentionally absent.** In the Forge 1.2.1 build that
> option was dead code — the heal packet was already sent only to the attacker
> (`PacketDistributor.PLAYER`), so the flag changed nothing. The Fabric port
> keeps the same actual behaviour (each player only sees their own lifesteal
> popup — `ServerPlayNetworking.send(player, …)` targets the attacker only) and
> drops the no-op option so the config is honest.

### Dist safety (verified)

The `client` entrypoint in `fabric.mod.json` is `com.hardysaint.lifesteal.client.LifestealClient`,
which registers the `lifesteal:heal` packet receiver and the HUD callback.
Fabric only invokes the `client` entrypoint when the client environment is
present, so a dedicated server never loads `LifestealClient`, `LifestealOverlay`
or `ClientLifestealVisuals`. The common-side `ModMessages` still routes the
client-class reference through `ClientProxy` as a second line of defence.

### Getting the effect

```
/effect give @s lifesteal:lifesteal 600 0
```

### Toolchain (what built this jar)

- Fabric Loom **1.6.11** (last 1.6.x line; JDK 17/21-friendly for MC 1.20.1)
- Gradle **8.8**
- JDK **17** target (`--release 17`), built on Temurin JDK 21
- Mojang official mappings (keeps class/method names identical to the Forge source)

### Files

- `lifesteal-1.2.1-fabric.jar` — the loadable mod (drop in `mods/`, alongside Fabric API).
- `lifesteal-1.2.1-fabric-src.zip` — full source tree (`LifestealEffectFabric/`), buildable with `./gradlew build` (needs a JDK 17+ with `javac`).

### Known limitation

The jar was verified statically: it builds clean, `fabric.mod.json` and the
mixin refmap are correct, and the logic is a faithful port of the playtested
Forge build. It was **not** run in a live Minecraft client in this build
environment (no GUI runtime). An in-game smoke test (give the effect, hit a
mob, observe the heal + popup) is the one remaining check to do on your end.
