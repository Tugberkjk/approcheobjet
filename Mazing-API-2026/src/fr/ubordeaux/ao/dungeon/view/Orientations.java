package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.mazing.view.Orientation;

/** Conversion des directions du modèle vers les orientations de Mazing. */
final class Orientations {

    private Orientations() {
        // Classe utilitaire : pas d'instance.
    }

    /** @return l'orientation Mazing correspondant à une direction du modèle */
    static Orientation of(Direction direction) {
        return switch (direction) {
            case NORTH -> Orientation.NORTH;
            case EAST -> Orientation.EAST;
            case SOUTH -> Orientation.SOUTH;
            case WEST -> Orientation.WEST;
        };
    }
}
