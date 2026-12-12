package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Stage 2 Wave 2 enemy: Lava Golem.
 * A high-defense Fire sentinel that alternates defensive stances and magma strikes.
 */
public class LavaGolem extends Enemy {

    /**
     * Creates a Lava Golem for Stage 2 Wave 2.
     */
    public LavaGolem() {
        super(
                "Lava Golem",
                90,
                12,
                9,
                Element.FIRE,
                BehaviorType.DEFENSIVE,
                "Molten stone colossus with high armor and scorching slams.",
                new ActiveSkill(
                        "enemy_magma_slam",
                        "Magma Slam",
                        "Crushes foes with molten fists for 1.25x Fire damage.",
                        Element.FIRE,
                        0,
                        1.25
                )
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (turnNumber % 3 == 1 && turnNumber > 1) {
            return MoveType.DEFEND;
        }
        if (turnNumber % 3 == 0) {
            return MoveType.SPECIAL;
        }
        return MoveType.ATTACK;
    }
}
