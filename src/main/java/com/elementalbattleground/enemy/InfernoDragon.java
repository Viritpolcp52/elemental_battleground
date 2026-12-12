package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Boss;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;

import java.util.List;

/**
 * Stage 2 Wave 3 Boss: Inferno Dragon.
 * Sovereign of the Volcanic Land wielding devastating Meteor Flame attacks.
 */
public class InfernoDragon extends Boss {

    /**
     * Creates the Inferno Dragon boss for Stage 2 Wave 3.
     */
    public InfernoDragon() {
        super(
                "Inferno Dragon",
                112,
                14,
                10,
                Element.FIRE,
                2,
                "Apex wyrm of the Volcanic Land raining down Meteor Flame.",
                List.of(new ActiveSkill(
                        "boss_meteor_flame",
                        "Meteor Flame",
                        "Calls down volcanic meteors for 1.40x Fire damage.",
                        Element.FIRE,
                        0,
                        1.40
                ))
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (isEnraged() && turnNumber % 2 == 1) {
            return MoveType.SPECIAL;
        }
        if (turnNumber % 3 == 0) {
            return MoveType.SPECIAL;
        }
        return MoveType.ATTACK;
    }
}
