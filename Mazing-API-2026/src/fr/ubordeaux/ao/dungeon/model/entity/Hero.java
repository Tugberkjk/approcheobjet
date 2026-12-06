package fr.ubordeaux.ao.dungeon.model.entity;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.level.Level;

/**
 * Le héros, contrôlé par le joueur.
 *
 * <p>Le contrôleur ne le déplace pas directement : il enregistre seulement
 * les intentions du joueur (direction voulue, coup demandé). Le héros les
 * exécute lui-même dès qu'il est prêt, dans {@link #act(Level)}.</p>
 */
public final class Hero extends GameCharacter {

    private static final int MAX_HEALTH = 100;
    private static final int ATTACK_POWER = 20;
    private static final double SPEED = 2.0;
    /** Durée de l'animation CRUSADER_ATTACK de Mazing (18 images à 24 images/s). */
    private static final double ATTACK_DURATION = 0.75;
    private static final double ATTACK_COOLDOWN = 0.9;

    private Direction wantedDirection;
    private boolean attackWanted;
    private boolean blockWanted;
    private boolean sprintWanted;

    public Hero(Position start) {
        super(Team.HEROES, start, MAX_HEALTH, ATTACK_POWER, SPEED, ATTACK_DURATION, ATTACK_COOLDOWN);
    }

    @Override
    public CharacterType getType() {
        return CharacterType.HERO;
    }

    /**
     * Enregistre la direction demandée par le joueur.
     *
     * @param direction la direction de la flèche enfoncée, ou {@code null} pour s'arrêter
     */
    public void setWantedDirection(Direction direction) {
        wantedDirection = direction;
    }

    /** Enregistre un coup d'épée demandé par le joueur ; il sera donné dès que possible. */
    public void requestAttack() {
        attackWanted = true;
    }

    /** @param blocking vrai tant que le joueur maintient la touche du bouclier */
    public void setBlocking(boolean blocking) {
        blockWanted = blocking;
    }

    /** @param sprinting vrai tant que le joueur maintient la touche du sprint */
    public void setSprinting(boolean sprinting) {
        sprintWanted = sprinting;
    }

    /** @return la vitesse de marche, doublée quand le héros court (touche S maintenue) */
    @Override
    protected double movementSpeed() {
        return getState() == CharacterState.RUNNING ? 2.0 * super.movementSpeed() : super.movementSpeed();
    }

    /**
     * Ordre de priorité des intentions du joueur :
     * <ol>
     *   <li>le bouclier : tant qu'il est levé, le héros ne frappe pas et les
     *       flèches servent seulement à se tourner ;</li>
     *   <li>le coup d'épée : s'il faut encore attendre la fin du délai entre
     *       deux coups, le héros attend sur place ;</li>
     *   <li>le déplacement.</li>
     * </ol>
     */
    @Override
    protected void act(Level level) {
        if (blockWanted) {
            attackWanted = false;
            if (wantedDirection != null) {
                turnTo(wantedDirection);
            }
            raiseShield();
            return;
        }
        lowerShield();
        if (attackWanted) {
            if (attack(level)) {
                attackWanted = false;
            }
            return;
        }
        if (wantedDirection != null) {
            tryMove(wantedDirection, level, sprintWanted);
        }
    }
}
