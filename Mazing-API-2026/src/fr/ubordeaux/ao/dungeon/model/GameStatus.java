package fr.ubordeaux.ao.dungeon.model;

/** État global d'une partie. */
public enum GameStatus {
    /** La partie est en cours. */
    PLAYING,
    /** Le héros a franchi la porte du dernier niveau. */
    WON,
    /** Le héros est mort. */
    LOST
}
