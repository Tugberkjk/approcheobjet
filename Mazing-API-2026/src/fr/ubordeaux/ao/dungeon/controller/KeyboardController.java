package fr.ubordeaux.ao.dungeon.controller;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Game;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Transmet les touches du clavier au modèle.
 *
 * <p>Touches : flèches pour se déplacer, Espace pour frapper, B (maintenu)
 * pour lever le bouclier, E pour ouvrir un coffre, R pour recommencer la
 * partie. En vue isométrique, chaque flèche
 * suit une diagonale de l'écran : Haut = nord (haut-droite),
 * Droite = est (bas-droite), Bas = sud (bas-gauche), Gauche = ouest
 * (haut-gauche).</p>
 */
public final class KeyboardController {

    private final Game game;
    private final InputMap inputMap;
    private final ActionMap actionMap;
    /** Flèches actuellement enfoncées ; la plus récente est en dernier. */
    private final List<Direction> pressedArrows = new ArrayList<>();

    /**
     * @param game      la partie à piloter
     * @param component le composant de la vue qui reçoit le clavier
     */
    public KeyboardController(Game game, JComponent component) {
        this.game = game;
        this.inputMap = component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        this.actionMap = component.getActionMap();
        bindArrow("UP", Direction.NORTH);
        bindArrow("RIGHT", Direction.EAST);
        bindArrow("DOWN", Direction.SOUTH);
        bindArrow("LEFT", Direction.WEST);
        bindKey("SPACE", game::heroAttack);
        bindHeldKey("B", game::setHeroBlocking);
        bindKey("E", game::heroInteract);
        bindKey("R", game::restart);
    }

    private void bindArrow(String key, Direction direction) {
        bind("pressed " + key, () -> arrowPressed(direction));
        bind("released " + key, () -> arrowReleased(direction));
    }

    /** Touche à maintenir : la commande reçoit vrai à l'appui et faux au relâchement. */
    private void bindHeldKey(String key, Consumer<Boolean> command) {
        bind("pressed " + key, () -> command.accept(true));
        bind("released " + key, () -> command.accept(false));
    }

    private void bindKey(String key, Runnable command) {
        bind("pressed " + key, command);
    }

    private void bind(String keyStroke, Runnable command) {
        inputMap.put(KeyStroke.getKeyStroke(keyStroke), keyStroke);
        actionMap.put(keyStroke, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                command.run();
            }
        });
    }

    private void arrowPressed(Direction direction) {
        if (!pressedArrows.contains(direction)) {
            pressedArrows.add(direction);
        }
        game.setHeroDirection(lastPressedArrow());
    }

    private void arrowReleased(Direction direction) {
        pressedArrows.remove(direction);
        game.setHeroDirection(lastPressedArrow());
    }

    /** @return la dernière flèche enfoncée, ou {@code null} si aucune ne l'est */
    private Direction lastPressedArrow() {
        if (pressedArrows.isEmpty()) {
            return null;
        }
        return pressedArrows.get(pressedArrows.size() - 1);
    }
}