package fr.ubordeaux.ao.dungeon.model.maze;

import fr.ubordeaux.ao.dungeon.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Génère des labyrinthes aléatoires.
 */
public final class MazeGenerator {

    /** Salle où commence le parcours (n'importe quelle salle conviendrait). */
    private static final Position START = new Position(0, 0);

    private final Random random;

    public MazeGenerator(Random random) {
        this.random = random;
    }

    /**
     * Génère un labyrinthe « parfait » : toutes les salles sont accessibles et
     * il existe exactement un chemin entre deux salles.
     *
     * <p>Algorithme : parcours en profondeur (DFS) aléatoire avec une pile
     * (LIFO). Chaque fois que le parcours passe d'une salle à une salle encore
     * non visitée, un passage est ouvert entre elles. Quand une salle n'a plus
     * de voisine non visitée (cul-de-sac), on la retire de la pile pour revenir
     * en arrière.</p>
     *
     * @param width  nombre de colonnes
     * @param height nombre de lignes
     * @return le labyrinthe généré
     */
    public Maze generate(int width, int height) {
        Maze maze = new Maze(width, height);
        Deque<Position> stack = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();

        visited.add(START);
        stack.push(START);
        while (!stack.isEmpty()) {
            Position current = stack.peek();
            List<Position> unvisited = unvisitedNeighbours(maze, current, visited);
            if (unvisited.isEmpty()) {
                stack.pop();
            } else {
                Position next = unvisited.get(random.nextInt(unvisited.size()));
                maze.openPassage(current, next);
                visited.add(next);
                stack.push(next);
            }
        }
        return maze;
    }

    /** @return les cases voisines de {@code cell} qui n'ont pas encore été visitées */
    private static List<Position> unvisitedNeighbours(Maze maze, Position cell, Set<Position> visited) {
        List<Position> unvisited = new ArrayList<>();
        for (Position neighbour : maze.adjacentCells(cell)) {
            if (!visited.contains(neighbour)) {
                unvisited.add(neighbour);
            }
        }
        return unvisited;
    }
}
