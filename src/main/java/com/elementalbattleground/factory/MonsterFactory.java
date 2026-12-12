package com.elementalbattleground.factory;

import com.elementalbattleground.model.Element;
import com.elementalbattleground.model.PlayerMonster;
import com.elementalbattleground.monster.FireMonster;
import com.elementalbattleground.monster.GrassMonster;
import com.elementalbattleground.monster.WaterMonster;

import java.util.List;

/**
 * Factory responsible for instantiating playable {@link PlayerMonster} starters.
 */
public final class MonsterFactory {

    /**
     * Enumerates the selectable starter monster archetypes.
     */
    public enum MonsterType {
        IGNIS,
        AQUA,
        TERRA
    }

    private MonsterFactory() {
    }

    /**
     * Creates a playable monster by {@link MonsterType}.
     *
     * @param type starter monster archetype
     * @return newly instantiated {@link PlayerMonster}
     * @throws IllegalArgumentException if {@code type} is {@code null}
     */
    public static PlayerMonster createMonster(MonsterType type) {
        if (type == null) {
            throw new IllegalArgumentException("MonsterType cannot be null.");
        }
        return switch (type) {
            case IGNIS -> new FireMonster();
            case AQUA -> new WaterMonster();
            case TERRA -> new GrassMonster();
        };
    }

    /**
     * Creates a playable monster by elemental affinity.
     *
     * @param element {@link Element#FIRE}, {@link Element#WATER}, or {@link Element#GRASS}
     * @return newly instantiated {@link PlayerMonster}
     * @throws IllegalArgumentException if {@code element} does not correspond to a starter
     */
    public static PlayerMonster createMonster(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }
        return switch (element) {
            case FIRE -> new FireMonster();
            case WATER -> new WaterMonster();
            case GRASS -> new GrassMonster();
            case NEUTRAL -> throw new IllegalArgumentException("No starter monster exists for NEUTRAL element.");
        };
    }

    /**
     * Creates a playable monster by case-insensitive name or element string.
     *
     * @param nameOrElement monster name ({@code IGNIS}, {@code AQUA}, {@code TERRA}) or element
     * @return newly instantiated {@link PlayerMonster}
     */
    public static PlayerMonster createMonster(String nameOrElement) {
        if (nameOrElement == null || nameOrElement.isBlank()) {
            throw new IllegalArgumentException("Monster identifier cannot be blank.");
        }
        String normalized = nameOrElement.trim().toUpperCase();
        return switch (normalized) {
            case "IGNIS", "FIRE" -> new FireMonster();
            case "AQUA", "WATER" -> new WaterMonster();
            case "TERRA", "GRASS" -> new GrassMonster();
            default -> throw new IllegalArgumentException("Unknown starter monster: " + nameOrElement);
        };
    }

    /**
     * Returns fresh instances of all three playable starter monsters for selection UI.
     *
     * @return list containing IGNIS, AQUA, and TERRA
     */
    public static List<PlayerMonster> createAllStarters() {
        return List.of(new FireMonster(), new WaterMonster(), new GrassMonster());
    }
}
