package com.elementalbattleground;

import com.elementalbattleground.model.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Element}, verifying the 4-element combat triangle,
 * neutral matchups, and battle log effectiveness callouts.
 */
@DisplayName("Element System Tests")
class ElementTest {

    @Test
    @DisplayName("Elemental triangle advantages return 1.5x and SUPER EFFECTIVE!")
    void testElementalAdvantages() {
        assertEquals(1.5, Element.FIRE.getMultiplierAgainst(Element.GRASS));
        assertEquals(1.5, Element.GRASS.getMultiplierAgainst(Element.WATER));
        assertEquals(1.5, Element.WATER.getMultiplierAgainst(Element.FIRE));

        assertTrue(Element.FIRE.isEffectiveAgainst(Element.GRASS));
        assertEquals("SUPER EFFECTIVE!", Element.FIRE.getEffectivenessMessage(Element.GRASS));
        assertEquals("SUPER EFFECTIVE!", Element.GRASS.getEffectivenessMessage(Element.WATER));
        assertEquals("SUPER EFFECTIVE!", Element.WATER.getEffectivenessMessage(Element.FIRE));
    }

    @Test
    @DisplayName("Elemental disadvantages return 0.75x and NOT VERY EFFECTIVE!")
    void testElementalDisadvantages() {
        assertEquals(0.75, Element.GRASS.getMultiplierAgainst(Element.FIRE));
        assertEquals(0.75, Element.WATER.getMultiplierAgainst(Element.GRASS));
        assertEquals(0.75, Element.FIRE.getMultiplierAgainst(Element.WATER));

        assertTrue(Element.FIRE.isWeakAgainst(Element.WATER));
        assertEquals("NOT VERY EFFECTIVE!", Element.FIRE.getEffectivenessMessage(Element.WATER));
        assertEquals("NOT VERY EFFECTIVE!", Element.WATER.getEffectivenessMessage(Element.GRASS));
        assertEquals("NOT VERY EFFECTIVE!", Element.GRASS.getEffectivenessMessage(Element.FIRE));
    }

    @Test
    @DisplayName("Neutral and same-element matchups return 1.0x with empty effectiveness callout")
    void testNeutralAndSameElementMatchups() {
        for (Element e : Element.values()) {
            assertEquals(1.0, Element.NEUTRAL.getMultiplierAgainst(e));
            assertEquals(1.0, e.getMultiplierAgainst(Element.NEUTRAL));
            assertEquals(1.0, e.getMultiplierAgainst(e));
            assertEquals("", Element.NEUTRAL.getEffectivenessMessage(e));
            assertEquals("", e.getEffectivenessMessage(Element.NEUTRAL));
            assertEquals("", e.getEffectivenessMessage(e));
        }
    }
}
