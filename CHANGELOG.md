# Changelog

All notable changes to **Lifesteal Effect** are documented here. Versions are listed in chronological order (oldest first). The effect ID `lifesteal:lifesteal` is stable across all versions.

Per-loader changelog copies (`forge/CHANGELOG.md`, `fabric/CHANGELOG.md`) were folded into
this file and into the combined per-release changelogs, so there is one source of truth.

Full per-version WYSIWYG changelogs (written from the actual jar contents) live in [`releases/`](releases/), one combined file per release (`releases/v<version>/CHANGELOG.md`). The same file is shown on each release page, and the source archives for that version sit beside it.

Version numbering: patch releases count up to `.9` and then roll the minor version — `1.3.1 → … → 1.3.9 → 1.4.0 → 1.4.1 → …`. There is no `1.3.10`.

---

## [1.0.0] — Forge — 2026-11-30 (initial release)

### Added
- Lifesteal status effect (`lifesteal:lifesteal`) with flat healing: `amplifier + 1` HP per hit.
- 4 classes: `LifestealMod`, `LifestealEffect`, `ModEffects`, `LifestealEvents`.
- Forge `LivingHurtEvent` handler that calls `entity.heal()` on the attacker.
- Display name "Lifesteal" (renamed in 1.1.0).

### Known limitations
- No configuration, no client code, no networking, no source/target filtering, no caps.

---

## [1.1.0] — Forge — 2026-12-01 (config & polish)

### Added
- **Config system** — `LifestealConfig` with `ForgeConfigSpec` + `HealMode` enum.
- **13 config options:** `enabled`, `healMode` (`FLAT`/`LINEAR`), `healPercentageOfDamage`, `maxHealPerHit`, `amplifierCap`, `minDamageToTrigger`, `allowProjectile`, `allowIndirect`, `blacklistBosses`, `blacklistPlayers`, `respectMaxHealth`, `healBaseAmount`, `healPerAmplifier`.
- Mod icon (`icon.png`).

### Changed
- Display name → "Lifesteal Effect".
- 6 classes (adds `config/` package).

---

## [1.2.0] — Forge — 2026-12-01 (heart-bounce visual)

### Added
- **Cosmetic heart bounce** via a hidden `Regeneration` effect on the attacker.
- Optional **Absorption** effect (gold hearts).
- **6 new `[visual]` config options:** `visualRegenEnabled`, `visualRegenDuration`, `visualRegenAmplifier`, `visualRegenParticles`, `visualAbsorptionEnabled`, `visualAbsorptionAmount`. Total: 19 options.

### Known issues (fixed in 1.2.1)
- The hidden Regeneration effect left a stray potion icon in the inventory HUD.

---

## [1.2.1] — Forge — 2026-12-01 (pure HUD hotfix)

### Added
- **Client package** (`client/`): `LifestealOverlay` (HUD renderer) + `ClientLifestealVisuals` (visual state).
- **Network package** (`network/`): `ModMessages` (SimpleChannel), `LifestealHealPacket` (S2C packet), `ClientProxy` (client-side packet handler).
- **Pure HUD overlay** — bouncing heart sprite + "+N" HP popup at the top-right of the health bar, driven by a server→client packet. No potion effect applied.
- **7 new overlay config options:** `overlayEnabled`, `popupColor`, `popupDurationTicks`, `popupRisePixels`, `heartBounceEnabled`, `heartBounceDurationTicks`, `popupShowDecimal`.
- `onlySelf` option (dead — the packet was always sent only to the attacker via `PacketDistributor.PLAYER`).

### Removed
- Hidden Regeneration effect and Absorption effect (and their 6 `[visual]` config options).

### Changed
- 12 classes (adds `client/` and `network/` packages). 18 total config options.

### Fixed
- Stray potion icon in inventory HUD (replaced with pure screen-draw overlay).

---

## [1.2.1] — Fabric — 2026-12-02 (first Fabric port)

### Added
- **Fabric 1.20.1 port** with full feature parity to Forge 1.2.1.
- **Mixin-based damage hook** — `LivingEntityMixin` injects `LivingEntity#actuallyHurt` at HEAD (capture pre-health) and TAIL (compute actual HP lost), replacing Forge's `LivingHurtEvent`.
- **Gson JSON config** (`config/lifesteal.json5`) with `//` comment support, replacing `ForgeConfigSpec`.
- **Fabric networking** — `ServerPlayNetworking` / `ClientPlayNetworking` replacing Forge `SimpleChannel`.
- **HUD overlay** via `HudRenderCallback` replacing Forge `IGuiOverlay`.
- `LifestealClient` entrypoint for client-side registration.
- 14 classes total.

### Changed
- 17 config options — identical to Forge 1.2.1 minus the no-op `onlySelf` (intentionally dropped).
- Healing and filtering logic is byte-for-byte equivalent to Forge 1.2.1; only the platform integration differs.

### Removed
- `onlySelf` config option (was a no-op in Forge; not carried over).

---

## Loader naming convention

All release JARs follow `lifesteal-<version>-<loader>-<mc>.jar`:

- `lifesteal-1.0.0-forge-1.20.1.jar`
- `lifesteal-1.1.0-forge-1.20.1.jar`
- `lifesteal-1.2.0-forge-1.20.1.jar`
- `lifesteal-1.2.1-forge-1.20.1.jar`
- `lifesteal-1.2.1-fabric-1.20.1.jar`

Source zips follow `lifesteal-<version>-<loader>-<mc>-src.zip`.

---

## [1.2.2] — Forge + Fabric — repository consolidation

Brings the final fixes from the retired development repository into this repository and
keeps Forge and Fabric at parity. Forge 1.2.2 was previously published from the retired
repository; this source tree is the consolidated version for both loaders.

### Fixed
- `onlySelf` now actually works. In 1.2.1 it was defined and documented but never read:
  `true` (default) sends the HUD notification to the attacker only, `false` also sends it
  to players within 32 blocks in the same dimension.
- Thrown items (snowballs, eggs) and fireballs are classified as projectiles, so
  `allowProjectile` gates them as documented instead of lumping them in with thorns/TNT.
- Self-inflicted damage no longer triggers lifesteal, even from modded damage sources.
- The heart bounce is no longer cut short when `heartBounceDurationTicks` is longer than
  `popupDurationTicks`; events are kept until their longest animation finishes.

### Changed
- HUD overlay is a single allocation-free pass per frame: the "+N" label is formatted once
  when the packet arrives instead of every frame.
- Corrected the `allowProjectile` / `allowIndirect` config comments and the `onlySelf`
  documentation in both loaders.
- Bumped `mod_version` to `1.2.2` in both `forge/` and `fabric/`.

### Technical
- Migrated the GitHub Actions build and tag-driven release workflows to this repository,
  building Forge and Fabric independently.
- Restored the mod icon and effect texture assets that were missing from both loaders.
- Added the missing Gradle wrapper JARs so `./gradlew` works in CI and locally.
- Restored the original per-version changelogs and archived the original release artifacts
  under `historical/` (see `docs/HISTORICAL-RELEASES.md`).

### Compatibility
- Minecraft 1.20.1, Forge 47.4.27+, Fabric Loader 0.15.11 / Fabric API 0.92.12+1.20.1,
  Java 17. No gameplay balance changes.

---

## [1.3.0] — Forge & Fabric — 2026-12-03 (optimisation & fixes)

First release published for both loaders at once. No gameplay balance changes.

### Fixed
- **Fabric: startup crash.** The `actuallyHurt` mixin declared a
  `CallbackInfoReturnable<Boolean>` callback on a `void` method, so the injector
  rejected it and the game failed to load the mod. Both injectors now use
  `CallbackInfo`.
- Fabric: the declared Fabric Loader version (0.15.11) was older than Fabric API
  0.92.12 requires (0.16.10), so the game refused to start with "Incompatible
  mods". The build and `fabric.mod.json` now require Loader 0.16.10+.
- Fabric: thrown items (snowballs, eggs) and fireballs are now classified as
  projectiles, matching Forge.
- Fabric: self-inflicted damage no longer triggers lifesteal.
- Both loaders: the HUD event is kept until both the popup and the heart bounce
  finish, so a longer bounce is no longer cut short.

### Added
- Fabric: `visualOnlySelf` config option. With `false`, the popup is broadcast to
  the attacker plus players within 32 blocks in the same dimension, matching the
  Forge behaviour.

### Changed
- Fabric: HUD overlay is a single pass per frame with the label formatted once
  when the heal arrives (previously `String.format` + `Component.literal` ran for
  every active popup on every frame, and the queue was walked three times).
- Fabric: config loading strips comments in one pass (was quadratic in file size).
- Fabric: the mixin no longer boxes a `Float` per damage event.
- Forge: broadcast heals reuse one packet instance per heal instead of one per
  viewer.
- Fabric: removed the empty `ModMessages.register()` no-op.
- Both loaders: `mod_version` bumped to `1.3.0`.

### Compatibility
- Minecraft 1.20.1, Forge 47.4.27+, Fabric Loader 0.16.10+ / Fabric API 0.92.12+1.20.1,
  Java 17.

---

## [1.3.1] — Forge + Fabric + NeoForge — 2026-12-04 (NeoForge support)

First release available for three loaders. No gameplay balance changes.

### Added
- **NeoForge 1.20.1 support** (`neoforge/`, built against NeoForge `47.1.106`).
  NeoForge 1.20.1 keeps the `net.minecraftforge` package space and registers
  itself under the mod id `forge`, so the NeoForge build shares the Forge
  damage hook, filtering and overlay code with full feature parity.
- `releases/v<version>/` folders: every release keeps its combined changelog and
  its per-loader source archives in the repository, and each release page links
  to the folder. Release pages now carry only the loader jars.

### Changed
- `release.yml` builds and publishes Forge, Fabric and NeoForge jars and refuses
  to publish when a loader's `mod_version` or the per-version changelog is
  missing. `build.yml` builds all three loaders.
- Release notes are combined (one changelog for all loaders) and follow a fixed
  professional layout: a short note at the top, then What's New, Features,
  Requirements, Install, Usage, Technical Notes and Feedback, ending with a link
  to the release folder.
- `README.md` documents NeoForge, the corrected config option count (21), the
  release-archive layout and the versioning scheme; the healing-mode description
  now matches the code (`FLAT` heals the amplifier value, `LINEAR` scales).
- `CONTRIBUTING.md` covers the third loader.
- Both existing loaders: `mod_version` bumped to `1.3.1`.

### Compatibility
- Minecraft 1.20.1, Forge 47.4.27+, Fabric Loader 0.16.10+ / Fabric API
  0.92.12+1.20.1, NeoForge 47.1.106+, Java 17.

---

## [1.3.2] — Forge + Fabric + NeoForge — 2026-12-04 (loader parity)

A parity release: the three builds now use one config vocabulary and one set of
value ranges. No gameplay balance changes.

### Fixed
- **Fabric: config key names differed from the TOML builds.** Fabric wrote
  `visualOverlayEnabled`, `visualPopupColor`, … while all documentation used the
  Forge names (`overlayEnabled`, `popupColor`, …). Fabric now reads and writes
  the canonical names; files from 1.2.1–1.3.1 are still read, with the
  `visual…` keys renamed on load.
- **Fabric: no range clamping.** Forge and NeoForge enforce
  `ForgeConfigSpec#defineInRange`; Fabric accepted anything, so
  `healPercentageOfDamage = 3.5` meant 3.5 on Fabric and 1.0 on Forge. Fabric
  now applies the identical bounds and logs each correction.
- **Fabric: a hex `popupColor` wiped the config.** `0xFF0000` is valid TOML but
  not JSON, so the file failed to parse and every option silently reverted to
  its default. Hex literals are now expanded before parsing.
- **Fabric: an unreadable config was overwritten.** The original is now kept as
  `config/lifesteal.json5.broken` next to the regenerated defaults.
- **Fabric: nested damage could corrupt the heal amount.** The mixin stored the
  pre-hit health in one per-thread slot; it is now a per-instance field.
- **Forge and NeoForge jars omitted `LICENSE.md`**, which the Fabric jar already
  shipped. All three jars now include it.
- **Fabric overlay guard order** now matches Forge: queued popups are cleared
  whenever the overlay is disabled, not only while a player entity exists.

### Changed
- `fabric/README.md` rewritten — it still described the 1.2.1 build, listed a
  jar filename that no longer exists, required Fabric Loader 0.15.0 and claimed
  `onlySelf` was unsupported.
- The root `README.md` configuration section documents that all three loaders
  accept the same option names and ranges, including the Fabric key migration.
- `mod_version` bumped to `1.3.2` in all three modules.

### Verification
- Forge and NeoForge jars compare byte-identical at the bytecode level
  (`javap -c`); the only difference is `META-INF/mods.toml`.
- The Fabric config loader was exercised directly: legacy keys, hex colours,
  out-of-range values, a missing file and a corrupt file.

### Compatibility
- Minecraft 1.20.1, Forge 47.4.27+, Fabric Loader 0.16.10+ / Fabric API
  0.92.12+1.20.1, NeoForge 47.1.106+, Java 17. Existing 1.3.1 config files keep
  working on all three loaders.

---

## [1.3.3] — Forge 1.12.2, Forge + Fabric 1.16.5, Forge + Fabric + NeoForge 1.20.1 — 2026-12-05 (multi-version support)

### Added
- **Minecraft 1.12.2 (Forge)** — new `forge-1.12.2/` module. The effect is a
  `Potion` registered from `RegistryEvent.Register<Potion>`, healing runs from
  `LivingDamageEvent` at `LOWEST`, the HUD overlay draws from
  `RenderGameOverlayEvent.Post`, and the heal notification travels over a
  `SimpleNetworkWrapper` channel. Config: `config/lifesteal.cfg` with the same
  `general` / `healing` / `sources` / `limits` / `visual` categories.
- **Minecraft 1.16.5 (Forge)** — new `forge-1.16.5/` module on ForgeGradle 5.1,
  Forge 36.2.39, Java 8. `ForgeRegistries.POTIONS` registration, the same
  `LivingDamageEvent` pipeline and the same TOML config keys as 1.20.1.
- **Minecraft 1.16.5 (Fabric)** — new `fabric-1.16.5/` module on Loom 1.6 with
  `--release 8`. Same `actuallyHurt` mixin hook as the 1.20.1 Fabric build and
  the same `config/lifesteal.json5` keys, clamping and legacy-key migration.

### Changed
- Release artifacts now carry the game version where it is not 1.20.1:
  `lifesteal-<version>-forge-1.12.2.jar`, `-forge-1.16.5.jar`,
  `-fabric-1.16.5.jar`. The 1.20.1 jar names are unchanged.
- CI builds all six module/loader/game-version combinations, each with the JDK
  its toolchain requires (8 for ForgeGradle 2.3/5, 17 for the modern Gradle).
- `mod_version` bumped to `1.3.3` in all six modules.

### Compatibility
- Minecraft 1.12.2 (Forge 14.23.5.2847+, Java 8), 1.16.5 (Forge 36.2.39+,
  Fabric Loader 0.14.0+ / Fabric API 0.42.0+1.16, Java 8) and 1.20.1
  (Forge 47.4.27+, Fabric Loader 0.16.10+ / Fabric API 0.92.12+1.20.1,
  NeoForge 47.1.106+, Java 17).

### Notes
- 1.12.2 has no per-effect icon files, so that build uses a vanilla effect
  atlas cell instead of the custom 1.20.1 sprite. Behaviour is unaffected.
- 1.12.2 reads its config once at startup; every other build reloads on
  world/server start.

---

## [1.3.4] — all loaders, Minecraft 1.12.2 through 1.21.1 — 2026-12-10 (1.21 support)

Adds the Minecraft 1.21 line and re-publishes every earlier build, so one
release page carries all twelve jars. No gameplay balance changes: the effect,
the heal maths and the 21 options are identical on every version.

### Added
- **Minecraft 1.21** for Forge (`forge-1.21/`, Forge 51.0.33), Fabric
  (`fabric-1.21/`, Fabric API 0.102.0+1.21) and NeoForge (`neoforge-1.21/`,
  NeoForge 21.0.167). All three build for Java 21, the JDK Mojang ships with
  1.20.5 and newer.
- **Minecraft 1.21.1** for Forge (`forge-1.21.1/`, Forge 52.1.21), Fabric
  (`fabric-1.21.1/`, Fabric API 0.116.19+1.21.1) and NeoForge
  (`neoforge-1.21.1/`, NeoForge 21.1.268).

### Changed
- The heal notification is a typed `CustomPacketPayload` with a `StreamCodec`
  on every 1.21 build, registered through PayloadTypeRegistry (Fabric),
  `RegisterPayloadHandlersEvent` (NeoForge) and the Forge 1.20.5+ SimpleChannel
  builder. Minecraft 1.20.5 removed the old identifier-plus-buffer packets.
- The HUD overlay registers as a GUI layer: `AddGuiOverlayLayersEvent` on
  Forge, `RegisterGuiLayersEvent.registerAboveAll` on NeoForge and
  `HudRenderCallback` on Fabric. The old `IGuiOverlay` interface is gone.
- The HUD heart is drawn from the vanilla `minecraft:hud/heart/full` sprite
  instead of a slice of `textures/gui/icons.png`.
- The effect instance is found through `LivingEntity#getActiveEffects`, because
  Minecraft 1.20.5+ looks effects up by `Holder<MobEffect>`.
- NeoForge heals from `LivingDamageEvent.Post` (final damage) because the
  single `LivingDamageEvent` was split into `Pre` and `Post`.
- NeoForge mod metadata moved to `META-INF/neoforge.mods.toml`, and the effect
  registers against `Registries.MOB_EFFECT` with a `DeferredHolder`.
- CI builds twelve modules, each in its own job with the JDK its toolchain
  needs (8, 17 or 21); the release workflow refuses to publish when any
  module's `mod_version` or the versioned changelog does not mention the new
  jar names.

### Notes
- Minecraft has no 1.21.0 release. The 1.21 line is published as 1.21 and
  1.21.1, which are the two real versions in that line.
- Every earlier build in this release is unchanged in behaviour; it is rebuilt
  only so that all twelve jars share one version number and one page.

---

## [1.3.5] — all loaders, Minecraft 1.12.2 through 1.21.1 — 2026-12-10 (version pins)

A safety release. Every module is rebuilt at 1.3.5. No gameplay balance changes:
the effect, the heal maths and the 21 options are unchanged.

### Fixed
- **A 1.21 jar could start on 1.21.1, and a 1.21.1 jar on 1.21.** The declared
  loader ranges were open-ended (Forge `[51.0.33,)` and `[52.1.21,)`, NeoForge
  `[21.0.0,)` and `[21.1.0,)`, Fabric `~1.21`) and the Minecraft range allowed
  the whole 1.21 line, so the wrong jar loaded and failed later at runtime. Each
  jar now declares exactly one game version: Forge `[51.0.33,52)` and
  `[52.1.21,53)`, NeoForge `[21.0.0,21.1.0)` and `[21.1.0,22.0.0)`, Minecraft
  `[1.21,1.21.1)` and `[1.21.1,1.22)`, Fabric `>=1.21 <1.21.1` and
  `>=1.21.1 <1.22`.
- **Forge 1.21: the HUD layer install could throw** when the client window or the
  vanilla HUD layer stack was not ready. It now logs a message and stops.

### Changed
- NeoForge 1.21: the config comments said "Forge"; they now say NeoForge.
- `mod_version` bumped to `1.3.5` in all twelve modules.

### Compatibility
- Minecraft 1.12.2 (Forge 14.23.5.2847+, Java 8), 1.16.5 (Forge 36.2.39+,
  Fabric Loader 0.14.0+ / Fabric API 0.42.0+1.16, Java 8), 1.20.1 (Forge
  47.4.27+, Fabric Loader 0.16.10+ / Fabric API 0.92.12+1.20.1, NeoForge
  47.1.106+, Java 17), 1.21 (Forge 51.0.33–51.x, Fabric API 0.102.0+1.21,
  NeoForge 21.0.x, Java 21) and 1.21.1 (Forge 52.1.21–52.x, Fabric API
  0.116.19+1.21.1, NeoForge 21.1.x, Java 21).
- Existing config files and worlds are unaffected.
