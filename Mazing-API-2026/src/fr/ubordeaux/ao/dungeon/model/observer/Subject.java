package fr.ubordeaux.ao.dungeon.model.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Sujet du pattern Observer : un objet du modèle qui prévient ses
 * observateurs lorsqu'il change.
 *
 * <p>Le modèle ne connaît que l'interface {@link Observer} : il ne dépend
 * jamais de la vue.</p>
 */
public abstract class Subject {

    private final List<Observer> observers = new ArrayList<>();

    /** Abonne un observateur aux changements de ce sujet. */
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    /** Désabonne un observateur. */
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /** Prévient tous les observateurs que ce sujet a changé. */
    protected void notifyObservers() {
        // Copie de la liste : un observateur peut se désabonner pendant la notification.
        for (Observer observer : List.copyOf(observers)) {
            observer.update();
        }
    }
}
