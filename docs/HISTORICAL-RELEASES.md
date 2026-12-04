# Historical release inventory

This file records the original Lifesteal Effect release artifacts recovered from the
author's Google Drive archive (`Lifesteal Effect Mod / 1.20.1`), together with their
checksums and the state of each GitHub release.

The files themselves are committed under [`historical/1.20.1/`](../historical/1.20.1) so
that the repository is self-contained: the release workflow publishes them byte-for-byte
unchanged, and they can be re-verified at any time.

> **Where to download them today.** Since 1.3.1 the release pages only attach the
> loader jars. The original source archives and changelogs are also copied, unchanged,
> into the per-version folders under [`releases/`](../releases) — for example
> [`releases/v1.2.1/`](../releases/v1.2.1) — which is where the release pages link to.
> `historical/` remains the provenance archive for those bytes.

## Scope

- Supported game version: **Minecraft 1.20.1**
- Loaders: **Forge** (47.4.27) and **Fabric** (Loader 0.15.11, Fabric API 0.92.12+1.20.1)
- Java: **17**
- Only versions for which original artifacts exist are listed. **1.0.1 and 1.0.2 do not
  exist** — the project went 1.0.0 → 1.1.0 → 1.2.0 → 1.2.1.

## Inventory

| Version | Loader | Original JAR | Matching source ZIP | Original changelog | GitHub release |
|---|---|---|---|---|---|
| 1.0.0 | Forge | ✅ `lifesteal-1.0.0-forge.jar` (7,057 B) | ✅ `lifesteal-1.0.0-forge-src.zip` (13,268 B) | ✅ `CHANGELOG-1.0.0-forge.md` | `v1.0.0` |
| 1.1.0 | Forge | ✅ `lifesteal-1.1.0-forge.jar` (19,045 B) | ✅ `lifesteal-1.1.0-forge-src.zip` (35,780 B) | ✅ `CHANGELOG-1.1.0-forge.md` | `v1.1.0` |
| 1.2.0 | Forge | ✅ `lifesteal-1.2.0-forge.jar` (20,565 B) | ✅ `lifesteal-1.2.0-forge-src.zip` (37,702 B) | ✅ `CHANGELOG-1.2.0-forge.md` | `v1.2.0` |
| 1.2.1 | Forge | ✅ `lifesteal-1.2.1-forge.jar` (29,974 B) | ✅ `lifesteal-1.2.1-forge-src.zip` (45,453 B) | ✅ `CHANGELOG-1.2.1-forge.md` | `v1.2.1` |
| 1.2.1 | Fabric | ✅ `lifesteal-1.2.1-fabric.jar` (31,240 B) | ✅ `lifesteal-1.2.1-fabric-src.zip` (82,486 B) | ✅ `CHANGELOG-1.2.1-fabric.md` | `v1.2.1` |

The Fabric 1.2.1 folder additionally contains the original
`CurseForge-1.2.1-fabric-changelog.md`; it is archived under `historical/` but is not a
release asset, because the GitHub release already carries the full changelog.

### Known inconsistency in an original changelog

The original `CHANGELOG-1.0.0-forge.md` states that no source ZIP ships for 1.0.0 because
the source predates git history. The archive does contain
`lifesteal-1.0.0-forge-src.zip`, whose `gradle.properties` declares `mod_version=1.0.0`
and whose `build.gradle` targets Forge 1.20.1, so it is the 1.0.0 source tree. The original
changelog is preserved unmodified; the source archive is published alongside it.

## Provenance and verification

- Every JAR is the original compiled binary from the archive. None was rebuilt.
- Every source ZIP is the archive belonging to that exact version. This was verified by
  reading `gradle.properties` (`mod_version`) and `build.gradle` out of each ZIP and
  confirming the version and loader match the JAR beside it.
- Every JAR's `mods.toml` / `fabric.mod.json` declares the same version as its filename.
- The recorded file sizes match the sizes stated in the original changelogs
  (e.g. 1.0.0's changelog records 7,057 bytes; the archived JAR is 7,057 bytes).
- No artifact was renamed from a different version, and no newer binary was substituted
  for an older one.

### SHA-256

```
631302bf1e3b0923247020c5fe00cb7f82f43ffec3fa646ac376671b28389a41  Forge/1.0.0/lifesteal-1.0.0-forge.jar
03a2c096c744a6847c608a49a15d0f7345fd5cb421c697843ee55a6fcea550ca  Forge/1.0.0/lifesteal-1.0.0-forge-src.zip
13770079fb5505691affaf3b62b4bf45baf1ecb002b6dcea707543ce50d7216f  Forge/1.0.0/CHANGELOG-1.0.0-forge.md
3989cadade77eb92a62b63f7be5d74196032848127fd74b9e8bcbfca82852e2b  Forge/1.1.0/lifesteal-1.1.0-forge.jar
7d9bd739b6113919b918975be2e282716536721ebd54ee1361d0b0352df86600  Forge/1.1.0/lifesteal-1.1.0-forge-src.zip
d6ad50a9d04212e1a3ff4436d3220472f6b891091a18adbee873a23e4ddc753e  Forge/1.1.0/CHANGELOG-1.1.0-forge.md
7a4eab51617d91c155271111c2c772e4fb1e2ea48db99fea089219fef8689879  Forge/1.2.0/lifesteal-1.2.0-forge.jar
c6358e1b4c5d0f7ed75bece7539639fe2bbf9a68ca9624b564db29954bcf2b91  Forge/1.2.0/lifesteal-1.2.0-forge-src.zip
497f4b80724176d5185cfb152d50b03fb850733b39a250a8f49792ccde3826bb  Forge/1.2.0/CHANGELOG-1.2.0-forge.md
4e5c5bb33c484b3435c12f2df91f2ea22bf598f4c3c84f43907abb773fd3b4b9  Forge/1.2.1/lifesteal-1.2.1-forge.jar
a20817817ad409b5f9e0ffa002627cdeaff49f565c29b74317ee3ae4cbbeae2c  Forge/1.2.1/lifesteal-1.2.1-forge-src.zip
15221eb794db89aeefe9b18cfde2e63dafe32d7c70e85b51163f62bf050a3efe  Forge/1.2.1/CHANGELOG-1.2.1-forge.md
516c2f5cc4e4c28c8eaff1f2c4ed37c8f3a78d7ad99258f2aa0c7e1acbed41ad  Fabric/1.2.1/lifesteal-1.2.1-fabric.jar
29af029ccfc81465d57402b8f4a80011b5a2673582e623688d5be886631bcd62  Fabric/1.2.1/lifesteal-1.2.1-fabric-src.zip
589cf001950814e847837fe801fe9056edcdca078e212ab49d7cf38e60c6eca6  Fabric/1.2.1/CHANGELOG-1.2.1-fabric.md
b96a5385aad04b02258a6b7ad92c80acd29d64733aa95e6b869217098da55986  Fabric/1.2.1/CurseForge-1.2.1-fabric-changelog.md
```

## Licensing of the archived artifacts

The project's current licence is **All Rights Reserved** (see [`LICENSE.md`](../LICENSE.md)).
The original historical JARs and source archives are preserved exactly as published and are
**not** relicensed by this repository. Their own metadata is the authority:

- The Forge 1.0.0–1.2.1 `META-INF/mods.toml` files declare `license="MIT"`, which is the
  automatically generated licence the project used at the time. These files are untouched.
- The Fabric 1.2.1 `fabric.mod.json` declares `"license": "All Rights Reserved"`.

No assumption is made about any file whose metadata does not state a licence.

## Not published here

`v1.2.2` (Forge) was released from the retired development repository and has no copy in
the Google Drive archive, so it is not attached to this repository's historical releases.

## Chronology

Releases are published oldest to newest so that the newest version is the repository's
"latest" release: `v1.0.0` → `v1.1.0` → `v1.2.0` → `v1.2.1`.
