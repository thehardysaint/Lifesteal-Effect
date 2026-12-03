# Changelog

## 1.3.0 (Fabric)

### Fixed
- **Startup crash.** The `actuallyHurt` injectors declared
  `CallbackInfoReturnable<Boolean>` callbacks on a `void` method, so Mixin could
  not apply them. Both now use `CallbackInfo`.
- **Loader requirement.** Fabric API 0.92.12+1.20.1 needs Fabric Loader 0.16.10+;
  the build declared 0.15.11 and `fabric.mod.json` asked for 0.15.0, so the game
  refused to start. Both now require 0.16.10+.
- Thrown items and fireballs are classified as projectiles, matching Forge.
- Self-inflicted damage no longer triggers lifesteal.
- The HUD event is kept until both the popup and the heart bounce finish.

### Added
- `visualOnlySelf` config option, with the same 32-block broadcast as Forge.

### Changed
- HUD overlay: one pass per frame, label formatted once on arrival (no
  `String.format`/`Component` allocation per frame).
- Config comment stripping is a single pass (was quadratic in file size).
- The mixin no longer boxes a `Float` per damage event.

### Toolchain
- Fabric Loader 0.16.10, Fabric API 0.92.12+1.20.1, Loom 1.6.11, Gradle 8.8, JDK 17.

---

## 1.2.1 (Fabric port)

First **Fabric** release. Behaviour, config options and defaults mirror the
Forge 1.2.1 build; only the platform integration differs.

### Ported to Fabric 1.20.1

- **Effect registration**: `DeferredRegister` → `Registry.register(BuiltInRegistries.MOB_EFFECT)`.
- **Damage hook**: Forge `LivingDamageEvent` → Mixin `@Inject` on
  `LivingEntity#actuallyHurt` (HEAD captures health, TAIL computes
  `healthBefore - healthAfter` = actual damage dealt; same post-armor
  semantics as the Forge build).
- **Config**: `ForgeConfigSpec` (TOML) → Gson JSON at `config/lifesteal.json5`
  with `//` line-comment stripping. Loaded at init and on server start /
  datapack reload.
- **Networking**: Forge `SimpleChannel` + `LifestealHealPacket` record →
  Fabric `ServerPlayNetworking.send` / `ClientPlayNetworking.registerGlobalReceiver`
  carrying a single `float` heal amount on channel `lifesteal:heal`.
- **HUD overlay**: Forge `RegisterGuiOverlaysEvent` → Fabric
  `HudRenderCallback.EVENT`. `GuiGraphics` API is identical under Mojang
  mappings, so the draw math is unchanged.
- **Dist safety**: Forge `FMLEnvironment.dist == Dist.CLIENT` guard → Fabric
  `client` entrypoint (`LifestealClient`), which Fabric only loads when the
  client environment is present. `ClientProxy` still isolates the
  client-class reference so the dedicated server never transitively loads it.

### Differences from Forge 1.2.1

- Config file is `config/lifesteal.json5` (JSON with `//` comments) instead
  of `config/lifesteal-common.toml`.
- The dead `visualOnlySelf` config option is **removed**. In the Forge build
  the packet was already sent only to the attacker, so the flag did nothing;
  omitting it here keeps the config honest. Behaviour ("only you see your own
  lifesteal popup") is unchanged.

### Toolchain

- Minecraft 1.20.1, Fabric Loader 0.15.11, Fabric API 0.92.12+1.20.1.
- Fabric Loom 1.6.11, Gradle 8.8, JDK 17+, Mojang official mappings.

---

## 1.2.1 (Forge)

### Fixed
- Removed the Regeneration/Absorption visual hack from 1.2.0. The lifesteal
  heal is now a pure HUD overlay (bouncing heart + "+N" popup) driven by a
  server→client packet, so the inventory never shows a "Regeneration" icon.

## 1.2.0 (Forge)

### Added
- `healPercentageOfDamage`, `maxHealPerHit`, `amplifierCap`,
  `minDamageToTrigger`, `allowProjectile`, `allowIndirect`,
  `blacklistBosses`, `blacklistPlayers`, `respectMaxHealth`.
- `LINEAR` heal mode.
- HUD overlay (1.2.0 shipped it as a Regeneration effect — reverted in 1.2.1).

## 1.1.0 (Forge)

### Added
- Player-owned projectile support.
- Target blacklists (players / bosses).

## 1.0.0 (Forge)

- Initial release. Lifesteal status effect, FLAT heal mode, Forge config.
