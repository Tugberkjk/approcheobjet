package fr.ubordeaux.ao.dungeon.model.entity;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.ai.MovementStrategy;
import fr.ubordeaux.ao.dungeon.model.level.Level;

/**
 * Araignée : un monstre qui mord le héros quand il est juste à côté d'elle,
 * et se déplace sinon selon sa stratégie de déplacement (pattern Strategy).
 */
public final class Spider extends GameCharacter {

    private static final double SPEED = 1.5;
    /** Durée de l'animation SPIDER_ATTACK de Mazing (8 images à 24 images/s). */
    private static final double ATTACK_DURATION = 0.35;
    /**
     * Délai entre deux morsures. Juste après une morsure, il laisse au héros
     * le temps de réagir, de frapper une fois (0,75 s) puis de lever son
     * bouclier avant la morsure suivante, même avec un temps de réaction
     * d'une demi-seconde.
     */
    private static final double ATTACK_COOLDOWN = 2.4;

    private final MovementStrategy movement;

    /**
     * @param start       case de départ
     * @param maxHealth   points de vie
     * @param attackPower dégâts infligés par une morsure
     * @param movement    façon de choisir ses déplacements
     */
    public Spider(Position start, int maxHealth, int attackPower, MovementStrategy movement) {
        super(Team.MONSTERS, start, maxHealth, attackPower, SPEED, ATTACK_DURATION, ATTACK_COOLDOWN);
        this.movement = movement;
    }

    @Override
    public CharacterType getType() {
        return CharacterType.SPIDER;
    }

    @Override
    protected void act(Level level) {
        Direction towardsHero = directionToAdjacentHero(level);
        if (towardsHero != null) {
            turnTo(towardsHero);
            attack(level);
            return;
        }
        Direction direction = movement.nextDirection(this, level);
        if (direction != null) {
            tryMove(direction, level);
        }
    }

    /**
     * @return la direction du héros s'il est vivant, sur une case voisine et
     *         sans mur entre eux ; {@code null} sinon
     */
    private Direction directionToAdjacentHero(Level level) {
        Hero hero = level.getHero();
        Direction direction = getPosition().directionTo(hero.getPosition());
        boolean reachable = direction != null && level.getMaze().canMove(getPosition(), direction);
        return hero.isAlive() && reachable ? direction : null;
    }
}
