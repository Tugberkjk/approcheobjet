package fr.ubordeaux.ao.dungeon.model.entity;

/** États d'un personnage ; la vue associe une animation à chacun. */
public enum CharacterState {
    /** Immobile et prêt à agir. */
    IDLE,
    /** En train de passer d'une case à la case voisine. */
    WALKING,
    /** En train de donner un coup. */
    ATTACKING,
    /** Bouclier levé : reste sur place et bloque les coups venant de face. */
    BLOCKING,
    /** En train de courir. */
    RUNNING,
    /** Vient d'être touché : ne peut pas agir pendant un court instant. */
    HURT,
    /** Mort : ne fait plus rien. */
    DEAD
}
