# 🩸 Lifesteal Effect

**A lightweight Minecraft Forge mod that adds a scalable Lifesteal status effect.**

Restore health whenever you damage living entities. The amount of health restored scales with the effect amplifier, making Lifesteal useful for everything from subtle regeneration to extremely powerful healing.

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect">
    <img src="https://img.shields.io/badge/CurseForge-Download-orange?style=for-the-badge&logo=curseforge" alt="Download on CurseForge">
  </a>
  <a href="https://modrinth.com/mod/lifesteal-effect/">
    <img src="https://img.shields.io/badge/Modrinth-Download-1bd96a?style=for-the-badge&logo=modrinth" alt="Download on Modrinth">
  </a>
</p>

---

## ✨ Features

- **Scalable healing** — healing increases with the effect amplifier.
- **Universal compatibility** — works when damaging players, mobs, and other living entities.
- **Lightweight** — focused functionality without unnecessary features or dependencies.
- **Server-side handling** — healing is processed server-side.
- **Full amplifier range** — supports amplifier levels from `0` to `255`.
- **Vanilla-style effect** — apply it using Minecraft's standard effect commands.

## ❤️ Healing System

The amount healed is determined by the effect amplifier.

**Formula:**

`Healing = max(0.5, amplifier) HP`

| Amplifier | Health Restored | Hearts Restored |
|---:|---:|---:|
| 0 | 0.5 HP | ¼ heart |
| 1 | 1 HP | ½ heart |
| 2 | 2 HP | 1 heart |
| 3 | 3 HP | 1½ hearts |
| 5 | 5 HP | 2½ hearts |
| 10 | 10 HP | 5 hearts |
| 255 | 255 HP | 127½ hearts |

*Healing cannot exceed the entity's maximum health.*

## 📦 Compatibility

| Requirement | Version |
|---|---|
| Minecraft | `1.20.1` |
| Mod Loader | Forge |
| Forge | `47.4.27` |
| Java | `17` |

## 🚀 Installation

1. Download the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) or [Modrinth](https://modrinth.com/mod/lifesteal-effect/).
2. Make sure you have Minecraft `1.20.1` and the compatible Forge version installed.
3. Place the downloaded `.jar` file into your Minecraft `mods` folder.
4. Launch the game with your Forge profile.

## 🎮 Usage

Apply the Lifesteal effect using Minecraft's `/effect` command.

**Amplifier 0:**
```mcfunction
/effect give @s lifesteal:lifesteal infinite 0
```

**Amplifier 5:**
```mcfunction
/effect give @s lifesteal:lifesteal infinite 5
```

Replace `@s` with another valid target selector to apply the effect to other entities.

## 🛠️ Building from Source

You can build the mod locally using Gradle.

**Windows:**
```bat
gradlew.bat build
```

**Linux / macOS:**
```bash
./gradlew build
```

The compiled `.jar` file will be generated in:

```text
build/libs/
```

## 📥 Downloads & Links

| Platform | Link |
|---|---|
| CurseForge | [Download / View Project](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) |
| Modrinth | [Download / View Project](https://modrinth.com/mod/lifesteal-effect/) |
| GitHub | [Source Code & Issues](https://github.com/thehardysaint/Lifesteal-Effect) |

## 👨‍💻 Credits

**Developer:** [@hardysaint](https://github.com/thehardysaint)  
**Developer name:** Tanat

## 📄 License

See the repository's `LICENSE` file for licensing terms.

---

*Minecraft is a trademark of Mojang Studios. This project is not affiliated with or endorsed by Mojang Studios or Microsoft.*
