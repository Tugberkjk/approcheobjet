package fr.ubordeaux.ao.dungeon.model;

/**
 * Les quatre directions de déplacement dans le labyrinthe.
 *
 * <p>Convention (identique à celle de Mazing) : {@code NORTH} augmente
 * {@code y} et {@code EAST} augmente {@code x}.</p>
 */
public enum Direction {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** @return le déplacement horizontal associé à cette direction (-1, 0 ou 1) */
    public int dx() {
        return dx;
    }

    /** @return le déplacement vertical associé à cette direction (-1, 0 ou 1) */
    public int dy() {
        return dy;
    }
}
