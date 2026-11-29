package fr.ubordeaux.ao.dungeon.model.item;

import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.entity.Hero;
import fr.ubordeaux.ao.dungeon.model.observer.Subject;

/** Coffre posé dans le labyrinthe ; il contient un bonus pour le héros. */
public final class Chest extends Subject {

    private final Position position;
    private final PowerUp content;
    private boolean opened;

    /**
     * @param position case du coffre (un coffre bloque le passage)
     * @param content  bonus donné à l'ouverture
     */
    public Chest(Position position, PowerUp content) {
        this.position = position;
        this.content = content;
    }

    /**
     * Ouvre le coffre et applique son bonus au héros.
     *
     * @return vrai si le coffre vient d'être ouvert, faux s'il l'était déjà
     */
    public boolean open(Hero hero) {
        if (opened) {
            return false;
        }
        opened = true;
        content.applyTo(hero);
        notifyObservers();
        return true;
    }

    public Position getPosition() {
        return position;
    }

    public PowerUp getContent() {
        return content;
    }

    public boolean isOpened() {
        return opened;
    }
}
