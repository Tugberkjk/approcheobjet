package fr.ubordeaux.ao.dungeon.model.maze;

import fr.ubordeaux.ao.dungeon.model.Position;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Recherche de plus court chemin dans le graphe du labyrinthe.
 */
public final class PathFinder {

    private PathFinder() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Calcule un plus court chemin entre deux salles par un parcours en
     * largeur (BFS) avec une file (FIFO).
     *
     * @param maze  le labyrinthe
     * @param start la salle de départ
     * @param goal  la salle d'arrivée
     * @return les cases à traverser pour aller de {@code start} à {@code goal},
     *         sans {@code start} et en terminant par {@code goal} ; une liste
     *         vide si {@code goal} est inaccessible ou égal à {@code start}
     */
    public static List<Position> shortestPath(Maze maze, Position start, Position goal) {
        Map<Position, Position> cameFrom = breadthFirstSearch(maze, start, goal);
        if (start.equals(goal) || !cameFrom.containsKey(goal)) {
            return List.of();
        }
        // On remonte de l'arrivée vers le départ, puis on lit le chemin à l'endroit.
        LinkedList<Position> path = new LinkedList<>();
        for (Position cell = goal; !cell.equals(start); cell = cameFrom.get(cell)) {
            path.addFirst(cell);
        }
        return path;
    }

    /**
     * Parcours en largeur depuis {@code start}, arrêté dès que {@code goal} est
     * atteint. Les salles sont visitées par distance croissante au départ : la
     * première fois qu'on atteint une salle, c'est donc par un plus court chemin.
     *
     * @return pour chaque salle atteinte, la salle d'où l'on vient
     */
    private static Map<Position, Position> breadthFirstSearch(Maze maze, Position start, Position goal) {
        Deque<Position> queue = new ArrayDeque<>();
        Map<Position, Position> cameFrom = new HashMap<>();
        queue.add(start);
        cameFrom.put(start, start);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(goal)) {
                break;
            }
            for (Position neighbour : maze.accessibleNeighbours(current)) {
                if (!cameFrom.containsKey(neighbour)) {
                    cameFrom.put(neighbour, current);
                    queue.add(neighbour);
                }
            }
        }
        return cameFrom;
    }
}
