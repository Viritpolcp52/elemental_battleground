# รายงานโครงงาน (Project Report): ELEMENTAL BATTLEGROUND

**รูปแบบโปรแกรม:** เกม 2D Turn-Based RPG (Java 17+, Java Swing, Maven, JUnit 5)  
**ความละเอียดหน้าจอ:** `960 x 540` พิกเซล (Custom Pixel-Art Sprites + Bundled Starter Sprites & 8-Bit Chiptune Audio แบบ Self-Contained 100% ภายใน JAR)

---

## 1. คู่มือวิธีการใช้งานโปรแกรม (User Manual)

### 1.1 การเปิดใช้งานเกม (How to Launch)
- **วิธีที่ 1 — รันจากไฟล์ Executable JAR (แนะนำสำหรับทดสอบ Standalone):**
  1. คัดลอกไฟล์ [`release/ElementalBattleground.jar`](release/ElementalBattleground.jar) ไปวางในโฟลเดอร์ใดก็ได้ (ไม่ต้องมีไฟล์รูปหรือเสียงแนบไปด้วย)
  2. ดับเบิลคลิกไฟล์ `ElementalBattleground.jar` หรือเปิด Terminal/PowerShell ในโฟลเดอร์นั้นแล้วรันคำสั่ง:
     ```powershell
     java -jar ElementalBattleground.jar
     ```
- **วิธีที่ 2 — รันผ่าน IntelliJ IDEA:**
  - เปิดโปรเจกต์ `elemental_battleground` แล้วกด Run ที่คลาส `com.elementalbattleground.main.Main`

---

### 1.2 หน้าเมนูหลัก (Main Menu)
เมื่อเปิดเกมจะพบหน้าต่าง **ELEMENTAL BATTLEGROUND** พร้อมเสียงเพลงประกอบ 8-Bit BGM:
- **START GAME:** เริ่มต้นการผจญภัยและเข้าสู่หน้าเลือกมอนสเตอร์
- **HOW TO PLAY:** เปิดหน้าต่างสรุปกติกา ระบบธาตุ สถานะผิดปกติ และปุ่มคำสั่งทั้งหมด
- **SOUND: ON / OFF:** เปิดหรือปิดเสียงเพลง BGM และเอฟเฟกต์เสียง SFX ทั้งหมดได้ตลอดเวลา
- **EXIT:** ปิดโปรแกรมอย่างปลอดภัย

---

### 1.3 การเลือกตัวละครเริ่มต้น (Character Selection)
ผู้เล่นเลือกมอนสเตอร์คู่ใจ 1 ตัวจาก 3 สายธาตุ:
1. **IGNIS (ธาตุไฟ - FIRE):** `HP 100 | ATK 20 | DEF 8`
   - *ท่าไม้ตายประจำตัว:* **Flame Burst (25 MP)** — โจมตีธาตุไฟรุนแรง `1.60x` (มีโอกาสติดสถานะไฟเผา)
2. **AQUA (ธาตุน้ำ - WATER):** `HP 120 | ATK 15 | DEF 10`
   - *ท่าไม้ตายประจำตัว:* **Aqua Wave (25 MP)** — โจมตีธาตุน้ำ `1.35x` พร้อมฟื้นฟูเลือด `+22 HP`
3. **TERRA (ธาตุพืช - GRASS):** `HP 140 | ATK 13 | DEF 13`
   - *ท่าไม้ตายประจำตัว:* **Nature Guard (20 MP)** — โจมตีธาตุพืช `0.90x`, เพิ่มเกราะ `+100% DEF` นาน 2 เทิร์น, ฟื้นฟู `+25 HP` และล้างสถานะผิดปกติทั้งหมด

กดปุ่ม **`CHOOSE [ชื่อตัวละคร]`** เพื่อเข้าสู่สนามประลองด่านที่ 1 หรือกด **`< BACK`** เพื่อกลับเมนูหลัก

---

### 1.4 ระบบการต่อสู้ ระบบธาตุ และสถานะผิดปกติ (Battle System)
บนหน้าจอต่อสู้ (Battle Screen):
- **ด้านบน:** แสดงชื่อด่าน (`Stage 1–3`), ลำดับ `Wave 1–3` (`Battle 1–9`), จำนวน Passive Skills และปุ่ม **`SFX: ON/OFF`**
- **การ์ดสถานะซ้าย/ขวา:** แสดงหลอด HP, หลอด MP (สูงสุด 100 MP) ป้ายบัฟ `[DEF]`, `[+ATK]`, `[+DEF]` และไอคอนสถานะผิดปกติพร้อมจำนวนเทิร์น (`2t` สำหรับไฟเผา/หนาวเหน็บ/พิษ)
- **ด้านล่างซ้าย:** **Battle Log** แสดงรายละเอียดดาเมจ, `CRITICAL HIT!`, `SUPER EFFECTIVE!`, `NOT VERY EFFECTIVE!` และดาเมจจากสถานะท้ายเทิร์น
- **ด้านล่างขวา (ปุ่มคำสั่งในเทิร์นผู้เล่น):**
  - **ATTACK:** โจมตีปกติตามธาตุของตัวละคร (โอกาสคริติคอลพื้นฐาน `15%` แรงขึ้น `1.5x`)
  - **DEFEND:** ตั้งการ์ดป้องกัน ลดดาเมจที่จะได้รับในเทิร์นถัดไปของศัตรูลง **`50%`**
  - **HEAL +25 (2/2):** ฟื้นฟูเลือด **`+25 HP`** (จำกัดสูงสุด **2 ครั้งต่อ 1 การต่อสู้** และรีเซ็ตใหม่ทุก Wave)
  - **BUFF (+30%):** เพิ่มพลังโจมตี **`+30% ATK`** เป็นเวลา **2 เทิร์น** (กดซ้ำซ้อนทับไม่ได้ขณะบัฟยังทำงานอยู่)
  - **SKILLS:** เปิดเมนูย่อยเลือกใช้ท่าไม้ตายประจำตัวและ Active Skills ที่ปลดล็อกมา (ใช้ `20–35 MP`)

#### ระบบชนะทางธาตุ (Elemental Matrix)
- **`FIRE > GRASS`**, **`GRASS > WATER`**, **`WATER > FIRE`**
  - ชนะทาง: ดาเมจ **`x1.5`** (แสดง `SUPER EFFECTIVE!`)
  - แพ้ทาง: ดาเมจ **`x0.75`** (แสดง `NOT VERY EFFECTIVE!`)
- **`NEUTRAL` (ไร้ธาตุ - ด่าน 3 Dark Realm):** โจมตีและรับดาเมจ **`x1.0`** กับทุกธาตุ

#### ระบบสถานะผิดปกติแบบคิดเป็นเปอร์เซ็นต์ (Elemental Status Effects)
ทุกธาตุมีโอกาสติดสถานะเท่าเทียมกัน คือ **โจมตีปกติ 15% / สกิลธาตุ 40%** นาน **2 เทิร์น**:
- **ไฟเผา (`BURN` - ธาตุไฟ):** เน้นดาเมจเผาไหม้สูงสุด ลดเลือด **`7% ของ Max HP`** ต่อเทิร์น (ขั้นต่ำ 4) พร้อมเอฟเฟกต์เปลวไฟบนตัวละครและป้าย `[BURN]`
- **หนาวเหน็บ (`CHILL` - ธาตุน้ำ):** ลดพลังโจมตีเป้าหมาย **`-20% ATK`** และทำดาเมจน้ำแข็ง **`4% ของ Max HP`** ต่อเทิร์น (ขั้นต่ำ 3) พร้อมเกล็ดหิมะและป้าย `[CHILL]`
- **พิษกัดกร่อน (`POISON` - ธาตุพืช):** ลดเกราะป้องกันเป้าหมาย **`-20% DEF`** และลดเลือด **`5% ของ Max HP`** ต่อเทิร์น (ขั้นต่ำ 4) พร้อมฟองพิษสีเขียวและป้าย `[PSN]`

---

### 1.5 โครงสร้างด่านทั้ง 3 ด่าน และการเลือกรางวัล (Stages & Skill Rewards)
เกมประกอบด้วย **3 Stages × 3 Waves = 9 การต่อสู้** (Wave ที่ 3 ของทุกด่านคือ **Stage Boss** ซึ่งเมื่อเลือดต่ำกว่า 50% จะเข้าสู่โหมด **ENRAGED!**):
- **Stage 1 — Enchanted Forest (Grass):** `Forest Slime` → `Thorn Beast` → **Boss: `Ancient Treant`** (*Root Crush*)
- **Stage 2 — Volcanic Land (Fire):** `Fire Bat` → `Lava Golem` → **Boss: `Inferno Dragon`** (*Meteor Flame*)
- **Stage 3 — Dark Realm (Neutral/Water):** `Shadow Wolf` → `Dark Knight` → **Final Boss: `Abyss King`** (*Shadow Strike* & *Dark Explosion*)

**หลังชนะใน Wave 1–8:**
- ฟื้นฟู **`+20 MP`** และฟื้นฟูเลือด (`+10% Max HP` หลัง Wave ปกติ / `+25% Max HP` หลังปราบบอสด่าน 1–2)
- เข้าสู่หน้า **Skill Reward Selection** สุ่มการ์ดสกิล **3 ใบที่ไม่ซ้ำกัน** และไม่ซ้ำกับสกิลที่มีอยู่ ผสมระหว่าง:
  - **Active Skills (5 ท่า):** *Power Strike, Fire Burst, Aqua Wave, Nature Slash, Elemental Explosion*
  - **Passive Skills (7 ท่า):** *Iron Skin (+4 DEF), Power Up (+5 ATK), Vitality (+25 Max HP), Regeneration (+6 HP/turn), Critical Boost (+15% Crit), Elemental Mastery (+25% Advantage Bonus), Second Wind (รอดตาย 1 ครั้งต่อการต่อสู้ด้วยเลือด 25% Max HP)*
- เมื่อปราบ **Abyss King (Wave 9)** สำเร็จ จะเข้าสู่หน้าจอชัยชนะ **`CLEAR GAME!`** (หรือหาก HP เหลือ 0 จะเข้าสู่หน้า **`GAME OVER`**) ซึ่งสามารถกด **`PLAY AGAIN`** หรือ **`MAIN MENU`** เพื่อเริ่มรอบใหม่ได้ทันที

---

## 2. เอกสารอธิบายโค้ด (JavaDoc API Documentation)

เอกสารอธิบายคลาส อินเทอร์เฟซ อีนัม และเมธอดทั้งหมดของโปรเจกต์ในรูปแบบ **HTML JavaDoc** สามารถเปิดดูได้จากลิงก์ด้านล่างนี้:

- **[เปิดเอกสาร JavaDoc หลัก (docs/javadoc/index.html)](docs/javadoc/index.html)**
- สรุปรายแพ็กเกจ:
  - [`com.elementalbattleground.main`](docs/javadoc/com/elementalbattleground/main/package-summary.html) — จุดเริ่มต้นโปรแกรมบน Swing EDT
  - [`com.elementalbattleground.model`](docs/javadoc/com/elementalbattleground/model/package-summary.html) — โมเดลหลัก (`Character`, `PlayerMonster`, `Enemy`, `Boss`, `Skill`, `ActiveSkill`, `PassiveSkill`, `Element`, `StatusEffect`)
  - [`com.elementalbattleground.monster`](docs/javadoc/com/elementalbattleground/monster/package-summary.html) — มอนสเตอร์ผู้เล่นทั้ง 3 ตัว (`FireMonster`, `WaterMonster`, `GrassMonster`)
  - [`com.elementalbattleground.enemy`](docs/javadoc/com/elementalbattleground/enemy/package-summary.html) — ศัตรูและบอสทั้ง 9 คลาสพร้อม AI เฉพาะตัว
  - [`com.elementalbattleground.factory`](docs/javadoc/com/elementalbattleground/factory/package-summary.html) — คลาสสร้างออบเจกต์ (`MonsterFactory`, `EnemyFactory`, `SkillFactory`)
  - [`com.elementalbattleground.battle`](docs/javadoc/com/elementalbattleground/battle/package-summary.html) — เครื่องยนต์การต่อสู้ (`BattleSystem`, `DamageCalculator`, `EnemyAI`, `TurnManager`, `BattleListener`)
  - [`com.elementalbattleground.game`](docs/javadoc/com/elementalbattleground/game/package-summary.html) — ระบบจัดการด่านและรางวัล (`GameManager`, `StageManager`, `WaveManager`, `RewardManager`)
  - [`com.elementalbattleground.ui`](docs/javadoc/com/elementalbattleground/ui/package-summary.html) — หน้าจอ Custom Swing UI ทั้งหมด
  - [`com.elementalbattleground.util`](docs/javadoc/com/elementalbattleground/util/package-summary.html) — ตัวสร้างภาพ Pixel-Art (`SpriteGenerator`), เสียง 8-Bit (`SoundGenerator`) และค่าคงที่ (`Constants`)

---

## 3. การออกแบบเชิงวัตถุ (OOP Principles & Architecture)

### 3.1 Inheritance (การสืบทอดคลาส และเหตุผลที่เลือกใช้)
- **โครงสร้างที่ใช้:**
  - `Character` (Abstract Class) เป็นคลาสแม่ของตัวละครทุกตัวในสนามรบ สืบทอดต่อไปยัง:
    1. `PlayerMonster` (Abstract) → `FireMonster`, `WaterMonster`, `GrassMonster`
    2. `Enemy` (Abstract) → ศัตรูทั่วไป 6 คลาส (`ForestSlime`, `ThornBeast`, `FireBat`, `LavaGolem`, `ShadowWolf`, `DarkKnight`) และ `Boss` (Abstract) → บอส 3 คลาส (`AncientTreant`, `InfernoDragon`, `AbyssKing`)
- **เหตุผลที่ใช้ Inheritance:**
  - ลดการเขียนโค้ดซ้ำซ้อน (Code Reuse) เพราะทั้งผู้เล่น ศัตรู และบอส ต่างมีคุณสมบัติพื้นฐานร่วมกัน คือ `maxHp`, `currentHp`, `baseAttack`, `baseDefense`, `element`, การตั้งการ์ด `defending`, บัฟ `attackBuff`/`defenseBuff` และสถานะ `burn`/`poison`/`chill`
  - แยกความสามารถเฉพาะกลุ่มอย่างเป็นลำดับชั้น เช่น เฉพาะ `PlayerMonster` เท่านั้นที่มีระบบ `MP`, โควตา `HEAL` 2 ครั้ง และการเรียนรู้ `Skill` ส่วน `Boss` ขยายต่อจาก `Enemy` เพื่อรองรับหลายสกิล (`bossSkills`) และโหมด `isEnraged()` เมื่อเลือดต่ำกว่า 50%

### 3.2 Interface (การใช้อินเทอร์เฟซ และเหตุผลที่เลือกใช้)
1. **`Skill` Interface:**
   - มี `ActiveSkill` และ `PassiveSkill` มา `implements`
   - **เหตุผล:** สกิลกดใช้ (เสีย MP เพื่อโจมตี/ฮีล/กางเกราะ) และสกิลติดตัว (เพิ่มสเตตัสถาวร/รีเจน/กันตาย) มีการทำงานภายในต่างกัน แต่ระบบสุ่มการ์ดรางวัล (`RewardManager`) และคลังสกิล (`SkillFactory`) จำเป็นต้องจัดการสกิลทั้งสองชนิดร่วมกันใน `List<Skill>` เดียวกันโดยไม่ต้องผูกติดกับคลาสใดคลาสหนึ่ง
2. **`BattleListener` Interface:**
   - **เหตุผล:** ใช้รูปแบบ Observer เพื่อแยกตรรกะการต่อสู้ใน `BattleSystem` ออกจากชั้นแสดงผล UI ทำให้ `BattleSystem` ไม่มีโค้ด Swing ปะปนและนำมาทดสอบด้วย JUnit 5 ได้ 100%

### 3.3 Polymorphism (พอลิมอร์ฟิซึม และการนำไปใช้งาน)
1. **Method Overriding (Runtime Polymorphism):**
   - `Enemy.decideMove(int turnNumber, PlayerMonster target)`: ศัตรูและบอสทั้ง 9 คลาส Override เมธอดนี้เพื่อสร้างรูปแบบ AI ที่แตกต่างกัน (สายโจมตี สายป้องกัน สายบัฟ และบอสคลั่ง) โดย `EnemyAI` เรียกผ่านตัวแปรชนิด `Enemy` เพียงรูปแบบเดียว
   - `AbyssKing.selectSpecialSkill(int)` และ `Boss.isBoss()` / `getRoleTitle()`: บอสสุดท้าย Override เพื่อสลับใช้ท่า *Shadow Strike* และ *Dark Explosion*
   - `PlayerMonster.getEffectiveAttack()`, `getEffectiveDefense()`, `receiveDamage(int)`: Override จาก `Character` เพื่อนำโบนัสจาก `PassiveSkill` (*Power Up*, *Iron Skin*) และระบบรอดตาย *Second Wind* มาคำนวณร่วมโดยอัตโนมัติ
2. **Subtype / Interface Polymorphism:**
   - `PlayerMonster.learnSkill(Skill)` รับพารามิเตอร์เป็น Interface `Skill` รองรับทั้ง `ActiveSkill` และ `PassiveSkill`
   - `MonsterFactory.createMonster(...)` คืนค่าเป็น `PlayerMonster` และ `EnemyFactory.createEnemy(...)` คืนค่าเป็น `Enemy` (ซึ่งใน Wave 3 คือออบเจกต์ `Boss`)

### 3.4 Access Modifiers & Encapsulation (การกำหนดขอบเขตการเข้าถึงข้อมูล)
- **`private`:** ฟิลด์ข้อมูลทั้งหมดในทุกคลาส (`Character`, `PlayerMonster`, `Enemy`, `Boss`, `ActiveSkill`, `PassiveSkill` ฯลฯ) เป็น `private` ทั้งหมด เพื่อป้องกันการแก้ไขค่า HP/MP ทะลุขีดจำกัดจากภายนอก รวมถึงใช้ `private` Constructor ในคลาส Utility/Factory (`Constants`, `MonsterFactory`, `EnemyFactory`, `SkillFactory`, `SpriteGenerator`, `SoundGenerator`) เพื่อป้องกันการ `new` ออบเจกต์โดยไม่จำเป็น
- **`protected`:** ใช้กับ Constructor ของ Abstract Class (`Character`, `PlayerMonster`, `Enemy`, `Boss`) และเมธอดตัวช่วยภายใน `Character` เช่น `clampHp`, `setMaxHp`, `setCurrentHp`, `applyAttackBuffInternal` เพื่อให้เฉพาะคลาสลูกเรียกปรับค่าได้อย่างปลอดภัยภายใต้การตรวจสอบขอบเขตข้อมูล
- **`public`:** เปิดเฉพาะ API ที่จำเป็นสำหรับชั้นอื่นเรียกใช้งาน และคืนค่า Collection เป็น `Collections.unmodifiableList(...)` เสมอเพื่อรักษาความสมบูรณ์ของข้อมูลภายใน

---

## 4. การทดสอบด้วย JUnit 5 และเหตุผลในการออกแบบชุดทดสอบ

ชุดทดสอบทั้งหมดอยู่ใน `src/test/java/com/elementalbattleground/` รวม **7 คลาสทดสอบ (30 Test Cases — ผ่าน 100%)** ครอบคลุมทุกคลาสที่ทำหน้าที่ Logic โดยไม่มีการพึ่งพา UI:

1. **`ElementTest` (3 tests):** ทดสอบตารางชนะทาง/แพ้ทางธาตุทั้ง 4 ธาตุ (`1.5x`, `0.75x`, `1.0x`) และข้อความ `SUPER EFFECTIVE!` / `NOT VERY EFFECTIVE!` เพื่อยืนยันว่าหัวใจของเกมธาตุคำนวณไม่ผิดพลาด
2. **`CharacterAndMonsterTest` (4 tests):** ทดสอบค่าสเตตัสเริ่มต้นของ `IGNIS`, `AQUA`, `TERRA`, การสร้างผ่าน `MonsterFactory`, การจำกัดขอบเขต HP/MP (`clamp`) และกฎบัฟโจมตีห้ามซ้อนทับ (`non-stackable`)
3. **`EnemyAndFactoryTest` (3 tests):** ทดสอบการสร้างศัตรูครบทั้ง 3 ด่าน × 3 เวฟผ่าน `EnemyFactory`, การตรวจจับ Exception เมื่อใส่เลขด่านผิด และการตัดสินใจของ `EnemyAI` ครบทุกตัวรวมถึงโหมด `Enraged` ของบอส
4. **`SkillTest` (4 tests):** ทดสอบ `SkillFactory` (5 Active + 7 Passive), การป้องกันการเรียนสกิลซ้ำ, ผลของ Passive ทุกชนิด, สกิลปรับธาตุตามผู้ใช้ (*Elemental Explosion*) และการสุ่มการ์ดรางวัล 3 ใบไม่ซ้ำของ `RewardManager`
5. **`DamageCalculatorTest` (4 tests):** ใช้ Deterministic `Random` ทดสอบสูตรดาเมจในทุกกรณี ทั้งชนะทาง แพ้ทาง คริติคอล (`1.5x`), ตั้งการ์ดป้องกัน (`50%`) และโบนัสจาก *Elemental Mastery*
6. **`BattleSystemTest` (8 tests):** ทดสอบลำดับเทิร์นที่เข้มงวด (`TurnManager`), การห้ามกดปุ่มซ้ำนอกเทิร์น, โควตา `HEAL` 2 ครั้ง, ระยะเวลา `BUFF` 2 เทิร์นโจมตี, การหัก MP ของสกิล, *Regeneration*, *Second Wind* และสถานะแบบเปอร์เซ็นต์ที่เท่าเทียมกันทั้ง 3 ธาตุ (`BURN 7%`, `CHILL -20% ATK & 4%`, `POISON -20% DEF & 5%`)
7. **`GameManagerTest` (4 tests):** ทดสอบการเปลี่ยนสถานะเกมตั้งแต่เมนูหลักจนจบ Wave 9 (`VICTORY`) และกรณีแพ้ (`GAME_OVER`), การฟื้น MP/HP หลังจบเวฟ และการจำลองการต่อสู้จริงยืนยันว่า **มอนสเตอร์เริ่มต้นทั้ง 3 ตัว (`IGNIS`, `AQUA`, `TERRA`) สามารถเคลียร์เกมถึงด่านสุดท้ายได้ครบทุกตัว**

---

## 5. แผนภาพ UML (UML Class Diagrams)

แผนภาพ UML ฉบับเต็มครบทั้ง 48 คลาส (แยกเป็น 3 ระบบย่อยเพื่อความชัดเจน) อยู่ในไฟล์ **[UML.md](UML.md)**
