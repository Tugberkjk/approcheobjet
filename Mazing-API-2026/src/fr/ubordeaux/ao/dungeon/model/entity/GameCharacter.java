package fr.ubordeaux.ao.dungeon.model.entity;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.level.Level;
import fr.ubordeaux.ao.dungeon.model.observer.Subject;

/**
 * Personnage du jeu : le héros ou un monstre.
 *
 * <p>Un personnage se déplace de case en case. Dès qu'un déplacement
 * commence, {@link #getPosition()} renvoie la case d'arrivée (elle est ainsi
 * réservée : personne d'autre ne peut y entrer), tandis que
 * {@link #getPreciseX()} et {@link #getPreciseY()} renvoient la position
 * intermédiaire, utilisée par la vue pour animer le trajet.</p>
 *
 * <p>{@link #update(double, Level)} applique le pattern <em>Template
 * Method</em> : l'ordre des étapes d'une mise à jour est fixé ici, et chaque
 * sous-classe définit seulement sa prise de décision dans {@link #act(Level)}.</p>
 */
public abstract class GameCharacter extends Subject {

    /** Durée, en secondes, pendant laquelle un personnage touché ne peut plus agir. */
    public static final double HURT_DURATION = 0.4;

    private final Team team;
    private final double speed;
    private final double attackDuration;
    private final double attackCooldown;

    private int maxHealth;
    private int health;
    private int attackPower;

    private Position position;
    private Position previousPosition;
    /** Avancement du déplacement en cours : 0 au départ, 1 à l'arrivée. */
    private double moveProgress = 1.0;
    private Direction facing = Direction.SOUTH;
    private CharacterState state = CharacterState.IDLE;
    /** Temps restant, en secondes, dans l'état ATTACKING ou HURT. */
    private double stateTimer;
    /** Temps restant, en secondes, avant de pouvoir donner un nouveau coup. */
    private double cooldownTimer;
    /** Nombre de coups arrêtés par le bouclier (la vue joue un son quand il augmente). */
    private int blockedHits;

    /**
     * @param team           camp du personnage
     * @param start          case de départ
     * @param maxHealth      points de vie maximum (et initiaux)
     * @param attackPower    dégâts infligés par un coup
     * @param speed          vitesse de déplacement, en cases par seconde
     * @param attackDuration durée d'un coup, en secondes
     * @param attackCooldown délai minimal entre le début de deux coups, en secondes
     */
    protected GameCharacter(Team team, Position start, int maxHealth, int attackPower, double speed, double attackDuration, double attackCooldown) {
        if (maxHealth <= 0 || attackPower < 0 || speed <= 0) {
            throw new IllegalArgumentException("Caractéristiques de personnage invalides");
        }
        this.team = team;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.attackPower = attackPower;
        this.speed = speed;
        this.attackDuration = attackDuration;
        this.attackCooldown = attackCooldown;
        this.position = start;
        this.previousPosition = start;
    }

    // ------------------------------------------------------------------
    // Mise à jour (Template Method)
    // ------------------------------------------------------------------

    /**
     * Fait évoluer le personnage pendant {@code dt} secondes, puis prévient
     * ses observateurs (la vue).
     *
     * @param dt    temps écoulé depuis la mise à jour précédente, en secondes
     * @param level le niveau dans lequel se trouve le personnage
     */
    public final void update(double dt, Level level) {
        if (isAlive()) {
            updateTimers(dt);
            updateMovement(dt);
            if (isReadyToAct()) {
                act(level);
            }
        }
        notifyObservers();
    }

    /**
     * Décide de la prochaine action (se déplacer, frapper, attendre...).
     * Appelée seulement quand le personnage est prêt : ni en mouvement,
     * ni en train de frapper, ni étourdi.
     */
    protected abstract void act(Level level);

    /** @return la sorte de personnage (la vue s'en sert pour choisir son apparence) */
    public abstract CharacterType getType();

    private boolean isReadyToAct() {
        return !isMoving()
                && (state == CharacterState.IDLE
                        || state == CharacterState.WALKING
                        || state == CharacterState.BLOCKING
                        || state == CharacterState.RUNNING);
    }

    private void updateTimers(double dt) {
        cooldownTimer = Math.max(0, cooldownTimer - dt);
        if (state == CharacterState.ATTACKING || state == CharacterState.HURT) {
            stateTimer -= dt;
            if (stateTimer <= 0) {
                state = isMoving() ? CharacterState.WALKING : CharacterState.IDLE;
            }
        }
    }

    /** Fait avancer le déplacement en cours. */
    private void updateMovement(double dt) {
        if (!isMoving()) {
            return;
        }
        moveProgress = Math.min(1.0, moveProgress + movementSpeed() * dt);
        if (!isMoving() && (state == CharacterState.WALKING || state == CharacterState.RUNNING)) {
            state = CharacterState.IDLE;
        }
    }

    // ------------------------------------------------------------------
    // Actions utilisables par les sous-classes
    // ------------------------------------------------------------------

    /**
     * Commence un déplacement vers la case voisine dans la direction donnée,
     * si elle est libre. Le personnage se tourne vers cette direction dans
     * tous les cas.
     *
     * @param direction direction du déplacement
     * @param level     le niveau dans lequel se trouve le personnage
     * @param running   vrai pour courir : le personnage passe dans l'état
     *                  {@link CharacterState#RUNNING} au lieu de
     *                  {@link CharacterState#WALKING} (une sous-classe peut alors
     *                  aller plus vite en redéfinissant {@link #movementSpeed()})
     * @return vrai si le déplacement a commencé
     */
    protected boolean tryMove(Direction direction, Level level, boolean running) {
        turnTo(direction);
        if (!level.canEnter(position, direction)) {
            return false;
        }
        previousPosition = position;
        position = position.next(direction);
        moveProgress = 0.0;
        state = running ? CharacterState.RUNNING : CharacterState.WALKING;
        return true;
    }

    /**
     * Commence un déplacement en marchant (voir {@link #tryMove(Direction, Level, boolean)}).
     *
     * @return vrai si le déplacement a commencé
     */
    protected boolean tryMove(Direction direction, Level level) {
        return tryMove(direction, level, false);
    }

    /**
     * Donne un coup vers la case située devant le personnage. Si un ennemi s'y
     * trouve, sans mur entre les deux, il reçoit le coup (voir
     * {@link #receiveHit(GameCharacter)}).
     *
     * @return vrai si le coup a été donné, faux s'il faut encore attendre
     */
    protected boolean attack(Level level) {
        if (cooldownTimer > 0) {
            return false;
        }
        state = CharacterState.ATTACKING;
        stateTimer = attackDuration;
        cooldownTimer = attackCooldown;
        GameCharacter target = level.characterInFront(this);
        if (target != null && isEnemyOf(target)) {
            target.receiveHit(this);
        }
        return true;
    }

    /** Tourne le personnage vers une direction, sans le déplacer. */
    protected void turnTo(Direction direction) {
        facing = direction;
    }

    /** Lève le bouclier (ou le garde levé) : le personnage reste sur place. */
    protected void raiseShield() {
        state = CharacterState.BLOCKING;
    }

    /** Baisse le bouclier s'il était levé. */
    protected void lowerShield() {
        if (state == CharacterState.BLOCKING) {
            state = CharacterState.IDLE;
        }
    }

    /** @return la vitesse de déplacement, en cases par seconde */
    protected double movementSpeed() {
        return speed;
    }

    // ------------------------------------------------------------------
    // Effets reçus de l'extérieur
    // ------------------------------------------------------------------

    /**
     * Reçoit un coup de {@code attacker}. Le coup est arrêté, sans aucun
     * dégât, si le bouclier est levé et que l'attaquant est juste en face ;
     * sinon le personnage perd autant de points de vie que la force de
     * l'attaquant.
     */
    public void receiveHit(GameCharacter attacker) {
        if (isShieldFacing(attacker)) {
            blockedHits++;
        } else {
            takeDamage(attacker.getAttackPower());
        }
    }

    private boolean isShieldFacing(GameCharacter attacker) {
        return state == CharacterState.BLOCKING
                && position.next(facing).equals(attacker.getPosition());
    }

    /**
     * Retire des points de vie. À 0 point de vie, le personnage meurt ; sinon
     * il est étourdi pendant {@link #HURT_DURATION} secondes.
     */
    private void takeDamage(int amount) {
        if (!isAlive()) {
            return;
        }
        health = Math.max(0, health - amount);
        if (health == 0) {
            state = CharacterState.DEAD;
            // Tué en marchant : il s'arrête net sur sa case d'arrivée.
            previousPosition = position;
            moveProgress = 1.0;
        } else {
            state = CharacterState.HURT;
            stateTimer = HURT_DURATION;
        }
    }

    /** Rend tous ses points de vie au personnage. */
    public void restoreFullHealth() {
        health = maxHealth;
    }

    /** Augmente les points de vie maximum, et les points de vie actuels d'autant. */
    public void increaseMaxHealth(int amount) {
        maxHealth += amount;
        health += amount;
    }

    /** Augmente les dégâts infligés par chaque coup. */
    public void increaseAttackPower(int amount) {
        attackPower += amount;
    }

    /**
     * Place immédiatement le personnage sur une case, sans animation
     * (utilisé au début d'un niveau).
     */
    public void placeAt(Position cell) {
        position = cell;
        previousPosition = cell;
        moveProgress = 1.0;
        stateTimer = 0;
        cooldownTimer = 0;
        if (isAlive()) {
            state = CharacterState.IDLE;
        }
    }

    // ------------------------------------------------------------------
    // Consultation
    // ------------------------------------------------------------------

    /** @return vrai si {@code other} appartient au camp adverse */
    public boolean isEnemyOf(GameCharacter other) {
        return team != other.team;
    }

    public boolean isAlive() {
        return health > 0;
    }

    /** @return vrai si un déplacement est en cours */
    public boolean isMoving() {
        return moveProgress < 1.0;
    }

    /** @return la case occupée (la case d'arrivée pendant un déplacement) */
    public Position getPosition() {
        return position;
    }

    /** @return l'abscisse exacte, entre la case de départ et la case d'arrivée */
    public double getPreciseX() {
        return previousPosition.x() + (position.x() - previousPosition.x()) * moveProgress;
    }

    /** @return l'ordonnée exacte, entre la case de départ et la case d'arrivée */
    public double getPreciseY() {
        return previousPosition.y() + (position.y() - previousPosition.y()) * moveProgress;
    }

    public Direction getFacing() {
        return facing;
    }

    public CharacterState getState() {
        return state;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getAttackPower() {
        return attackPower;
    }

    /** @return le nombre de coups arrêtés par le bouclier depuis la création du personnage */
    public int getBlockedHits() {
        return blockedHits;
    }
}
