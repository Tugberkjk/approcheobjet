package fr.ubordeaux.ao.dungeon;

import fr.ubordeaux.ao.dungeon.controller.KeyboardController;
import fr.ubordeaux.ao.dungeon.controller.MouseController;
import fr.ubordeaux.ao.dungeon.controller.command.AttackCommand;
import fr.ubordeaux.ao.dungeon.controller.loopAnimations.GameLoop;
import fr.ubordeaux.ao.dungeon.model.Game;
import fr.ubordeaux.ao.dungeon.model.level.LevelFactory;
import fr.ubordeaux.ao.dungeon.view.GameView;

import javax.swing.SwingUtilities;
import java.util.Random;

/**
 * Point d'entrée : assemble le modèle, la vue et les contrôleurs (MVC),
 * puis lance la partie.
 */
public final class Main {

    private Main() {
        // Pas d'instance.
    }

    public static void main(String[] args) {
        // Toute l'interface Swing doit être manipulée sur le thread de Swing (EDT).
        SwingUtilities.invokeLater(Main::launch);
    }

    private static void launch() {
        Game game = new Game(new LevelFactory(new Random()));
        GameView view = new GameView(game);
        new KeyboardController(game, view.getComponent());
        new MouseController(new AttackCommand(game), view.getSceneComponent());
        GameLoop loop = new GameLoop(game, view);

        game.start();
        view.show();
        loop.start();
    }
}
