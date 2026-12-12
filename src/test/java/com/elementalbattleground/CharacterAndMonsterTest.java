package com.elementalbattleground;

import com.elementalbattleground.factory.MonsterFactory;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.monster.FireMonster;
import com.elementalbattleground.monster.GrassMonster;
import com.elementalbattleground.monster.WaterMonster;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link com.elementalbattleground.model.Character}, {@link PlayerMonster},
 * concrete starter subclasses, and {@link MonsterFactory}.
 */
@DisplayName("Character, Playable Monster & MonsterFactory Tests")
class CharacterAndMonsterTest {

    @Test
    @DisplayName("Starter monsters match exact base stats, elements, and signature skills")
    void testStarterMonsterSpecs() {
        PlayerMonster ignis = MonsterFactory.createMonster(MonsterFactory.MonsterType.IGNIS);
        assertInstanceOf(FireMonster.class, ignis);
        assertEquals(100, ignis.getMaxHp());
        assertEquals(20, ignis.getBaseAttack());
        assertEquals(8, ignis.getBaseDefense());
        assertEquals(Element.FIRE, ignis.getElement());
        assertEquals("Flame Burst", ignis.getSignatureSkill().getName());

        PlayerMonster aqua = MonsterFactory.createMonster(MonsterFactory.MonsterType.AQUA);
        assertInstanceOf(WaterMonster.class, aqua);
        assertEquals(120, aqua.getMaxHp());
        assertEquals(15, aqua.getBaseAttack());
        assertEquals(10, aqua.getBaseDefense());
        assertEquals(Element.WATER, aqua.getElement());
        assertEquals("Aqua Wave", aqua.getSignatureSkill().getName());

        PlayerMonster terra = MonsterFactory.createMonster(MonsterFactory.MonsterType.TERRA);
        assertInstanceOf(GrassMonster.class, terra);
        assertEquals(140, terra.getMaxHp());
        assertEquals(13, terra.getBaseAttack());
        assertEquals(13, terra.getBaseDefense());
        assertEquals(Element.GRASS, terra.getElement());
        assertEquals("Nature Guard", terra.getSignatureSkill().getName());
    }

    @Test
    @DisplayName("MonsterFactory creates monsters by element/string and rejects invalid inputs")
    void testMonsterFactoryVariants() {
        assertEquals("IGNIS", MonsterFactory.createMonster("fire").getName());
        assertEquals("AQUA", MonsterFactory.createMonster(Element.WATER).getName());
        assertEquals(3, MonsterFactory.createAllStarters().size());

        assertThrows(IllegalArgumentException.class, () -> MonsterFactory.createMonster(Element.NEUTRAL));
        assertThrows(IllegalArgumentException.class, () -> MonsterFactory.createMonster("UNKNOWN"));
    }

    @Test
    @DisplayName("HP and MP clamping prevents negative values or exceeding maximums")
    void testHpAndMpClamping() {
        PlayerMonster ignis = new FireMonster();

        ignis.receiveDamage(40);
        assertEquals(60, ignis.getCurrentHp());

        int healed = ignis.heal(100);
        assertEquals(40, healed);
        assertEquals(100, ignis.getCurrentHp());

        assertTrue(ignis.spendMp(35));
        assertEquals(65, ignis.getCurrentMp());
        assertFalse(ignis.spendMp(80));
        assertEquals(65, ignis.getCurrentMp());

        int restoredMp = ignis.restoreMp(50);
        assertEquals(35, restoredMp);
        assertEquals(100, ignis.getCurrentMp());

        ignis.receiveDamage(999);
        assertEquals(0, ignis.getCurrentHp());
        assertFalse(ignis.isAlive());
        assertEquals(0, ignis.heal(25), "Dead characters must not be healed");
    }

    @Test
    @DisplayName("Attack buff is non-stackable and expires after its turn duration ticks down")
    void testAttackBuffNonStackableAndExpiration() {
        PlayerMonster aqua = new WaterMonster();
        assertEquals(15, aqua.getEffectiveAttack());

        assertTrue(aqua.applyAttackBuff(1.30, 2));
        assertEquals(20, aqua.getEffectiveAttack());
        assertFalse(aqua.applyAttackBuff(1.30, 2), "Attack buff must not stack while active");

        aqua.tickTurnEffects();
        assertEquals(1, aqua.getAttackBuffTurns());
        assertTrue(aqua.hasAttackBuff());

        aqua.tickTurnEffects();
        assertEquals(0, aqua.getAttackBuffTurns());
        assertFalse(aqua.hasAttackBuff());
        assertEquals(15, aqua.getEffectiveAttack());
    }
}
