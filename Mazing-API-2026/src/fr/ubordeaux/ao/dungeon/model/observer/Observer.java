package fr.ubordeaux.ao.dungeon.model.observer;

/**
 * Observateur du pattern Observer : un objet (en général de la vue) qui veut
 * être prévenu quand un objet du modèle change.
 *
 * <p>Nous utilisons la variante « pull » : l'observateur est seulement
 * prévenu qu'un changement a eu lieu, puis il relit lui-même l'état de
 * l'objet qu'il observe.</p>
 */
@FunctionalInterface
public interface Observer {

    /** Appelée par le sujet observé après chacune de ses modifications. */
    void update();
}
