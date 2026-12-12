package com.elementalbattleground.monster;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Playable Fire-element monster: IGNIS.
 * High attack glass-cannon specializing in explosive fire damage.
 */
public class FireMonster extends PlayerMonster {

    /**
     * Creates IGNIS with base stats (HP 100, ATK 20, DEF 8) and Flame Burst special.
     */
    public FireMonster() {
        super(
                "IGNIS",
                100,
                20,
                8,
                Element.FIRE,
                new ActiveSkill(
                        "sig_flame_burst",
                        "Flame Burst",
                        "Unleashes scorching fire dealing 1.60x Fire damage.",
                        Element.FIRE,
                        25,
                        1.60
                )
        );
    }

    @Override
    public String getRoleTitle() {
        return "Fire Striker";
    }

    @Override
    public String getTagline() {
        return "Fierce inferno striker with explosive Fire offense.";
    }
}
