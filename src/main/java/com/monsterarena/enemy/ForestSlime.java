package com.monsterarena.enemy;

import com.monsterarena.model.Element;
import com.monsterarena.model.Enemy;
import com.monsterarena.model.PlayerMonster;

/**
 * Stage 1 Wave 1 enemy: Forest Slime.
 * A straightforward Grass-element creature that favors regular attacks.
 */
public class ForestSlime extends Enemy {

    /**
     * Creates a Forest Slime for Stage 1 Wave 1.
     */
    public ForestSlime() {
        super(
                "Forest Slime",
                64,
                11,
                5,
                Element.GRASS,
                BehaviorType.NORMAL,
                "A bouncy woodland slime that attacks relentlessly.",
                null
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (getCurrentHp() < getMaxHp() * 0.25 && turnNumber % 3 == 0) {
            return MoveType.DEFEND;
        }
        return MoveType.ATTACK;
    }
}
