# Elemental Battleground — Complete UML Class Diagrams

เอกสารนี้แสดง **UML Class Diagram** ของโปรเจกต์ **Elemental Battleground** ครบทั้ง **48 คลาส / 9 แพ็กเกจ** โดยแยกออกเป็น **3 ไดอะแกรมย่อย** ตามระบบงานเพื่อให้อ่านรายละเอียดของ Attributes, Methods และความสัมพันธ์แบบ OOP ได้ชัดเจนครบถ้วน

---

## 1. Core OOP Domain Model, Inheritance & Skill Interface (`model`, `monster`, `enemy`)

แสดงโครงสร้าง **Inheritance** (`Character` -> `PlayerMonster` / `Enemy` -> `Boss`), **Interface** (`Skill` -> `ActiveSkill` / `PassiveSkill`), **Enums** (`Element`, `StatusEffect`, `SkillType`, `GameState`) และ **Encapsulation** (`-` private, `#` protected, `+` public)

```mermaid
classDiagram
    direction TB

    class Element {
        <<enumeration>>
        FIRE
        WATER
        GRASS
        NEUTRAL
        +getDisplayName() String
        +isEffectiveAgainst(Element) boolean
        +isWeakAgainst(Element) boolean
        +getMultiplierAgainst(Element) double
        +getEffectivenessMessage(Element) String
    }

    class StatusEffect {
        <<enumeration>>
        BURN
        POISON
        CHILL
        +getDisplayName() String
    }

    class SkillType {
        <<enumeration>>
        ACTIVE
        PASSIVE
        +getDisplayName() String
    }

    class GameState {
        <<enumeration>>
        MAIN_MENU
        CHARACTER_SELECT
        BATTLE
        REWARD
        VICTORY
        GAME_OVER
    }

    class Skill {
        <<interface>>
        +getId() String
        +getName() String
        +getDescription() String
        +getType() SkillType
        +getMpCost() int
        +getElement() Element
        +getSummary() String
    }

    class ActiveSkill {
        -String id
        -String name
        -String description
        -Element element
        -int mpCost
        -double powerMultiplier
        -int healAmount
        -double defenseBoostMultiplier
        -int defenseBoostTurns
        -boolean usesUserElement
        +resolveElement(Character) Element
        +getPowerMultiplier() double
        +getHealAmount() int
        +getDefenseBoostMultiplier() double
        +getDefenseBoostTurns() int
    }

    class PassiveSkill {
        -String id
        -String name
        -String description
        -double value
        +getValue() double
        +applyOnAcquire(PlayerMonster) void
    }

    class Character {
        <<abstract>>
        -String name
        -int maxHp
        -int currentHp
        -int baseAttack
        -int baseDefense
        -Element element
        -boolean defending
        -int attackBuffTurns
        -double attackBuffMultiplier
        -int defenseBuffTurns
        -double defenseBuffMultiplier
        -int burnTurns
        -int poisonTurns
        -int chillTurns
        #Character(String, int, int, int, Element)
        +getEffectiveAttack() int
        +getEffectiveDefense() int
        +receiveDamage(int) int
        +heal(int) int
        +applyAttackBuff(double, int) boolean
        +applyDefenseBuff(double, int) void
        +inflictBurn(int) boolean
        +inflictPoison(int) boolean
        +inflictChill(int) boolean
        +decrementStatusDurations() void
        +clearStatusEffects() void
        +tickTurnEffects(boolean, boolean) void
        +clearTemporaryBattleEffects() void
        +getRoleTitle()* String
        #clampHp(int) int
        #setMaxHp(int) void
        #setCurrentHp(int) void
        #setBaseAttack(int) void
        #setBaseDefense(int) void
    }

    class PlayerMonster {
        <<abstract>>
        -int maxMp
        -int currentMp
        -int healUsesRemaining
        -boolean secondWindUsedInBattle
        -ActiveSkill signatureSkill
        -List~ActiveSkill~ activeSkills
        -List~PassiveSkill~ passiveSkills
        +spendMp(int) boolean
        +restoreMp(int) int
        +canUseHeal() boolean
        +consumeHealUse() boolean
        +learnSkill(Skill) boolean
        +hasSkill(String) boolean
        +getAllUsableActiveSkills() List~ActiveSkill~
        +getCritChance() double
        +getElementalMasteryBonus() double
        +getRegenerationAmount() int
        +canTriggerSecondWind() boolean
        +prepareForNewBattle() void
        +getTagline()* String
    }

    class FireMonster {
        +FireMonster()
        +getRoleTitle() String
        +getTagline() String
    }

    class WaterMonster {
        +WaterMonster()
        +getRoleTitle() String
        +getTagline() String
    }

    class GrassMonster {
        +GrassMonster()
        +getRoleTitle() String
        +getTagline() String
    }

    class Enemy {
        <<abstract>>
        -String description
        -ActiveSkill specialSkill
        +isBoss() boolean
        +decideMove(int, PlayerMonster)* MoveType
        +selectSpecialSkill(int) ActiveSkill
        +getRoleTitle() String
    }

    class Boss {
        <<abstract>>
        -int stageNumber
        -List~ActiveSkill~ bossSkills
        +getStageNumber() int
        +getBossSkills() List~ActiveSkill~
        +isEnraged() boolean
        +isBoss() boolean
        +getRoleTitle() String
    }

    class ForestSlime {
        +decideMove(int, PlayerMonster) MoveType
    }
    class ThornBeast {
        +decideMove(int, PlayerMonster) MoveType
    }
    class FireBat {
        +decideMove(int, PlayerMonster) MoveType
    }
    class LavaGolem {
        +decideMove(int, PlayerMonster) MoveType
    }
    class ShadowWolf {
        +decideMove(int, PlayerMonster) MoveType
    }
    class DarkKnight {
        +decideMove(int, PlayerMonster) MoveType
    }
    class AncientTreant {
        +decideMove(int, PlayerMonster) MoveType
    }
    class InfernoDragon {
        +decideMove(int, PlayerMonster) MoveType
    }
    class AbyssKing {
        +decideMove(int, PlayerMonster) MoveType
        +selectSpecialSkill(int) ActiveSkill
    }

    Skill <|.. ActiveSkill
    Skill <|.. PassiveSkill
    Skill --> SkillType
    Skill --> Element
    Character --> Element
    Character --> StatusEffect
    Character <|-- PlayerMonster
    PlayerMonster <|-- FireMonster
    PlayerMonster <|-- WaterMonster
    PlayerMonster <|-- GrassMonster
    PlayerMonster o-- ActiveSkill
    PlayerMonster o-- PassiveSkill
    Character <|-- Enemy
    Enemy <|-- ForestSlime
    Enemy <|-- ThornBeast
    Enemy <|-- FireBat
    Enemy <|-- LavaGolem
    Enemy <|-- ShadowWolf
    Enemy <|-- DarkKnight
    Enemy <|-- Boss
    Boss <|-- AncientTreant
    Boss <|-- InfernoDragon
    Boss <|-- AbyssKing
```

---

## 2. Factories, Battle Engine & Campaign Progression (`factory`, `battle`, `game`)

แสดงความสัมพันธ์ของชั้น **Factory Pattern**, **Turn-Based Battle Engine** (`BattleSystem`, `DamageCalculator`, `EnemyAI`, `TurnManager`, `BattleListener`) และ **Campaign Progression** (`GameManager`, `StageManager`, `WaveManager`, `RewardManager`)

```mermaid
classDiagram
    direction TB

    class MonsterFactory {
        +createMonster(MonsterType)$ PlayerMonster
        +createMonster(Element)$ PlayerMonster
        +createMonster(String)$ PlayerMonster
        +createAllStarters()$ List~PlayerMonster~
    }

    class EnemyFactory {
        +createEnemy(int, int)$ Enemy
        +getStageName(int)$ String
    }

    class SkillFactory {
        -Map~String, Skill~ SKILL_REGISTRY$
        +getAllRewardSkills()$ List~Skill~
        +getActiveRewardSkills()$ List~ActiveSkill~
        +getPassiveRewardSkills()$ List~PassiveSkill~
        +createSkillById(String)$ Skill
    }

    class DamageResult {
        -int damage
        -boolean critical
        -double elementalMultiplier
        -String effectivenessMessage
        -boolean targetDefending
        +getDamage() int
        +isCritical() boolean
        +getEffectivenessMessage() String
    }

    class DamageCalculator {
        -Random random
        +calculateDamage(Character, Character, Element, double, boolean) DamageResult
        +calculateFixedDamage(Character, Character, Element, double, boolean) DamageResult
        +resolveCritChance(Character) double
        +rollChance(double) boolean
    }

    class EnemyAI {
        +decide(Enemy, PlayerMonster, int) EnemyDecision
    }

    class TurnManager {
        -int turnNumber
        -TurnPhase currentPhase
        +reset() void
        +isPlayerInputAllowed() boolean
        +advanceToEnemyTurn() void
        +advanceToNextPlayerTurn() void
        +markBattleOver() void
    }

    class BattleActionResult {
        -boolean executed
        -String actorName
        -String actionName
        -int damageDealt
        -int hpHealed
        -boolean critical
        -String effectivenessMessage
        -boolean secondWindTriggered
        -boolean targetDefeated
        -StatusEffect inflictedStatus
        -int statusDamageToPlayer
        -int statusDamageToEnemy
        -List~String~ logMessages
    }

    class BattleListener {
        <<interface>>
        +onActionExecuted(BattleActionResult) void
        +onBattleEnded(boolean) void
    }

    class BattleSystem {
        -PlayerMonster player
        -Enemy enemy
        -DamageCalculator damageCalculator
        -EnemyAI enemyAI
        -TurnManager turnManager
        -List~BattleListener~ listeners
        +addListener(BattleListener) void
        +executePlayerAction(PlayerAction) BattleActionResult
        +executePlayerAction(PlayerAction, ActiveSkill) BattleActionResult
        +executeEnemyTurn() BattleActionResult
        +isBattleOver() boolean
    }

    class StageManager {
        -int currentStage
        +reset() void
        +getCurrentStage() int
        +getCurrentStageName() String
        +getCurrentStageThemeElement() Element
        +isFinalStage() boolean
        +advanceStage() boolean
    }

    class WaveManager {
        -int currentWave
        -int totalWavesCleared
        +reset() void
        +getCurrentWave() int
        +getTotalWavesCleared() int
        +isBossWave() boolean
        +getOverallBattleNumber(int) int
        +markWaveCleared() void
        +advanceWave() boolean
    }

    class RewardManager {
        -Random random
        +generateRewardChoices(PlayerMonster) List~Skill~
        +applyReward(PlayerMonster, Skill) boolean
    }

    class GameManager {
        -StageManager stageManager
        -WaveManager waveManager
        -RewardManager rewardManager
        -DamageCalculator damageCalculator
        -GameState currentState
        -PlayerMonster player
        -Enemy currentEnemy
        -BattleSystem currentBattle
        -List~Skill~ pendingRewards
        +goToMainMenu() void
        +startNewGameSelection() void
        +selectMonsterAndStart(MonsterType) void
        +onBattleWon() GameState
        +selectRewardAndAdvance(Skill) GameState
        +onBattleLost() GameState
        +getProgressLabel() String
    }

    DamageCalculator ..> DamageResult : creates
    BattleSystem *-- TurnManager
    BattleSystem o-- DamageCalculator
    BattleSystem o-- EnemyAI
    BattleSystem o-- BattleListener
    BattleSystem ..> BattleActionResult : produces
    RewardManager ..> SkillFactory : queries
    GameManager *-- StageManager
    GameManager *-- WaveManager
    GameManager *-- RewardManager
    GameManager *-- BattleSystem
    GameManager ..> MonsterFactory : uses
    GameManager ..> EnemyFactory : uses
```

---

## 3. Swing UI Layer, Entry Point & Programmatic Asset Utilities (`main`, `ui`, `util`)

แสดงชั้น **Presentation Layer (Java Swing)** ที่เชื่อมต่อกับ `GameManager` และเรียกใช้ `SpriteGenerator` / `SoundGenerator` โดยไม่พึ่งไฟล์รูปหรือเสียงภายนอก

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[])$ void
    }

    class GameFrame {
        -GameManager gameManager
        -CardLayout cardLayout
        -MainMenuPanel mainMenuPanel
        -CharacterSelectionPanel selectionPanel
        -BattlePanel battlePanel
        -RewardPanel rewardPanel
        -ResultPanel resultPanel
        +showMainMenu() void
        +showCharacterSelection() void
        +startCampaignWithMonster(MonsterType) void
        +handleBattleVictory() void
        +chooseRewardAndAdvance(Skill) void
        +handleBattleDefeat() void
    }

    class MainMenuPanel {
        -GameFrame frame
        -PixelButton soundButton
        +syncSoundLabel() void
    }

    class CharacterSelectionPanel {
        -GameFrame frame
        -List~PlayerMonster~ starters
    }

    class BattlePanel {
        -GameFrame frame
        -BattleSystem battleSystem
        -Timer pendingSequenceTimer
        +startBattle() void
        +syncMuteButton() void
    }

    class RewardPanel {
        -GameFrame frame
        -List~Skill~ currentChoices
        +loadRewards(List~Skill~) void
    }

    class ResultPanel {
        -GameFrame frame
        -boolean victory
        +setResult(boolean) void
    }

    class UITheme {
        +applyRetroHints(Graphics2D)$ void
        +drawPixelFrame(Graphics2D, int, int, int, int, Color, Color)$ void
        +drawStatBar(Graphics2D, int, int, int, int, double, int, Color, String)$ void
        +getDynamicHpColor(double)$ Color
        +drawElementTag(Graphics2D, int, int, Element)$ void
        +drawElementIcon(Graphics2D, Element, int, int)$ void
        +drawElementalWheelLogo(Graphics2D, int, int)$ void
        +drawStatusIcon(Graphics2D, StatusEffect, int, int)$ void
    }

    class PixelButton {
        -Color baseColor
        -boolean hovered
        -boolean pressed
        +setBaseColor(Color) void
    }

    class SpriteGenerator {
        -Map~String, BufferedImage~ SPRITE_CACHE$
        +getMonsterSprite(String, int)$ BufferedImage
        +getMonsterSprite(String, int, int)$ BufferedImage
        +createHitFlashSprite(BufferedImage)$ BufferedImage
        +drawStageBackdrop(Graphics2D, int, int, int)$ void
        +getElementColor(Element)$ Color
    }

    class SoundGenerator {
        -boolean muted$
        -Clip bgmClip$
        +startBgm()$ void
        +stopBgm()$ void
        +toggleMute()$ boolean
        +isMuted()$ boolean
        +setMuted(boolean)$ void
        +playClick()$ void
        +playAttack()$ void
        +playCrit()$ void
        +playSkill(Element)$ void
        +playHeal()$ void
        +playBuff()$ void
        +playDefend()$ void
        +playVictory()$ void
        +playDefeat()$ void
    }

    class Constants {
        +int WINDOW_WIDTH$
        +int WINDOW_HEIGHT$
        +int TOTAL_STAGES$
        +int WAVES_PER_STAGE$
        +int MAX_MP$
    }

    Main ..> GameFrame : launches on EDT
    GameFrame *-- MainMenuPanel
    GameFrame *-- CharacterSelectionPanel
    GameFrame *-- BattlePanel
    GameFrame *-- RewardPanel
    GameFrame *-- ResultPanel
    UITheme *-- PixelButton
    MainMenuPanel ..> SpriteGenerator
    MainMenuPanel ..> SoundGenerator
    CharacterSelectionPanel ..> SpriteGenerator
    BattlePanel ..> SpriteGenerator
    BattlePanel ..> SoundGenerator
    BattlePanel ..> UITheme
    RewardPanel ..> UITheme
    ResultPanel ..> SpriteGenerator
    SpriteGenerator ..> Constants
```
