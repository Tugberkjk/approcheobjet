package fr.ubordeaux.ao.dungeon.model.item;

import fr.ubordeaux.ao.dungeon.model.entity.Hero;

/**
 * Bonus qui augmente définitivement les points de vie maximum du héros (ses
 * points de vie actuels augmentent d'autant).
 */
public final class HealthBoost implements PowerUp {

    private final int amount;

    /** @param amount points de vie maximum ajoutés */
    public HealthBoost(int amount) {
        this.amount = amount;
    }

    @Override
    public void applyTo(Hero hero) {
        hero.increaseMaxHealth(amount);
    }

    @Override
    public String description() {
        return "+" + amount + " max HP";
    }
}
