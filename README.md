# ELEMENTAL BATTLEGROUND

A self-contained **2D Turn-Based Elemental RPG** built with **Java 17, Java Swing, Maven, and JUnit 5**.

- **Resolution:** `960 x 540` centered custom-painted Swing UI
- **Self-Contained Assets:** Bundled starter sprites (`ignis.png`, `aqua.png`, `terra.png` inside `src/main/resources/sprites/` with programmatic fallback), 100% programmatic enemy pixel-art (`BufferedImage` + `Graphics2D`), and synthesized 8-bit chiptune BGM/SFX (`javax.sound.sampled`) — zero external files required outside the JAR
- **Campaign:** 3 Playable Elemental Starters (`IGNIS`, `AQUA`, `TERRA`), 3 Stages × 3 Waves (9 Battles including 3 Enrage-capable Bosses), Percentage-based Elemental Status Effects (`BURN`, `CHILL`, `POISON`), and 12 Unlockable Active & Passive Skills
- **Testing:** 30 JUnit 5 tests across 7 test suites covering every logic class (`100% pass`)

---

## Quick Start

### 1. Run the Standalone Executable JAR
A ready-to-run fat JAR is packaged at [`release/ElementalBattleground.jar`](release/ElementalBattleground.jar). Copy it into **any folder** and run:

```powershell
java -jar ElementalBattleground.jar
```
*(Or double-click `ElementalBattleground.jar` on systems with Java 17+ associated with `.jar` files.)*

### 2. Build & Run Tests with Maven
```powershell
mvn test
mvn clean package
```
`mvn clean package` runs all 30 JUnit 5 tests and generates `target/ElementalBattleground.jar`.

---

## Project Structure

```text
elemental_battleground/
├── pom.xml                           # Java 17, JUnit 5, Maven Shade & Javadoc config
├── release/
│   └── ElementalBattleground.jar     # Standalone runnable fat JAR
├── docs/
│   └── javadoc/index.html            # Generated HTML JavaDoc API documentation
├── REPORT.md                         # Full Project Report, User Manual & OOP Analysis
├── UML.md                            # Complete Mermaid UML Class Diagrams (3 subsystems)
└── src/
    ├── main/java/com/elementalbattleground/
    │   ├── main/                     # Main.java (Swing EDT bootstrap)
    │   ├── model/                    # Character, PlayerMonster, Enemy, Boss, Skill, Element, StatusEffect
    │   ├── monster/                  # FireMonster (IGNIS), WaterMonster (AQUA), GrassMonster (TERRA)
    │   ├── enemy/                    # 6 Wave Enemies & 3 Stage Bosses with distinct AI
    │   ├── factory/                  # MonsterFactory, EnemyFactory, SkillFactory
    │   ├── battle/                   # BattleSystem, DamageCalculator, EnemyAI, TurnManager, BattleListener
    │   ├── game/                     # GameManager, StageManager, WaveManager, RewardManager
    │   ├── ui/                       # GameFrame, MainMenuPanel, CharacterSelectionPanel, BattlePanel, RewardPanel, ResultPanel, UITheme
    │   └── util/                     # SpriteGenerator, SoundGenerator, Constants
    ├── main/resources/sprites/       # Bundled ignis.png, aqua.png, terra.png starter sprites
    └── test/java/com/elementalbattleground/   # 7 JUnit 5 test suites (30 tests)
```

---

## Documentation Links
- **Project Report & User Manual (คู่มือการใช้งาน + อธิบาย OOP & JUnit):** [REPORT.md](REPORT.md)
- **Complete UML Class Diagrams (แยก 3 ระบบครบ 48 คลาส):** [UML.md](UML.md)
- **JavaDoc HTML API Reference:** [Online GitHub Pages](https://viritpolcp52.github.io/elemental_battleground/javadoc/) | [Local (`docs/javadoc/index.html`)](docs/javadoc/index.html)
