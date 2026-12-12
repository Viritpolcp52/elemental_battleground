package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Stage 1 Wave 2 enemy: Thorn Beast.
 * A defensive Grass beast that braces behind thorny bark every few turns.
 */
public class ThornBeast extends Enemy {

    /**
     * Creates a Thorn Beast for Stage 1 Wave 2.
     */
    public ThornBeast() {
        super(
                "Thorn Beast",
                84,
                12,
                9,
                Element.GRASS,
                BehaviorType.DEFENSIVE,
                "An armored briar hound that raises thorns to mitigate incoming hits.",
                new ActiveSkill(
                        "enemy_thorn_ram",
                        "Thorn Ram",
                        "Charges with spiked vines for 1.3x Grass damage.",
                        Element.GRASS,
                        0,
                        1.30
                )
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (turnNumber % 3 == 2) {
            return MoveType.DEFEND;
        }
        if (turnNumber % 4 == 0) {
            return MoveType.SPECIAL;
        }
        return MoveType.ATTACK;
    }
}
