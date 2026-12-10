package com.monsterarena.factory;

import com.monsterarena.model.ActiveSkill;
import com.monsterarena.model.Element;
import com.monsterarena.model.PassiveSkill;
import com.monsterarena.model.Skill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Factory providing all unlockable active and passive reward skills in Monster Arena.
 */
public final class SkillFactory {

    private static final Map<String, Skill> SKILL_REGISTRY = new LinkedHashMap<>();

    static {
        // 5 Unlockable Active Skills (20-35 MP)
        register(new ActiveSkill(
                "active_power_strike",
                "Power Strike",
                "Delivers a crushing blow dealing 1.65x Neutral damage.",
                Element.NEUTRAL,
                25,
                1.65
        ));
        register(new ActiveSkill(
                "active_fire_burst",
                "Fire Burst",
                "Erupts in flames dealing 1.70x Fire damage.",
                Element.FIRE,
                25,
                1.70
        ));
        register(new ActiveSkill(
                "sig_aqua_wave",
                "Aqua Wave",
                "Crashes a tidal wave for 1.35x Water damage and restores 22 HP.",
                Element.WATER,
                25,
                1.35,
                22,
                1.0,
                0,
                ActiveSkill.EffectType.DAMAGE_AND_HEAL,
                false
        ));
        register(new ActiveSkill(
                "active_nature_slash",
                "Nature Slash",
                "Strikes with razor leaves dealing 1.70x Grass damage.",
                Element.GRASS,
                25,
                1.70
        ));
        register(new ActiveSkill(
                "active_elemental_explosion",
                "Elemental Explosion",
                "Channels pure elemental fury dealing 2.15x damage of your element.",
                Element.NEUTRAL,
                35,
                2.15,
                0,
                1.0,
                0,
                ActiveSkill.EffectType.DAMAGE,
                true
        ));

        // 7 Unlockable Passive Skills
        register(new PassiveSkill(
                "passive_iron_skin",
                "Iron Skin",
                "Permanently increases DEF by +4.",
                PassiveSkill.EffectType.IRON_SKIN,
                4
        ));
        register(new PassiveSkill(
                "passive_power_up",
                "Power Up",
                "Permanently increases ATK by +5.",
                PassiveSkill.EffectType.POWER_UP,
                5
        ));
        register(new PassiveSkill(
                "passive_vitality",
                "Vitality",
                "Permanently increases Max HP by +25 and heals 25 HP.",
                PassiveSkill.EffectType.VITALITY,
                25
        ));
        register(new PassiveSkill(
                "passive_regeneration",
                "Regeneration",
                "Restores 6 HP at the end of every turn in battle.",
                PassiveSkill.EffectType.REGENERATION,
                6
        ));
        register(new PassiveSkill(
                "passive_critical_boost",
                "Critical Boost",
                "Increases critical hit chance by +15%.",
                PassiveSkill.EffectType.CRITICAL_BOOST,
                0.15
        ));
        register(new PassiveSkill(
                "passive_elemental_mastery",
                "Elemental Mastery",
                "Increases elemental advantage bonus damage by +25%.",
                PassiveSkill.EffectType.ELEMENTAL_MASTERY,
                0.25
        ));
        register(new PassiveSkill(
                "passive_second_wind",
                "Second Wind",
                "Once per battle, survive a fatal hit with 25% Max HP.",
                PassiveSkill.EffectType.SECOND_WIND,
                0.25
        ));
    }

    private SkillFactory() {
        // Utility factory class
    }

    private static void register(Skill skill) {
        SKILL_REGISTRY.put(skill.getId(), skill);
    }

    /**
     * Returns an unmodifiable list of all 12 reward skills (5 active + 7 passive).
     *
     * @return all reward skills
     */
    public static List<Skill> getAllRewardSkills() {
        return Collections.unmodifiableList(new ArrayList<>(SKILL_REGISTRY.values()));
    }

    /**
     * Returns all unlockable active reward skills.
     *
     * @return list of active reward skills
     */
    public static List<ActiveSkill> getActiveRewardSkills() {
        List<ActiveSkill> actives = new ArrayList<>();
        for (Skill skill : SKILL_REGISTRY.values()) {
            if (skill instanceof ActiveSkill active) {
                actives.add(active);
            }
        }
        return Collections.unmodifiableList(actives);
    }

    /**
     * Returns all unlockable passive reward skills.
     *
     * @return list of passive reward skills
     */
    public static List<PassiveSkill> getPassiveRewardSkills() {
        List<PassiveSkill> passives = new ArrayList<>();
        for (Skill skill : SKILL_REGISTRY.values()) {
            if (skill instanceof PassiveSkill passive) {
                passives.add(passive);
            }
        }
        return Collections.unmodifiableList(passives);
    }

    /**
     * Looks up a reward skill by its unique ID.
     *
     * @param id skill identifier
     * @return matching {@link Skill}
     * @throws IllegalArgumentException if no skill matches {@code id}
     */
    public static Skill createSkillById(String id) {
        Skill skill = SKILL_REGISTRY.get(id);
        if (skill == null) {
            throw new IllegalArgumentException("Unknown skill ID: " + id);
        }
        return skill;
    }
}
