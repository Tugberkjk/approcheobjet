package fr.ubordeaux.ao.dungeon.controller.command;

/**
 * Commande du joueur (pattern Command) : une requête transformée en objet,
 * que l'on peut associer à une touche et exécuter plus tard.
 */
@FunctionalInterface
public interface Command {

    /** Exécute la requête. */
    void execute();
}
