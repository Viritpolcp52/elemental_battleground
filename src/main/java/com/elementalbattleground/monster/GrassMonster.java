package com.elementalbattleground.monster;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Playable Grass-element monster: TERRA.
 * High-HP defensive vanguard capable of reinforcing armor with Nature Guard.
 */
public class GrassMonster extends PlayerMonster {

    /**
     * Creates TERRA with base stats (HP 140, ATK 13, DEF 13) and Nature Guard special.
     */
    public GrassMonster() {
        super(
                "TERRA",
                140,
                13,
                13,
                Element.GRASS,
                new ActiveSkill(
                        "sig_nature_guard",
                        "Nature Guard",
                        "Deals 0.90x Grass dmg, doubles DEF (+100% 2t), heals 25 HP & cleanses Burn/Poison/Chill.",
                        Element.GRASS,
                        20,
                        0.90,
                        25,
                        2.00,
                        2,
                        ActiveSkill.EffectType.SHIELD_AND_HEAL,
                        false
                )
        );
    }

    @Override
    public String getRoleTitle() {
        return "Verdant Titan";
    }

    @Override
    public String getTagline() {
        return "Resilient forest titan with impenetrable defensive shields.";
    }
}
