package com.monsterarena.factory;

import com.monsterarena.enemy.AbyssKing;
import com.monsterarena.enemy.AncientTreant;
import com.monsterarena.enemy.DarkKnight;
import com.monsterarena.enemy.FireBat;
import com.monsterarena.enemy.ForestSlime;
import com.monsterarena.enemy.InfernoDragon;
import com.monsterarena.enemy.LavaGolem;
import com.monsterarena.enemy.ShadowWolf;
import com.monsterarena.enemy.ThornBeast;
import com.monsterarena.model.Enemy;

/**
 * Factory responsible for spawning enemies and stage bosses across all 3 stages and 3 waves.
 */
public final class EnemyFactory {

    private EnemyFactory() {
        // Utility factory class
    }

    /**
     * Creates the enemy assigned to the given stage and wave.
     *
     * @param stage stage index (1 = Enchanted Forest, 2 = Volcanic Land, 3 = Dark Realm)
     * @param wave  wave index (1-2 = normal/defensive enemies, 3 = Stage Boss)
     * @return instantiated {@link Enemy} or {@link com.monsterarena.model.Boss}
     * @throws IllegalArgumentException if {@code stage} or {@code wave} is outside 1..3
     */
    public static Enemy createEnemy(int stage, int wave) {
        if (stage < 1 || stage > 3 || wave < 1 || wave > 3) {
            throw new IllegalArgumentException(
                    String.format("Invalid stage/wave (%d, %d). Expected stage 1-3 and wave 1-3.", stage, wave)
            );
        }
        return switch (stage) {
            case 1 -> switch (wave) {
                case 1 -> new ForestSlime();
                case 2 -> new ThornBeast();
                case 3 -> new AncientTreant();
                default -> throw new IllegalStateException("Unexpected wave: " + wave);
            };
            case 2 -> switch (wave) {
                case 1 -> new FireBat();
                case 2 -> new LavaGolem();
                case 3 -> new InfernoDragon();
                default -> throw new IllegalStateException("Unexpected wave: " + wave);
            };
            case 3 -> switch (wave) {
                case 1 -> new ShadowWolf();
                case 2 -> new DarkKnight();
                case 3 -> new AbyssKing();
                default -> throw new IllegalStateException("Unexpected wave: " + wave);
            };
            default -> throw new IllegalStateException("Unexpected stage: " + stage);
        };
    }

    /**
     * Returns the themed name of the specified stage.
     *
     * @param stage stage index (1-3)
     * @return stage display name
     */
    public static String getStageName(int stage) {
        return switch (stage) {
            case 1 -> "Stage 1: Enchanted Forest";
            case 2 -> "Stage 2: Volcanic Land";
            case 3 -> "Stage 3: Dark Realm";
            default -> throw new IllegalArgumentException("Invalid stage: " + stage);
        };
    }
}
