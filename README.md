<div align="center">

<img src="lifesteal_effect_icon.png" alt="Lifesteal Effect Logo" width="200">

# 🩸 Lifesteal Effect
### A lightweight, amplifier-driven Lifesteal status effect for Minecraft.

![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-green?style=flat-square)
![Forge 47.4.27](https://img.shields.io/badge/Forge-47.4.27-orange?style=flat-square)
![Java 17](https://img.shields.io/badge/Java-17-blue?style=flat-square)


<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect">
    <img src="https://img.shields.io/badge/CurseForge-Download-orange?style=for-the-badge&logo=curseforge" alt="Download on CurseForge">
  </a>
  <a href="https://modrinth.com/mod/lifesteal-effect/">
    <img src="https://img.shields.io/badge/Modrinth-Download-1bd96a?style=for-the-badge&logo=modrinth" alt="Download on Modrinth">
  </a>
</p>


</div>


---

## ⚙️ Overview

**Lifesteal Effect** introduces a single, highly refined combat mechanic to Minecraft: a native status effect that restores health based on the damage you deal to living entities. 

There are no bloated RPG systems, no unnecessary dependencies, and no forced gameplay loops. It is a clean, scalable healing effect that integrates seamlessly into vanilla gameplay, making it perfect for modpacks, servers, or players who just want a reliable way to sustain themselves in combat.

---

## ❤️ Mechanics & Healing

When a player (or entity) has the `lifesteal:lifesteal` effect active, any damage dealt to a living entity converts into health. 

The healing is entirely driven by the effect's amplifier level. This allows for everything from a subtle passive regeneration to massive, burst healing in heavy combat. Healing is calculated and applied **server-side**, ensuring smooth multiplayer compatibility and preventing client-side desyncs.

### Healing Formula
`Healing = max(0.5, amplifier) HP` *(Note: 2 HP = 1 Heart)*

| Amplifier | Health Restored | Hearts Restored | Use Case |
|:---------:|:---------------:|:---------------:|:---------|
| **0**     | 0.5 HP          | ¼ Heart         | Subtle passive regeneration |
| **1**     | 1.0 HP          | ½ Heart         | Standard, balanced lifesteal |
| **2**     | 2.0 HP          | 1 Heart         | Sustained combat healing |
| **5**     | 5.0 HP          | 2½ Hearts       | High-tier enchantment/potion equivalent |
| **10**    | 10.0 HP         | 5 Hearts        | Boss-fight sustain |
| **255**   | 255.0 HP        | 127½ Hearts     | Creative / God mode |

*Healing per hit is capped at the entity's maximum health pool.*

---

## 🎮 Usage & Commands

Because Lifesteal Effect hooks directly into Minecraft's native status effect system, you can apply it using standard vanilla commands. 

**Basic Application:**
```mcfunction
/effect give @s lifesteal:lifesteal <duration_in_seconds> <amplifier>
```

**Examples:**
```mcfunction
# Grants standard lifesteal (1 HP per hit) for 5 minutes (6000 ticks)
/effect give @s lifesteal:lifesteal 6000 1

# Grants massive lifesteal (5 HP per hit) indefinitely
/effect give @s lifesteal:lifesteal infinite 5
```

---

## 📦 Compatibility

Lifesteal Effect is built for stability and performance on modern Minecraft versions.

| Requirement | Version |
|:------------|:--------|
| **Minecraft** | `1.20.1` |
| **Mod Loader** | Forge |
| **Forge** | `47.4.27` |
| **Java** | `17` |

---

## 🚀 Installation

1. Ensure you have Minecraft **1.20.1** and the required **Forge** profile installed.
2. Download the latest `.jar` from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect) or [Modrinth](https://modrinth.com/mod/lifesteal-effect).
3. Drop the `.jar` file into your Minecraft `mods` directory.
4. Launch the game. No configuration required.

---

## 🛠️ Building from Source

Want to tinker with the code or contribute? Clone the repository and build it locally using the Gradle wrapper.

**Windows:**
```cmd
gradlew.bat build
```

**Linux / macOS:**
```bash
./gradlew build
```

The compiled mod `.jar` will be output to the `build/libs/` directory.

---

## 🔗 Links & Downloads

* **CurseForge:** [View Project](https://www.curseforge.com/minecraft/mc-mods/lifesteal-effect)
* **Modrinth:** [View Project](https://modrinth.com/mod/lifesteal-effect)
* **Issues & Source:** [GitHub Repository](https://github.com/thehardysaint/Lifesteal-Effect)

---

## 📄 License & Credits

**Developer:** hardysaint (Tanat)  
**License:** All Rights Reserved. See the `LICENSE.md` file in the repository for full terms.

*Minecraft is a trademark of Mojang Studios. This project is entirely unofficial and is not affiliated with or endorsed by Mojang Studios or Microsoft.*
