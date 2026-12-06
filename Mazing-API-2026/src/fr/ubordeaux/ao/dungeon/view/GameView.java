package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Game;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.item.Chest;
import fr.ubordeaux.ao.dungeon.model.level.Exit;
import fr.ubordeaux.ao.dungeon.model.level.Level;
import fr.ubordeaux.ao.dungeon.model.level.LevelFactory;
import fr.ubordeaux.ao.dungeon.model.maze.Maze;
import fr.ubordeaux.ao.dungeon.model.observer.Observer;
import fr.ubordeaux.ao.mazing.Scene;
import fr.ubordeaux.ao.mazing.view.Orientation;
import fr.ubordeaux.ao.mazing.view.entity.FloorTile;
import fr.ubordeaux.ao.mazing.view.entity.OccludingEntity;
import fr.ubordeaux.ao.mazing.view.sprite.IsometricSprites;
import fr.ubordeaux.ao.mazing.view.sprite.Sprite;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.List;

/**
 * Vue principale : la scène Mazing et le bandeau d'informations.
 *
 * <p>Observe la partie : quand le niveau change, la scène est entièrement
 * reconstruite ; chaque objet du modèle reçoit alors son propre élément
 * graphique, qui l'observe à son tour.</p>
 */
public final class GameView implements Observer {

    private static final String TITLE = "Spider Dungeon";
    private static final int SCENE_WIDTH = 1100;
    private static final int SCENE_HEIGHT = 680;

    private final Game game;
    private final Scene scene;
    private final Hud hud;
    private final JPanel root;
    private final SoundEffects heroSounds = SoundEffects.create();
    private final List<SceneElement> elements = new ArrayList<>();
    private Level shownLevel;

    public GameView(Game game) {
        this.game = game;
        this.scene = new Scene(SCENE_WIDTH, SCENE_HEIGHT, LevelFactory.MAZE_WIDTH, LevelFactory.MAZE_HEIGHT);
        scene.setDebug(false);
        this.hud = new Hud(game);
        this.root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        // Même alignement pour les deux, sinon BoxLayout élargit la fenêtre.
        scene.getPanel().setAlignmentX(JComponent.LEFT_ALIGNMENT);
        hud.component().setAlignmentX(JComponent.LEFT_ALIGNMENT);
        root.add(scene.getPanel());
        root.add(hud.component());
        game.addObserver(this);
        // Libère les ressources audio quand le programme s'arrête : fermeture de la fenêtre
        Runtime.getRuntime().addShutdownHook(new Thread(heroSounds::close));
    }

    /** @return le composant Swing qui contient tout le jeu (et reçoit le clavier) */
    public JComponent getComponent() {
        return root;
    }

    /** @return le composant Swing de la scène seule (qui reçoit les clics de souris) */
    public JComponent getSceneComponent() {
        return scene.getPanel();
    }

    /** Ouvre la fenêtre du jeu. */
    public void show() {
        JFrame frame = new JFrame(TITLE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Fait avancer les animations Mazing d'une image et redessine la scène.
     * Appelée par la boucle de jeu, après la mise à jour du modèle.
     */
    public void nextFrame() {
        scene.animationTick();
        scene.repaint();
    }

    @Override
    public void update() {
        if (game.getLevel() != shownLevel) {
            showLevel(game.getLevel());
        }
        hud.update();
    }

    private void showLevel(Level level) {
        if (shownLevel != null) {
            shownLevel.removeObserver(hud);
        }
        for (SceneElement element : elements) {
            element.dispose();
        }
        elements.clear();
        scene.clearRenderables();

        LevelTheme theme = LevelTheme.forLevel(level.getNumber());
        addFloor(level.getMaze(), theme);
        // Mazing trie les éléments par diagonale de la grille et, à égalité, garde leur ordre d'ajout.
        // Les murs du fond de chaque case (nord, ouest) sont donc ajoutés avant les coffres et ceux de
        // devant (est, sud) après : un coffre passe devant le mur situé derrière lui et derrière le
        // mur situé devant lui.
        addWalls(level.getMaze(), level.getExit(), theme,List.of(Direction.NORTH,Direction.WEST));
        for(Chest chest : level.getChests()){
            addElement(new ChestView(chest,openSide(level.getMaze(), chest.getPosition())));
        }
        addWalls(level.getMaze(), level.getExit(), theme,List.of(Direction.EAST,Direction.SOUTH));
        addElement(new ExitView(level.getExit()));
        addCharacter(level.getHero(), heroSounds);
        for (GameCharacter monster : level.getMonsters()) {
            addCharacter(monster, SoundEffects.silent());
        }

        level.addObserver(hud);
        shownLevel = level;
    }

    private void addCharacter(GameCharacter character, SoundEffects sounds) {
        addElement(new CharacterView(character, CharacterLook.of(character.getType()), sounds));
    }

    private void addElement(SceneElement element) {
        elements.add(element);
        scene.addRenderable(element.renderable());
    }

    /**
     * @return le premier côté de la case qui donne sur un passage (le seul pour un
     *         cul-de-sac, où sont posés les coffres), ou le sud si la case est fermée
     */
    private static Direction openSide(Maze maze, Position cell){
        for (Direction side : Direction.values()){
            if (maze.canMove(cell,side)){
                return side;
            }
        }
        return Direction.SOUTH;
    }

    private void addFloor(Maze maze, LevelTheme theme) {
        for (Position cell : maze.cells()) {
            scene.addRenderable(new FloorTile(theme.floorAt(cell), Orientation.NORTH, cell.x(), cell.y(), 0));
        }
    }

    /**
     * Dessine un mur sur chaque bord de case sans passage, pour les côtés
     * donnés. Un mur intérieur sépare deux cases : il n'est dessiné qu'une
     * fois, depuis la case dont il est le bord nord ou est.
     *
     * @param sides les côtés de case à traiter (voir l'ordre d'ajout dans {@link #showLevel(Level)})
     */
    private void addWalls(Maze maze, Exit exit, LevelTheme theme,List <Direction> sides) {
        for (Position cell : maze.cells()) {
            for (Direction side : sides) {
                if (hasWallToDraw(maze, cell, side) && !isExitSide(exit, cell, side)) {
                    scene.addRenderable(new OccludingEntity(wallSprite(maze, cell, side, theme),
                            Orientations.of(side), cell.x(), cell.y(), 0));
                }
            }
        }
    }

    private static boolean hasWallToDraw(Maze maze, Position cell, Direction side) {
        if (maze.canMove(cell, side)) {
            return false;
        }
        return isOnBorder(maze, cell, side) || side == Direction.NORTH || side == Direction.EAST;
    }

    /**
     * Seuls les murs extérieurs du fond (bords nord et ouest) sont hauts : tous
     * les autres sont bas, pour ne pas cacher les personnages et les coffres.
     */
    private static Sprite wallSprite(Maze maze, Position cell, Direction side, LevelTheme theme) {
        boolean background = side == Direction.NORTH || side == Direction.WEST;
        return background && isOnBorder(maze, cell, side)
                ? theme.outerWallAt(cell)
                : theme.innerWall();
    }

    private static boolean isOnBorder(Maze maze, Position cell, Direction side) {
        return !maze.contains(cell.next(side));
    }

    private static boolean isExitSide(Exit exit, Position cell, Direction side) {
        return exit.getPosition().equals(cell) && exit.getSide() == side;
    }
}
