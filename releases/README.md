# Release archive

Everything that used to be attached to the GitHub release pages lives here, one
folder per version. Release pages themselves only carry the mod jars, because
those are the only files you install.

Each version folder contains:

| File | What it is |
|:---|:---|
| `CHANGELOG.md` | The combined changelog for that release — the same text the GitHub release page shows, plus the link at the end of the page points back here. |
| `lifesteal-<version>-<loader>-<mc>-src.zip` | The complete project (source, build script, Gradle wrapper) for that loader and Minecraft version, ready to `./gradlew build`. Up to 1.3.2 the name omits `<mc>` because only 1.20.1 was supported. |

Minecraft has no 1.21.0 release, so the 1.21 line ships as **1.21** and **1.21.1**. A release that covers the whole line therefore carries both, plus every earlier version, and the same changes apply to all of them.

Compiled jars are **not** stored here — download them from the
[Releases](https://github.com/thehardysaint/Lifesteal-Effect/releases) page.

Release pages only carry the loader jars, and every page ends with links to its
folder here. All pages use the same short format described under
[Release notes style](#release-notes-style).

## Index

| Version | Changelog | Source archives |
|:---|:---|:---|
| 1.0.0 | [CHANGELOG.md](v1.0.0/CHANGELOG.md) | `forge` |
| 1.1.0 | [CHANGELOG.md](v1.1.0/CHANGELOG.md) | `forge` |
| 1.2.0 | [CHANGELOG.md](v1.2.0/CHANGELOG.md) | `forge` |
| 1.2.1 | [CHANGELOG.md](v1.2.1/CHANGELOG.md) | `forge`, `fabric` |
| 1.3.0 | [CHANGELOG.md](v1.3.0/CHANGELOG.md) | `forge`, `fabric` |
| 1.3.1 | [CHANGELOG.md](v1.3.1/CHANGELOG.md) | `forge`, `fabric`, `neoforge` |
| 1.3.2 | [CHANGELOG.md](v1.3.2/CHANGELOG.md) | `forge`, `fabric`, `neoforge` |
| 1.3.3 | [CHANGELOG.md](v1.3.3/CHANGELOG.md) | `forge` (1.12.2, 1.20.1), `fabric` (1.16.5, 1.20.1), `neoforge` (1.20.1) |
| 1.3.4 | [CHANGELOG.md](v1.3.4/CHANGELOG.md) | `forge` (1.12.2, 1.16.5, 1.20.1, 1.21, 1.21.1), `fabric` (1.16.5, 1.20.1, 1.21, 1.21.1), `neoforge` (1.20.1, 1.21, 1.21.1) |
| 1.3.5 | [CHANGELOG.md](v1.3.5/CHANGELOG.md) | `forge` (1.12.2, 1.16.5, 1.20.1, 1.21, 1.21.1), `fabric` (1.16.5, 1.20.1, 1.21, 1.21.1), `neoforge` (1.20.1, 1.21, 1.21.1) |

The 1.0.0–1.2.1 archives are the original files recovered from the author's
archive and are also kept, unchanged, under [`historical/`](../historical) — see
[`docs/HISTORICAL-RELEASES.md`](../docs/HISTORICAL-RELEASES.md) for provenance
and SHA-256 checksums.

## Version numbering

From 1.0.0 onward, patch releases count up to `.9` and then roll the minor
version: `1.3.1 → … → 1.3.9 → 1.4.0 → 1.4.1 → …`. There is no `1.3.10`.

## Release notes style

Every release page and every `CHANGELOG.md` here follows one short format, so a
page can be read in under a minute. Only what changed in **that** version:

1. Optional one-line badge.
2. `# Lifesteal Effect v<version> — <loaders/versions>`, then one sentence saying
   what the release is.
3. `## Changelog` — flat bullets, each starting with a bold title
   (`**Added …**`, `**Fixed …**`, `**Changed:** …`). New additions, fixes,
   improvements and compatibility changes only.
4. `## Known issue` when a build in that release is broken.
5. `## Downloads` — compact table of Minecraft version, loader, jar file.
6. One line of requirements (Java version), then links to the full changelog,
   the source archives and the releases page.

Do not: repeat features that already existed, explain mechanics that did not
change, paste config listings, include class lists, byte sizes or per-loader
duplicate sections, or describe build internals. Keep the whole page well under
about 45 lines.
