package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.mazing.view.Renderable;

/**
 * Élément graphique de la scène qui représente un objet du modèle et
 * l'observe.
 */
interface SceneElement {

    /** @return l'objet Mazing à ajouter à la scène */
    Renderable renderable();

    /** Cesse d'observer l'objet du modèle (quand on quitte le niveau). */
    void dispose();
}
