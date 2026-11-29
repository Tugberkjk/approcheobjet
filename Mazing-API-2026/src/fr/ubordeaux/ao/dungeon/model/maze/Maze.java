package fr.ubordeaux.ao.dungeon.model.maze;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Labyrinthe représenté par un graphe.
 *
 * <p>Chaque case de la grille est une salle, c'est-à-dire un sommet du
 * graphe. Deux salles voisines sont reliées par une arête si et seulement si
 * aucun mur ne les sépare (il existe un passage entre elles).</p>
 */
public final class Maze {

    private final int width;
    private final int height;
    /** Listes d'adjacence : pour chaque salle, les salles accessibles directement. */
    private final Map<Position, Set<Position>> passages = new HashMap<>();

    /**
     * Crée un labyrinthe dont toutes les salles sont fermées (aucun passage).
     *
     * @param width  nombre de colonnes
     * @param height nombre de lignes
     */
    public Maze(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions invalides : " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        for (Position cell : cells()) {
            passages.put(cell, new HashSet<>());
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /** @return vrai si la case appartient au labyrinthe */
    public boolean contains(Position cell) {
        return cell.x() >= 0 && cell.x() < width && cell.y() >= 0 && cell.y() < height;
    }

    /** @return toutes les cases du labyrinthe, ligne par ligne */
    public List<Position> cells() {
        List<Position> cells = new ArrayList<>(width * height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells.add(new Position(x, y));
            }
        }
        return cells;
    }

    /**
     * @return les cases voisines de {@code cell} situées dans le labyrinthe,
     *         qu'un mur les sépare de {@code cell} ou non
     */
    public List<Position> adjacentCells(Position cell) {
        List<Position> neighbours = new ArrayList<>(Direction.values().length);
        for (Direction direction : Direction.values()) {
            Position neighbour = cell.next(direction);
            if (contains(neighbour)) {
                neighbours.add(neighbour);
            }
        }
        return neighbours;
    }

    /** Ouvre un passage (ajoute une arête au graphe) entre deux cases voisines. */
    public void openPassage(Position a, Position b) {
        if (!contains(a) || !contains(b) || a.distanceTo(b) != 1) {
            throw new IllegalArgumentException("Cases non voisines : " + a + " et " + b);
        }
        passages.get(a).add(b);
        passages.get(b).add(a);
    }

    /** @return vrai s'il existe un passage direct entre les deux cases */
    public boolean hasPassage(Position a, Position b) {
        return contains(a) && passages.get(a).contains(b);
    }

    /** @return vrai si l'on peut quitter {@code from} dans la direction donnée */
    public boolean canMove(Position from, Direction direction) {
        return hasPassage(from, from.next(direction));
    }

    /** @return les salles directement accessibles depuis {@code cell} (ses voisins dans le graphe) */
    public Set<Position> accessibleNeighbours(Position cell) {
        return Collections.unmodifiableSet(passages.getOrDefault(cell, Set.of()));
    }
}
