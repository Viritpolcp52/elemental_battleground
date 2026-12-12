package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Stage 3 Wave 2 enemy: Dark Knight.
 * A defensive Water-element vanguard guarding the Abyss King's throne.
 */
public class DarkKnight extends Enemy {

    /**
     * Creates a Dark Knight for Stage 3 Wave 2.
     */
    public DarkKnight() {
        super(
                "Dark Knight",
                112,
                15,
                12,
                Element.WATER,
                BehaviorType.DEFENSIVE,
                "Fallen abyssal paladin clad in dark tideplate armor.",
                new ActiveSkill(
                        "enemy_abyssal_cleave",
                        "Abyssal Cleave",
                        "Slices with dark tide energy for 1.35x Water damage.",
                        Element.WATER,
                        0,
                        1.35
                )
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (turnNumber % 3 == 2) {
            return MoveType.DEFEND;
        }
        if (turnNumber % 3 == 0) {
            return MoveType.SPECIAL;
        }
        return MoveType.ATTACK;
    }
}
