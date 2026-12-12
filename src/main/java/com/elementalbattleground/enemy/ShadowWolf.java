package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Stage 3 Wave 1 enemy: Shadow Wolf.
 * A Neutral-element predator of the Dark Realm with fierce offense.
 */
public class ShadowWolf extends Enemy {

    /**
     * Creates a Shadow Wolf for Stage 3 Wave 1.
     */
    public ShadowWolf() {
        super(
                "Shadow Wolf",
                98,
                16,
                9,
                Element.NEUTRAL,
                BehaviorType.NORMAL,
                "A phantom hound that hunts in darkness with Neutral shadow fangs.",
                new ActiveSkill(
                        "enemy_shadow_fang",
                        "Shadow Fang",
                        "Lunges from the dark for 1.35x Neutral damage.",
                        Element.NEUTRAL,
                        0,
                        1.35
                )
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (turnNumber == 1 && !hasAttackBuff()) {
            return MoveType.BUFF;
        }
        if (turnNumber % 3 == 0) {
            return MoveType.SPECIAL;
        }
        return MoveType.ATTACK;
    }
}
