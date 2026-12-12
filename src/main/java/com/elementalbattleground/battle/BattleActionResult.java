package com.elementalbattleground.battle;

import com.elementalbattleground.model.StatusEffect;

import java.util.Collections;
import java.util.List;

/**
 * Immutable summary of a single player or enemy turn action executed by {@link BattleSystem}.
 */
public final class BattleActionResult {

    private final boolean executed;
    private final String actorName;
    private final String actionName;
    private final int damageDealt;
    private final int hpHealed;
    private final boolean critical;
    private final String effectivenessMessage;
    private final boolean secondWindTriggered;
    private final boolean targetDefeated;
    private final StatusEffect inflictedStatus;
    private final int statusDamageToPlayer;
    private final int statusDamageToEnemy;
    private final List<String> logMessages;

    /**
     * Constructs a {@code BattleActionResult}.
     *
     * @param executed             whether the action was valid and executed
     * @param actorName            name of the acting character
     * @param actionName           name of the action or skill used
     * @param damageDealt          HP damage dealt to the target
     * @param hpHealed             HP restored to the actor
     * @param critical             whether the hit was a critical strike
     * @param effectivenessMessage elemental effectiveness message or empty string
     * @param secondWindTriggered  whether Second Wind saved the target from a fatal blow
     * @param targetDefeated       whether the target's HP reached 0
     * @param logMessages          combat log lines produced during this step
     */
    public BattleActionResult(
            boolean executed,
            String actorName,
            String actionName,
            int damageDealt,
            int hpHealed,
            boolean critical,
            String effectivenessMessage,
            boolean secondWindTriggered,
            boolean targetDefeated,
            List<String> logMessages) {
        this(executed, actorName, actionName, damageDealt, hpHealed, critical,
                effectivenessMessage, secondWindTriggered, targetDefeated,
                null, 0, 0, logMessages);
    }

    /**
     * Full constructor including status affliction and end-of-round status DoT damage.
     *
     * @param executed             whether the action was valid and executed
     * @param actorName            name of the acting character
     * @param actionName           name of the action or skill used
     * @param damageDealt          HP damage dealt to the target
     * @param hpHealed             HP restored to the actor
     * @param critical             whether the hit was a critical strike
     * @param effectivenessMessage elemental effectiveness message or empty string
     * @param secondWindTriggered  whether Second Wind saved the target from a fatal blow
     * @param targetDefeated       whether the target's HP reached 0
     * @param inflictedStatus      status effect newly inflicted during this action (or {@code null})
     * @param statusDamageToPlayer end-of-round status damage suffered by the player
     * @param statusDamageToEnemy  end-of-round status damage suffered by the enemy
     * @param logMessages          combat log lines produced during this step
     */
    public BattleActionResult(
            boolean executed,
            String actorName,
            String actionName,
            int damageDealt,
            int hpHealed,
            boolean critical,
            String effectivenessMessage,
            boolean secondWindTriggered,
            boolean targetDefeated,
            StatusEffect inflictedStatus,
            int statusDamageToPlayer,
            int statusDamageToEnemy,
            List<String> logMessages) {
        this.executed = executed;
        this.actorName = actorName != null ? actorName : "";
        this.actionName = actionName != null ? actionName : "";
        this.damageDealt = damageDealt;
        this.hpHealed = hpHealed;
        this.critical = critical;
        this.effectivenessMessage = effectivenessMessage != null ? effectivenessMessage : "";
        this.secondWindTriggered = secondWindTriggered;
        this.targetDefeated = targetDefeated;
        this.inflictedStatus = inflictedStatus;
        this.statusDamageToPlayer = Math.max(0, statusDamageToPlayer);
        this.statusDamageToEnemy = Math.max(0, statusDamageToEnemy);
        this.logMessages = logMessages != null
                ? Collections.unmodifiableList(logMessages)
                : Collections.emptyList();
    }

    /**
     * Convenience factory for rejected/invalid actions (e.g., insufficient MP or wrong turn phase).
     *
     * @param actorName name of the actor
     * @param reason    explanation message for the battle log
     * @return non-executed {@code BattleActionResult}
     */
    public static BattleActionResult rejected(String actorName, String reason) {
        return new BattleActionResult(
                false,
                actorName,
                "Rejected",
                0,
                0,
                false,
                "",
                false,
                false,
                List.of(reason)
        );
    }

    public boolean isExecuted() {
        return executed;
    }

    public String getActorName() {
        return actorName;
    }

    public String getActionName() {
        return actionName;
    }

    public int getDamageDealt() {
        return damageDealt;
    }

    public int getHpHealed() {
        return hpHealed;
    }

    public boolean isCritical() {
        return critical;
    }

    public String getEffectivenessMessage() {
        return effectivenessMessage;
    }

    public boolean isSecondWindTriggered() {
        return secondWindTriggered;
    }

    public boolean isTargetDefeated() {
        return targetDefeated;
    }

    public StatusEffect getInflictedStatus() {
        return inflictedStatus;
    }

    public int getStatusDamageToPlayer() {
        return statusDamageToPlayer;
    }

    public int getStatusDamageToEnemy() {
        return statusDamageToEnemy;
    }

    public List<String> getLogMessages() {
        return logMessages;
    }
}
