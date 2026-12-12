package com.elementalbattleground;

import com.elementalbattleground.factory.SkillFactory;
import com.elementalbattleground.game.RewardManager;
import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PassiveSkill;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.model.Skill;
import com.elementalbattleground.monster.FireMonster;
import com.elementalbattleground.monster.WaterMonster;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Skill}, {@link ActiveSkill}, {@link PassiveSkill},
 * {@link SkillFactory}, and {@link RewardManager}.
 */
@DisplayName("Skill System, SkillFactory & RewardManager Tests")
class SkillTest {

    @Test
    @DisplayName("SkillFactory provides all 5 active skills (20-35 MP) and 7 passive skills")
    void testSkillFactoryCatalogCompleteness() {
        List<ActiveSkill> actives = SkillFactory.getActiveRewardSkills();
        List<PassiveSkill> passives = SkillFactory.getPassiveRewardSkills();

        assertEquals(5, actives.size());
        assertEquals(7, passives.size());
        assertEquals(12, SkillFactory.getAllRewardSkills().size());

        for (ActiveSkill active : actives) {
            assertTrue(active.getMpCost() >= 20 && active.getMpCost() <= 35,
                    "Active skill MP cost should be 20-35: " + active.getName());
        }
        for (PassiveSkill passive : passives) {
            assertEquals(0, passive.getMpCost());
        }
    }

    @Test
    @DisplayName("Learning duplicate skills is prevented while valid passives enhance stats")
    void testLearnSkillsAndPassives() {
        PlayerMonster ignis = new FireMonster();

        Skill ironSkin = SkillFactory.createSkillById("passive_iron_skin");
        Skill powerUp = SkillFactory.createSkillById("passive_power_up");
        Skill vitality = SkillFactory.createSkillById("passive_vitality");
        Skill critBoost = SkillFactory.createSkillById("passive_critical_boost");
        Skill mastery = SkillFactory.createSkillById("passive_elemental_mastery");
        Skill regen = SkillFactory.createSkillById("passive_regeneration");
        Skill powerStrike = SkillFactory.createSkillById("active_power_strike");

        assertTrue(ignis.learnSkill(ironSkin));
        assertFalse(ignis.learnSkill(ironSkin), "Duplicate skill must not be learned twice");
        assertEquals(12, ignis.getEffectiveDefense(), "Iron Skin should add +4 DEF");

        assertTrue(ignis.learnSkill(powerUp));
        assertEquals(25, ignis.getEffectiveAttack(), "Power Up should add +5 ATK");

        assertTrue(ignis.learnSkill(vitality));
        assertEquals(125, ignis.getMaxHp(), "Vitality should add +25 Max HP");
        assertEquals(125, ignis.getCurrentHp(), "Vitality should heal the gained HP");

        assertTrue(ignis.learnSkill(critBoost));
        assertEquals(0.30, ignis.getCritChance(), 0.0001);

        assertTrue(ignis.learnSkill(mastery));
        assertEquals(0.25, ignis.getElementalMasteryBonus(), 0.0001);

        assertTrue(ignis.learnSkill(regen));
        assertEquals(6, ignis.getRegenerationAmount());

        assertTrue(ignis.learnSkill(powerStrike));
        assertEquals(2, ignis.getAllUsableActiveSkills().size(), "Signature + Power Strike");
    }

    @Test
    @DisplayName("Elemental Explosion adapts to the caster's elemental affinity")
    void testAdaptiveElementSkill() {
        ActiveSkill explosion = (ActiveSkill) SkillFactory.createSkillById("active_elemental_explosion");
        assertEquals(Element.FIRE, explosion.resolveElement(new FireMonster()));
        assertEquals(Element.WATER, explosion.resolveElement(new WaterMonster()));
    }

    @Test
    @DisplayName("RewardManager generates 3 non-duplicate cards mixing active and passive skills")
    void testRewardManagerGeneratesNonDuplicateMixedCards() {
        RewardManager rewardManager = new RewardManager(new Random(42));
        PlayerMonster aqua = new WaterMonster();

        List<Skill> choices = rewardManager.generateRewardChoices(aqua);
        assertEquals(3, choices.size());

        Set<String> ids = new HashSet<>();
        boolean hasActive = false;
        boolean hasPassive = false;
        for (Skill skill : choices) {
            assertTrue(ids.add(skill.getId()), "Reward cards must not contain duplicates");
            assertFalse(aqua.hasSkill(skill.getId()), "Reward must exclude already-owned skills (e.g., Aqua Wave)");
            if (skill instanceof ActiveSkill) {
                hasActive = true;
            } else if (skill instanceof PassiveSkill) {
                hasPassive = true;
            }
        }
        assertTrue(hasActive && hasPassive, "Reward selection should mix Active and Passive cards");
    }
}
