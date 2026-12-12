package com.elementalbattleground.enemy;

import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Stage 2 Wave 1 enemy: Fire Bat.
 * An aggressive Fire flyer that boosts its attack and strikes swiftly.
 */
public class FireBat extends Enemy {

    /**
     * Creates a Fire Bat for Stage 2 Wave 1.
     */
    public FireBat() {
        super(
                "Fire Bat",
                86,
                15,
                7,
                Element.FIRE,
                BehaviorType.NORMAL,
                "A swift cinder-winged bat that shrieks to empower its swoop.",
                null
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (turnNumber == 2 && !hasAttackBuff()) {
            return MoveType.BUFF;
        }
        return MoveType.ATTACK;
    }
}
