package fr.ubordeaux.ao.dungeon.controller;

import fr.ubordeaux.ao.dungeon.controller.command.AttackCommand;
import fr.ubordeaux.ao.dungeon.controller.command.Command;
import fr.ubordeaux.ao.dungeon.controller.command.InteractCommand;
import fr.ubordeaux.ao.dungeon.controller.command.RestartCommand;
import fr.ubordeaux.ao.dungeon.controller.command.ShieldCommand;
import fr.ubordeaux.ao.dungeon.controller.command.SprintCommand;
import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Game;

import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.util.ArrayList;
import java.util.List;

/**
 * Transmet les touches du clavier au modèle.
 *
 * <p>Touches : flèches pour se déplacer, Espace pour frapper, B (maintenue)
 * pour lever le bouclier, S (maintenue) pour courir, E pour ouvrir un coffre,
 * R pour recommencer la partie. En vue isométrique, chaque flèche suit une
 * diagonale de l'écran : Haut = nord (haut-droite), Droite = est
 * (bas-droite), Bas = sud (bas-gauche), Gauche = ouest (haut-gauche).</p>
 */
public final class KeyboardController {

    private final Game game;
    private final JComponent component;
    /** Flèches actuellement enfoncées ; la plus récente est en dernier. */
    private final List<Direction> pressedArrows = new ArrayList<>();

    /**
     * @param game      la partie à piloter
     * @param component le composant de la vue qui reçoit le clavier
     */
    public KeyboardController(Game game, JComponent component) {
        this.game = game;
        this.component = component;
        bindArrow("UP", Direction.NORTH);
        bindArrow("RIGHT", Direction.EAST);
        bindArrow("DOWN", Direction.SOUTH);
        bindArrow("LEFT", Direction.WEST);
        bindKey("SPACE", new AttackCommand(game));
        bindHeldKey("B", new ShieldCommand(game, true), new ShieldCommand(game, false));
        bindHeldKey("S", new SprintCommand(game, true), new SprintCommand(game, false));
        bindKey("E", new InteractCommand(game));
        bindKey("R", new RestartCommand(game));
    }

    private void bindArrow(String key, Direction direction) {
        bindHeldKey(key, () -> arrowPressed(direction), () -> arrowReleased(direction));
    }

    /** Touche à maintenir : une commande à l'appui, une autre au relâchement. */
    private void bindHeldKey(String key, Command onPress, Command onRelease) {
        bind("pressed " + key, onPress);
        bind("released " + key, onRelease);
    }

    private void bindKey(String key, Command command) {
        bind("pressed " + key, command);
    }

    /** Associe une touche à une commande, active dès que la fenêtre du jeu a le focus. */
    private void bind(String keyStroke, Command command) {
        component.registerKeyboardAction(event -> command.execute(),
                KeyStroke.getKeyStroke(keyStroke), JComponent.WHEN_IN_FOCUSED_WINDOW);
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