package fr.ubordeaux.ao.dungeon.model.item;

import fr.ubordeaux.ao.dungeon.model.entity.Hero;

/** Bonus qui augmente définitivement les dégâts du héros. */
public final class AttackBoost implements PowerUp {

    private final int amount;

    /** @param amount dégâts ajoutés à chaque coup */
    public AttackBoost(int amount) {
        this.amount = amount;
    }

    @Override
    public void applyTo(Hero hero) {
        hero.increaseAttackPower(amount);
    }

    @Override
    public String description() {
        return "+" + amount + " attack";
    }
}
