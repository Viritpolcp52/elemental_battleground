package com.elementalbattleground.game;

import com.elementalbattleground.factory.SkillFactory;
import com.elementalbattleground.model.ActiveSkill;
import com.elementalbattleground.model.PassiveSkill;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.model.Skill;
import com.elementalbattleground.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates non-duplicate skill reward choices after winning Waves 1-8,
 * mixing {@link ActiveSkill} and {@link PassiveSkill} cards whenever available.
 */
public class RewardManager {

    private final Random random;

    /**
     * Creates a {@code RewardManager} using a default {@link Random} source.
     */
    public RewardManager() {
        this(new Random());
    }

    /**
     * Creates a {@code RewardManager} with an injectable {@link Random} for deterministic testing.
     *
     * @param random random generator used to shuffle candidate skills
     */
    public RewardManager(Random random) {
        this.random = random != null ? random : new Random();
    }

    /**
     * Generates up to {@link Constants#REWARD_CARD_COUNT} (3) distinct reward skills that
     * {@code player} does not already own, mixing active and passive skills when both pools exist.
     *
     * @param player active player monster
     * @return unmodifiable list of up to 3 non-duplicate reward skills
     */
    public List<Skill> generateRewardChoices(PlayerMonster player) {
        if (player == null) {
            throw new IllegalArgumentException("PlayerMonster cannot be null.");
        }

        List<Skill> availableActives = new ArrayList<>();
        List<Skill> availablePassives = new ArrayList<>();

        for (Skill skill : SkillFactory.getAllRewardSkills()) {
            if (!player.hasSkill(skill.getId())) {
                if (skill instanceof ActiveSkill) {
                    availableActives.add(skill);
                } else if (skill instanceof PassiveSkill) {
                    availablePassives.add(skill);
                }
            }
        }

        Collections.shuffle(availableActives, random);
        Collections.shuffle(availablePassives, random);

        List<Skill> selected = new ArrayList<>();
        // Ensure a mix of Active and Passive cards when both pools still have unlearned skills.
        if (!availableActives.isEmpty() && !availablePassives.isEmpty()) {
            selected.add(availableActives.remove(0));
            selected.add(availablePassives.remove(0));
        }

        List<Skill> remainingPool = new ArrayList<>();
        remainingPool.addAll(availableActives);
        remainingPool.addAll(availablePassives);
        Collections.shuffle(remainingPool, random);

        while (selected.size() < Constants.REWARD_CARD_COUNT && !remainingPool.isEmpty()) {
            selected.add(remainingPool.remove(0));
        }

        // Shuffle final presentation order so Active/Passive positions vary.
        Collections.shuffle(selected, random);
        return Collections.unmodifiableList(selected);
    }

    /**
     * Applies the player's selected reward skill to their monster.
     *
     * @param player      target player monster
     * @param chosenSkill selected reward skill
     * @return {@code true} if the skill was newly learned
     */
    public boolean applyReward(PlayerMonster player, Skill chosenSkill) {
        if (player == null || chosenSkill == null) {
            return false;
        }
        return player.learnSkill(chosenSkill);
    }
}
