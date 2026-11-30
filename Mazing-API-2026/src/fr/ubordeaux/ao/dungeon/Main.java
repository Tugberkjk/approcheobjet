package fr.ubordeaux.ao.dungeon;

import fr.ubordeaux.ao.dungeon.controller.KeyboardController;
import fr.ubordeaux.ao.dungeon.controller.MouseController;
import fr.ubordeaux.ao.dungeon.controller.command.AttackCommand;
import fr.ubordeaux.ao.dungeon.controller.loopAnimations.GameLoop;
import fr.ubordeaux.ao.dungeon.model.Game;
import fr.ubordeaux.ao.dungeon.model.level.HardLevelFactory;
import fr.ubordeaux.ao.dungeon.model.level.LevelFactory;
import fr.ubordeaux.ao.dungeon.model.level.NormalLevelFactory;
import fr.ubordeaux.ao.dungeon.view.GameView;

import javax.swing.SwingUtilities;
import java.util.Random;

/**
 * Point d'entrée : assemble le modèle, la vue et les contrôleurs (MVC),
 * puis lance la partie.
 */
public final class Main {

    /** Argument de la ligne de commande qui choisit la difficulté élevée. */
    private static final String HARD_OPTION = "hard";

    private Main() {
        // Pas d'instance.
    }

    public static void main(String[] args) {
        // Toute l'interface Swing doit être manipulée sur le thread de Swing (EDT).
        SwingUtilities.invokeLater(() -> launch(chooseFactory(args)));
    }

    private static LevelFactory chooseFactory(String[] args) {
        boolean hard = args.length > 0 && args[0].equals(HARD_OPTION);
        return hard ? new HardLevelFactory(new Random()) : new NormalLevelFactory(new Random());
    }

    private static void launch(LevelFactory levelFactory) {
        Game game = new Game(levelFactory);
        GameView view = new GameView(game);
        new KeyboardController(game, view.getComponent());
        new MouseController(new AttackCommand(game), view.getSceneComponent());
        GameLoop loop = new GameLoop(game, view);

        game.start();
        view.show();
        loop.start();
    }
}
