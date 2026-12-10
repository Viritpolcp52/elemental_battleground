package com.monsterarena;

import com.monsterarena.battle.DamageCalculator;
import com.monsterarena.battle.DamageResult;
import com.monsterarena.enemy.ForestSlime;
import com.monsterarena.enemy.ShadowWolf;
import com.monsterarena.factory.SkillFactory;
import com.monsterarena.model.Element;
import com.monsterarena.model.Enemy;
import com.monsterarena.model.PlayerMonster;
import com.monsterarena.monster.FireMonster;
import com.monsterarena.monster.WaterMonster;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DamageCalculator} and {@link DamageResult},
 * verifying elemental scaling, critical strikes, defense mitigation, defending stance,
 * and passive mastery bonuses.
 */
@DisplayName("DamageCalculator Tests")
class DamageCalculatorTest {

    @Test
    @DisplayName("Advantageous attack applies 1.5x multiplier and SUPER EFFECTIVE! callout")
    void testAdvantageDamageCalculation() {
        DamageCalculator calculator = new DamageCalculator();
        PlayerMonster ignis = new FireMonster(); // 20 ATK, FIRE
        Enemy slime = new ForestSlime();       // 5 DEF, GRASS

        // Base raw = 20 - (5 * 0.4) = 18.0; * 1.5 = 27
        DamageResult result = calculator.calculateFixedDamage(ignis, slime, Element.FIRE, 1.0, false);
        assertEquals(27, result.getDamage());
        assertEquals(1.5, result.getElementalMultiplier());
        assertEquals("SUPER EFFECTIVE!", result.getEffectivenessMessage());
        assertFalse(result.isCritical());
    }

    @Test
    @DisplayName("Disadvantageous attack applies 0.75x multiplier and NOT VERY EFFECTIVE!")
    void testDisadvantageDamageCalculation() {
        DamageCalculator calculator = new DamageCalculator();
        PlayerMonster aqua = new WaterMonster(); // 15 ATK, WATER
        Enemy slime = new ForestSlime();         // 4 DEF, GRASS

        // Base raw = 15 - (4 * 0.4) = 13.4; * 0.75 = 10.05 -> 10
        DamageResult result = calculator.calculateFixedDamage(aqua, slime, Element.WATER, 1.0, false);
        assertEquals(10, result.getDamage());
        assertEquals(0.75, result.getElementalMultiplier());
        assertEquals("NOT VERY EFFECTIVE!", result.getEffectivenessMessage());
    }

    @Test
    @DisplayName("Critical hits multiply damage by 1.5x and defending halves damage")
    void testCriticalAndDefendingModifiers() {
        DamageCalculator calculator = new DamageCalculator();
        PlayerMonster ignis = new FireMonster();
        Enemy wolf = new ShadowWolf(); // 8 DEF, NEUTRAL

        // Base raw = 20 - (8 * 0.4) = 16.8; * 1.0 (Neutral) * 1.5 (Crit) = 25.2 -> 25
        DamageResult critHit = calculator.calculateFixedDamage(ignis, wolf, Element.FIRE, 1.0, true);
        assertEquals(25, critHit.getDamage());
        assertTrue(critHit.isCritical());

        wolf.setDefending(true);
        // 16.4 * 1.0 * 1.5 * 0.5 = 12.3 -> 12
        DamageResult defendedCrit = calculator.calculateFixedDamage(ignis, wolf, Element.FIRE, 1.0, true);
        assertEquals(12, defendedCrit.getDamage());
        assertTrue(defendedCrit.isTargetDefending());
    }

    @Test
    @DisplayName("Elemental Mastery increases advantage multiplier and deterministic Random controls crit roll")
    void testElementalMasteryAndCritRoll() {
        PlayerMonster ignis = new FireMonster();
        ignis.learnSkill(SkillFactory.createSkillById("passive_elemental_mastery"));
        Enemy slime = new ForestSlime();

        // Deterministic Random returning 0.0 triggers crit (< 0.15)
        DamageCalculator alwaysCritCalc = new DamageCalculator(new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        });

        DamageResult result = alwaysCritCalc.calculateDamage(ignis, slime, Element.FIRE, 1.0, true);
        assertTrue(result.isCritical());
        assertEquals(1.75, result.getElementalMultiplier(), 0.0001);
        // 18.0 * 1.75 * 1.5 = 47.25 -> 47
        assertEquals(47, result.getDamage());
    }
}
