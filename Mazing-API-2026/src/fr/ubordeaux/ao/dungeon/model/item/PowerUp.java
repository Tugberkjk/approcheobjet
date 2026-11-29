package fr.ubordeaux.ao.dungeon.model.item;

import fr.ubordeaux.ao.dungeon.model.entity.Hero;

/**
 * Bonus contenu dans un coffre.
 *
 * <p>Chaque sorte de bonus est une classe qui implémente cette interface :
 * en ajouter une nouvelle ne demande aucune modification du reste du jeu
 * (seule la fabrique de niveaux doit savoir qu'elle existe).</p>
 */
public interface PowerUp {

    /** Applique le bonus au héros. */
    void applyTo(Hero hero);

    /** @return une courte description pour le joueur, par exemple « +30 PV » */
    String description();
}
