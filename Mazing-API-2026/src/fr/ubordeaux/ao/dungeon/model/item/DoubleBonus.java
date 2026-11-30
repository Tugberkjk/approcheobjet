package fr.ubordeaux.ao.dungeon.model.item;

import fr.ubordeaux.ao.dungeon.model.entity.Hero;

/**
 * Bonus doublé (pattern Decorator) : enveloppe un autre bonus, quel qu'il
 * soit, et l'applique deux fois.
 */
public final class DoubleBonus implements PowerUp {

    private final PowerUp inner;

    /** @param inner le bonus à doubler */
    public DoubleBonus(PowerUp inner) {
        this.inner = inner;
    }

    @Override
    public void applyTo(Hero hero) {
        inner.applyTo(hero);
        inner.applyTo(hero);
    }

    @Override
    public String description() {
        return "2 x " + inner.description();
    }
}
