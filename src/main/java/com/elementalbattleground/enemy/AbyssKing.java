package com.elementalbattleground.enemy;

import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.Boss;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;

import java.util.List;

/**
 * Stage 3 Wave 3 Final Boss: Abyss King.
 * Neutral-element overlord wielding both {@code Shadow Strike} and {@code Dark Explosion}.
 */
public class AbyssKing extends Boss {

    /**
     * Creates the Abyss King final boss for Stage 3 Wave 3.
     */
    public AbyssKing() {
        super(
                "Abyss King",
                152,
                16,
                12,
                Element.NEUTRAL,
                3,
                "Supreme ruler of the Dark Realm commanding Shadow Strike and Dark Explosion.",
                List.of(
                        new ActiveSkill(
                                "boss_shadow_strike",
                                "Shadow Strike",
                                "Strikes cleanly through defenses for 1.45x Neutral damage.",
                                Element.NEUTRAL,
                                0,
                                1.45
                        ),
                        new ActiveSkill(
                                "boss_dark_explosion",
                                "Dark Explosion",
                                "Detonates abyssal void energy for 1.65x Neutral damage.",
                                Element.NEUTRAL,
                                0,
                                1.65
                        )
                )
        );
    }

    @Override
    public MoveType decideMove(int turnNumber, PlayerMonster target) {
        if (isEnraged() && turnNumber % 2 == 1) {
            return MoveType.SPECIAL;
        }
        if (turnNumber == 2 && !hasAttackBuff()) {
            return MoveType.BUFF;
        }
        if (turnNumber % 3 == 0) {
            return MoveType.SPECIAL;
        }
        if (turnNumber % 5 == 0) {
            return MoveType.DEFEND;
        }
        return MoveType.ATTACK;
    }

    @Override
    public ActiveSkill selectSpecialSkill(int turnNumber) {
        List<ActiveSkill> skills = getBossSkills();
        if (skills.isEmpty()) {
            return super.selectSpecialSkill(turnNumber);
        }
        // Alternate between Shadow Strike (index 0) and Dark Explosion (index 1),
        // favoring Dark Explosion when enraged on even turns.
        if (isEnraged() && skills.size() > 1 && turnNumber % 4 == 0) {
            return skills.get(1);
        }
        int index = (turnNumber / 3) % skills.size();
        return skills.get(index);
    }
}
