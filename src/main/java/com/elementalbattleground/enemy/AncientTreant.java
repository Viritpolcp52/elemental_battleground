package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Boss;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;

import java.util.List;

/**
 * Stage 1 Wave 3 Boss: Ancient Treant.
 * Commands the Enchanted Forest and crushes intruders with Root Crush.
 */
public class AncientTreant extends Boss {

    /**
     * Creates the Ancient Treant boss for Stage 1 Wave 3.
     */
    public AncientTreant() {
        super(
                "Ancient Treant",
                100,
                12,
                9,
                Element.GRASS,
                1,
                "Ancient guardian of the Enchanted Forest wielding crushing roots.",
                List.of(new ActiveSkill(
                        "boss_root_crush",
                        "Root Crush",
                        "Slams colossal roots for 1.35x Grass damage.",
                        Element.GRASS,
                        0,
                        1.35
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
