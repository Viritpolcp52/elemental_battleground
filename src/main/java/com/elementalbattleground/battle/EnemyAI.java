package com.elementalbattleground.battle;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;

/**
 * Coordinates enemy turn decision-making by delegating polymorphically to each {@link Enemy}
 * or {@link com.elementalbattleground.model.Boss} instance.
 */
public class EnemyAI {

    /**
     * Immutable representation of an enemy's chosen turn action.
     */
    public static final class EnemyDecision {
        private final Enemy.MoveType moveType;
        private final ActiveSkill specialSkill;

        /**
         * Constructs an {@code EnemyDecision}.
         *
         * @param moveType     selected action type
         * @param specialSkill chosen special skill if {@code moveType == SPECIAL}, otherwise {@code null}
         */
        public EnemyDecision(Enemy.MoveType moveType, ActiveSkill specialSkill) {
            this.moveType = moveType;
            this.specialSkill = specialSkill;
        }

        /**
         * Returns the selected enemy move type.
         *
         * @return move type
         */
        public Enemy.MoveType getMoveType() {
            return moveType;
        }

        /**
         * Returns the selected special skill, or {@code null} when not using a special move.
         *
         * @return special skill or {@code null}
         */
        public ActiveSkill getSpecialSkill() {
            return specialSkill;
        }
    }

    /**
     * Selects the next tactical decision for {@code enemy} against {@code target}.
     * Falls back to {@link Enemy.MoveType#ATTACK} if {@code SPECIAL} is chosen without a special skill.
     *
     * @param enemy      acting enemy
     * @param target     player monster
     * @param turnNumber current 1-based turn number
     * @return resolved {@link EnemyDecision}
     */
    public EnemyDecision decide(Enemy enemy, PlayerMonster target, int turnNumber) {
        if (enemy == null) {
            throw new IllegalArgumentException("Enemy cannot be null.");
        }
        int safeTurn = Math.max(1, turnNumber);
        Enemy.MoveType move = enemy.decideMove(safeTurn, target);
        if (move == null) {
            move = Enemy.MoveType.ATTACK;
        }

        ActiveSkill special = null;
        if (move == Enemy.MoveType.SPECIAL) {
            special = enemy.selectSpecialSkill(safeTurn);
            if (special == null) {
                move = Enemy.MoveType.ATTACK;
            }
        }
        return new EnemyDecision(move, special);
    }
}
