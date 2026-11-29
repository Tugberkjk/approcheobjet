package fr.ubordeaux.ao.dungeon.model;

/**
 * Coordonnées entières d'une case du labyrinthe.
 *
 * @param x colonne de la case
 * @param y ligne de la case
 */
public record Position(int x, int y) {

    /** @return la case voisine dans la direction donnée */
    public Position next(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }

    /** @return la distance de Manhattan (nombre de pas sans diagonale) jusqu'à {@code other} */
    public int distanceTo(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    /**
     * @return la direction qui mène à la case voisine {@code neighbour},
     *         ou {@code null} si les deux cases ne sont pas voisines
     */
    public Direction directionTo(Position neighbour) {
        for (Direction direction : Direction.values()) {
            if (next(direction).equals(neighbour)) {
                return direction;
            }
        }
        return null;
    }
}
