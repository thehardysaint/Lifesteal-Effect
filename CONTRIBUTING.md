# Contributing to Lifesteal Effect

Thanks for your interest in improving the mod. This is a small, single-purpose mod available for Forge, Fabric and NeoForge on Minecraft 1.20.1, 1.21 and 1.21.1, and for Forge/Fabric on 1.16.5 and Forge on 1.12.2, so the contribution flow is intentionally light.

## Ways to contribute

- **Bug reports** — include the Minecraft version, loader + build (e.g. Forge `52.1.21`, Fabric Loader `0.16.10` or NeoForge `21.1.268`), the relevant slice of your config file, and a `latest.log` excerpt from around the issue. A minimal repro command (`/effect give @s lifesteal:lifesteal ...`) helps a lot.
- **Config feature requests** — new tunable options are very welcome. Open an issue first describing the option and its default so we can agree on the design before you write code.
- **Translations** — add a new `assets/lifesteal/lang/<locale>.json` file with the `effect.lifesteal.lifesteal` key. Keep the value short enough to fit the inventory effect panel.
- **Compatibility hooks** — if your mod adds a damage source type or a custom boss, a small PR that teaches `LifestealEvents` about it is appreciated. Prefer config-driven behaviour over hardcoding other mods' classes.
- **Code quality / refactors** — keep the diff focused; one concern per PR.

## Development setup

1. Install the JDK the module needs: **JDK 8** for `forge-1.12.2/` and `forge-1.16.5/`, **JDK 17** for the 1.20.1 modules, **JDK 21** for the 1.21 and 1.21.1 modules.
2. Clone the repo and `cd` into the module you are changing (see the table below).
3. Run `./gradlew build` once to download the loader/Minecraft dev artifacts.
4. Import into IntelliJ IDEA or Eclipse as a Gradle project. Use the generated run configurations (`runClient` / `runServer`) to launch a dev environment (`forge/` and `fabric/`).
5. The config file appears at `run/config/lifesteal-common.toml` (Forge, NeoForge) or `run/config/lifesteal.json5` (Fabric) after the first launch.

| Module | Minecraft | Loader | JDK |
|:---|:---|:---|:---|
| `forge/` | 1.20.1 | Forge | 17 |
| `fabric/` | 1.20.1 | Fabric | 17 |
| `neoforge/` | 1.20.1 | NeoForge | 17 |
| `forge-1.21/`, `forge-1.21.1/` | 1.21, 1.21.1 | Forge | 21 |
| `fabric-1.21/`, `fabric-1.21.1/` | 1.21, 1.21.1 | Fabric | 21 |
| `neoforge-1.21/`, `neoforge-1.21.1/` | 1.21, 1.21.1 | NeoForge | 21 |
| `forge-1.16.5/`, `fabric-1.16.5/` | 1.16.5 | Forge, Fabric | 8 (Fabric: 17 to run Gradle) |
| `forge-1.12.2/` | 1.12.2 | Forge | 8 |

## Coding conventions

- Java 17 language level. Use `instanceof` pattern matching where it reads cleanly (the codebase already does).
- One class per file; `final` on classes that aren't designed for subclassing.
- Keep the effect as a *marker* — all gameplay logic lives in `LifestealEvents`. Don't add per-tick behaviour to `LifestealEffect` unless it cannot be expressed as a damage-event reaction.
- Every new tunable value must go through `LifestealConfig`, with a comment, a sensible default, and a bounded range. Add a row to the README config table and an entry in `CHANGELOG.md`.
- Prefer `DamageSource.is(DamageTypes.X)` checks over stringly-typed source name comparisons.
- Don't introduce third-party dependencies. If a feature truly needs one, discuss in an issue first.
- If you change gameplay logic, apply the same change to **every** module for that Minecraft version so the builds stay in parity: `forge/`, `fabric/` and `neoforge/` on 1.20.1, plus the six `-1.21`/`-1.21.1` modules, plus `forge-1.16.5/`, `fabric-1.16.5/` and `forge-1.12.2/`. The 1.21 line has one extra catch: it uses the 1.20.5+ payload, GUI-layer and `Holder<MobEffect>` APIs, so a change there also needs the matching 1.20.1 and 1.16.5 spellings.
- New releases need a combined changelog at `releases/v<version>/CHANGELOG.md`; the release workflow refuses to publish without it.

## Submitting a PR

1. Branch off `main`: `feat/<short-description>` or `fix/<short-description>`.
2. Keep the PR to one concern. Split unrelated changes into separate PRs.
3. Run `./gradlew build` locally in the affected loader directory and confirm it succeeds.
4. Update `CHANGELOG.md` under an `[Unreleased]` heading (or the next version if you know it).
5. If you add a config option, update the README config table and the test checklist.
6. Describe the change, reasoning, and how you tested it. Screenshots/logs help.

## Code of conduct

Be kind and specific. Disagree about code, not people.

## License

By contributing, you agree your contributions are licensed under the project's **All Rights Reserved** license (see [LICENSE.md](LICENSE.md)).
