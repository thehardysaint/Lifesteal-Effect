# Release archive

Everything that used to be attached to the GitHub release pages lives here, one
folder per version. Release pages themselves only carry the mod jars, because
those are the only files you install.

Each version folder contains:

| File | What it is |
|:---|:---|
| `CHANGELOG.md` | The combined changelog for that release — the same text the GitHub release page shows, plus the link at the end of the page points back here. |
| `lifesteal-<version>-<loader>-<mc>-src.zip` | The complete project (source, build script, Gradle wrapper) for that loader and Minecraft version, ready to `./gradlew build`. Up to 1.3.2 the name omits `<mc>` because only 1.20.1 was supported. |

Compiled jars are **not** stored here — download them from the
[Releases](https://github.com/thehardysaint/Lifesteal-Effect/releases) page.

Release pages only carry the loader jars, and from **1.3.1** on each page ends
with a direct link to its folder here. The 1.0.0–1.3.0 pages are archival: their
notes are kept exactly as published (including their own description of the
source archive that used to be attached), so the folder named after the version
is where those files now live.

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

The 1.0.0–1.2.1 archives are the original files recovered from the author's
archive and are also kept, unchanged, under [`historical/`](../historical) — see
[`docs/HISTORICAL-RELEASES.md`](../docs/HISTORICAL-RELEASES.md) for provenance
and SHA-256 checksums.

## Version numbering

From 1.0.0 onward, patch releases count up to `.9` and then roll the minor
version: `1.3.1 → … → 1.3.9 → 1.4.0 → 1.4.1 → …`. There is no `1.3.10`.
