package fr.ubordeaux.ao.dungeon.model.level;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.observer.Subject;

/**
 * Porte de sortie d'un niveau, construite sur le bord du labyrinthe.
 * Elle reste fermée tant que le niveau n'est pas terminé.
 */
public final class Exit extends Subject {

    private final Position position;
    private final Direction side;
    private boolean open;

    /**
     * @param position la case située devant la porte
     * @param side     le bord de cette case sur lequel la porte est construite
     */
    public Exit(Position position, Direction side) {
        this.position = position;
        this.side = side;
    }

    /** Ouvre la porte (sans effet si elle est déjà ouverte). */
    public void open() {
        if (!open) {
            open = true;
            notifyObservers();
        }
    }

    public Position getPosition() {
        return position;
    }

    public Direction getSide() {
        return side;
    }

    public boolean isOpen() {
        return open;
    }
}
