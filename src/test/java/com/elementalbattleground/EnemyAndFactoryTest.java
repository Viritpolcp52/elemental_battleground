package com.elementalbattleground;

import com.elementalbattleground.battle.EnemyAI;
import com.elementalbattleground.enemy.*;
import com.elementalbattleground.factory.EnemyFactory;
import com.elementalbattleground.model.Boss;
import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.Enemy;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.monster.FireMonster;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EnemyFactory}, concrete {@link Enemy} and {@link Boss} implementations,
 * and {@link EnemyAI} polymorphic decision-making.
 */
@DisplayName("Enemy, Boss, EnemyFactory & EnemyAI Tests")
class EnemyAndFactoryTest {

    @Test
    @DisplayName("EnemyFactory spawns exact enemies and bosses for all 3 stages and 3 waves")
    void testAllNineWaveSpawns() {
        assertInstanceOf(ForestSlime.class, EnemyFactory.createEnemy(1, 1));
        assertInstanceOf(ThornBeast.class, EnemyFactory.createEnemy(1, 2));
        Enemy boss1 = EnemyFactory.createEnemy(1, 3);
        assertInstanceOf(AncientTreant.class, boss1);
        assertTrue(boss1.isBoss());
        assertEquals(Element.GRASS, boss1.getElement());

        assertInstanceOf(FireBat.class, EnemyFactory.createEnemy(2, 1));
        assertInstanceOf(LavaGolem.class, EnemyFactory.createEnemy(2, 2));
        Enemy boss2 = EnemyFactory.createEnemy(2, 3);
        assertInstanceOf(InfernoDragon.class, boss2);
        assertTrue(boss2.isBoss());
        assertEquals(Element.FIRE, boss2.getElement());

        Enemy wolf = EnemyFactory.createEnemy(3, 1);
        assertInstanceOf(ShadowWolf.class, wolf);
        assertEquals(Element.NEUTRAL, wolf.getElement());

        Enemy knight = EnemyFactory.createEnemy(3, 2);
        assertInstanceOf(DarkKnight.class, knight);
        assertEquals(Element.WATER, knight.getElement());
        assertEquals(Enemy.BehaviorType.DEFENSIVE, knight.getBehaviorType());

        Enemy finalBoss = EnemyFactory.createEnemy(3, 3);
        assertInstanceOf(AbyssKing.class, finalBoss);
        assertTrue(finalBoss.isBoss());
        assertEquals(Element.NEUTRAL, finalBoss.getElement());
        assertEquals(2, ((Boss) finalBoss).getBossSkills().size());
    }

    @Test
    @DisplayName("EnemyFactory rejects out-of-range stage or wave values")
    void testInvalidStageWaveThrows() {
        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEnemy(0, 1));
        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEnemy(4, 1));
        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEnemy(1, 0));
        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEnemy(1, 4));
    }

    @Test
    @DisplayName("Distinct enemy AI behaviors produce expected defend, buff, and boss special moves")
    void testEnemyAIDistinctBehaviors() {
        EnemyAI ai = new EnemyAI();
        PlayerMonster player = new FireMonster();

        // Defensive enemy Thorn Beast defends on turn 2
        ThornBeast thornBeast = new ThornBeast();
        assertEquals(Enemy.MoveType.DEFEND, ai.decide(thornBeast, player, 2).getMoveType());

        // Boss 1 Ancient Treant uses Root Crush on turn 3
        AncientTreant treant = new AncientTreant();
        EnemyAI.EnemyDecision treantDecision = ai.decide(treant, player, 3);
        assertEquals(Enemy.MoveType.SPECIAL, treantDecision.getMoveType());
        assertEquals("Root Crush", treantDecision.getSpecialSkill().getName());

        // Boss 3 Abyss King enters enraged mode below 50% HP and uses Shadow Strike / Dark Explosion
        AbyssKing abyssKing = new AbyssKing();
        assertFalse(abyssKing.isEnraged());
        abyssKing.receiveDamage(100);
        assertTrue(abyssKing.isEnraged());

        EnemyAI.EnemyDecision abyssTurn3 = ai.decide(abyssKing, player, 3);
        assertEquals(Enemy.MoveType.SPECIAL, abyssTurn3.getMoveType());
        assertEquals("Dark Explosion", abyssTurn3.getSpecialSkill().getName());

        EnemyAI.EnemyDecision abyssTurn3Enraged = ai.decide(abyssKing, player, 3);
        assertEquals(Enemy.MoveType.SPECIAL, abyssTurn3Enraged.getMoveType());

        // Verify Stage 2 & Stage 3 wave enemy AI decisions (FireBat, LavaGolem, InfernoDragon, ShadowWolf, DarkKnight)
        assertEquals(Enemy.MoveType.BUFF, ai.decide(new FireBat(), player, 2).getMoveType());
        assertEquals(Enemy.MoveType.DEFEND, ai.decide(new LavaGolem(), player, 4).getMoveType());
        assertEquals(Enemy.MoveType.SPECIAL, ai.decide(new LavaGolem(), player, 3).getMoveType());
        assertEquals("Meteor Flame", ai.decide(new InfernoDragon(), player, 3).getSpecialSkill().getName());
        assertEquals(Enemy.MoveType.BUFF, ai.decide(new ShadowWolf(), player, 1).getMoveType());
        assertEquals(Enemy.MoveType.SPECIAL, ai.decide(new ShadowWolf(), player, 3).getMoveType());
        assertEquals(Enemy.MoveType.DEFEND, ai.decide(new DarkKnight(), player, 2).getMoveType());
        assertEquals(Enemy.MoveType.SPECIAL, ai.decide(new DarkKnight(), player, 3).getMoveType());
    }
}
