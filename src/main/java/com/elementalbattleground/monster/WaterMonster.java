package com.elementalbattleground.monster;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Playable Water-element monster: AQUA.
 * Balanced bruiser combining steady water attacks with self-sustain.
 */
public class WaterMonster extends PlayerMonster {

    /**
     * Creates AQUA with base stats (HP 120, ATK 15, DEF 10) and Aqua Wave special.
     */
    public WaterMonster() {
        super(
                "AQUA",
                120,
                15,
                10,
                Element.WATER,
                new ActiveSkill(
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
                )
        );
    }

    @Override
    public String getRoleTitle() {
        return "Tidal Mystic";
    }

    @Override
    public String getTagline() {
        return "Balanced water guardian with healing tidal waves.";
    }
}
