package fr.ubordeaux.ao.dungeon.model.level;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.ai.MovementStrategy;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.entity.Hero;
import fr.ubordeaux.ao.dungeon.model.entity.Spider;
import fr.ubordeaux.ao.dungeon.model.item.AttackBoost;
import fr.ubordeaux.ao.dungeon.model.item.Chest;
import fr.ubordeaux.ao.dungeon.model.item.DoubleBonus;
import fr.ubordeaux.ao.dungeon.model.item.HealthBoost;
import fr.ubordeaux.ao.dungeon.model.item.PowerUp;
import fr.ubordeaux.ao.dungeon.model.maze.Maze;
import fr.ubordeaux.ao.dungeon.model.maze.MazeGenerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Fabrique de niveaux (pattern Factory Method).
 *
 * <p>Toute la construction d'un niveau est centralisée ici : génération du
 * labyrinthe, création des monstres (de plus en plus forts), des coffres
 * et de la porte de sortie. Le reste du jeu n'écrit jamais
 * {@code new Spider(...)} ni {@code new Chest(...)} : pour régler la
 * difficulté, seule cette classe change.</p>
 *
 * <p>{@link #createSpiderMovement} est la méthode de fabrique : cette classe
 * sait construire un niveau, mais chaque sous-classe décide du déplacement
 * donné aux araignées.</p>
 *
 * <p>Pour ajouter un monstre, on écrit une sous-classe de {@link GameCharacter},
 * on déclare sa sorte dans {@code CharacterType} et son apparence dans la vue,
 * puis on le crée dans {@link #createMonster} : {@link Level} et le reste du
 * jeu ne changent pas.</p>
 */
public abstract class LevelFactory {

    /** Nombre de niveaux d'une partie ; le dernier contient un seul coffre. */
    public static final int LEVEL_COUNT = 3;
    public static final int MAZE_WIDTH = 8;
    public static final int MAZE_HEIGHT = 8;
    /** Case de départ du héros à chaque niveau. */
    public static final Position HERO_START = new Position(0, 0);

    /** Distance minimale entre le départ du héros et un monstre ou un coffre. */
    private static final int MIN_DISTANCE_FROM_START = 4;

    private static final int SPIDER_BASE_HEALTH = 50;
    private static final int SPIDER_HEALTH_PER_LEVEL = 20;
    private static final int SPIDER_BASE_ATTACK = 15;
    private static final int SPIDER_ATTACK_PER_LEVEL = 9;
    private static final int HEALTH_BOOST = 30;
    private static final int ATTACK_BOOST = 10;
    /** Un coffre sur quatre, en moyenne, contient un bonus doublé. */
    private static final int DOUBLE_BONUS_ODDS = 4;

    private final Random random;
    private final MazeGenerator mazeGenerator;

    protected LevelFactory(Random random) {
        this.random = random;
        this.mazeGenerator = new MazeGenerator(random);
    }

    /**
     * Crée un niveau et y place le héros.
     *
     * @param number numéro du niveau, de 1 à {@link #LEVEL_COUNT}
     * @param hero   le héros, qui garde ses bonus d'un niveau à l'autre
     * @return le nouveau niveau
     */
    public final Level createLevel(int number, Hero hero) {
        Maze maze = mazeGenerator.generate(MAZE_WIDTH, MAZE_HEIGHT);
        hero.placeAt(HERO_START);
        Exit exit = new Exit(new Position(MAZE_WIDTH - 1, MAZE_HEIGHT - 1), Direction.NORTH);
        Set<Position> occupied = new HashSet<>(List.of(HERO_START, exit.getPosition()));

        // Les coffres d'abord, dans des culs-de-sac : ainsi ils ne bloquent jamais un couloir.
        List<Chest> chests = new ArrayList<>();
        for (int i = 0; i < chestCount(number); i++) {
            chests.add(new Chest(takeChestCell(maze, occupied), createPowerUp()));
        }
        List<GameCharacter> monsters = new ArrayList<>();
        for (int i = 0; i < monsterCount(number); i++) {
            monsters.add(createMonster(number, takeFreeCell(maze, occupied, false)));
        }
        return new Level(number, maze, hero, monsters, chests, exit);
    }

    /** @return vrai si {@code number} est le dernier niveau de la partie */
    public final boolean isLastLevel(int number) {
        return number >= LEVEL_COUNT;
    }

    // ------------------------------------------------------------------
    // Réglage de la difficulté
    // ------------------------------------------------------------------

    /** Un monstre de plus à chaque niveau : 2, 3, puis 4. */
    private int monsterCount(int levelNumber) {
        return levelNumber + 1;
    }

    /** Deux coffres par niveau, sauf le dernier qui n'en a qu'un. */
    private int chestCount(int levelNumber) {
        return isLastLevel(levelNumber) ? 1 : 2;
    }

    /** Choisit et crée un monstre du niveau. Il n'existe pour l'instant que des araignées. */
    private GameCharacter createMonster(int levelNumber, Position cell) {
        return createSpider(levelNumber, cell);
    }

    /** Les araignées gagnent des points de vie et des dégâts à chaque niveau. */
    private Spider createSpider(int levelNumber, Position cell) {
        int levelsAboveFirst = levelNumber - 1;
        int health = SPIDER_BASE_HEALTH + SPIDER_HEALTH_PER_LEVEL * levelsAboveFirst;
        int attackPower = SPIDER_BASE_ATTACK + SPIDER_ATTACK_PER_LEVEL * levelsAboveFirst;
        return new Spider(cell, health, attackPower, createSpiderMovement(levelNumber));
    }

    /**
     * Méthode de fabrique : crée la façon de se déplacer d'une araignée.
     *
     * @param levelNumber numéro du niveau, de 1 à {@link #LEVEL_COUNT}
     */
    protected abstract MovementStrategy createSpiderMovement(int levelNumber);

    /** @return le générateur aléatoire partagé, utile aux sous-classes */
    protected final Random getRandom() {
        return random;
    }

    /** Un coffre contient, au hasard, des points de vie ou un bonus d'attaque, parfois doublé. */
    private PowerUp createPowerUp() {
        PowerUp bonus = random.nextBoolean() ? new HealthBoost(HEALTH_BOOST) : new AttackBoost(ATTACK_BOOST);
        boolean doubled = random.nextInt(DOUBLE_BONUS_ODDS) == 0;
        return doubled ? new DoubleBonus(bonus) : bonus;
    }

    // ------------------------------------------------------------------
    // Placement
    // ------------------------------------------------------------------

    /** Choisit la case d'un coffre, de préférence au fond d'un cul-de-sac. */
    private Position takeChestCell(Maze maze, Set<Position> occupied) {
        try {
            return takeFreeCell(maze, occupied, true);
        } catch (IllegalStateException noDeadEndLeft) {
            return takeFreeCell(maze, occupied, false);
        }
    }

    /**
     * Choisit au hasard une case libre, assez loin du départ du héros, et la
     * marque comme occupée.
     *
     * @param deadEndOnly si vrai, ne choisit que des culs-de-sac (salles reliées à une seule autre)
     * @throws IllegalStateException s'il n'existe aucune case convenable
     */
    private Position takeFreeCell(Maze maze, Set<Position> occupied, boolean deadEndOnly) {
        List<Position> candidates = new ArrayList<>();
        for (Position cell : maze.cells()) {
            boolean free = !occupied.contains(cell)
                    && cell.distanceTo(HERO_START) >= MIN_DISTANCE_FROM_START;
            boolean deadEnd = maze.accessibleNeighbours(cell).size() == 1;
            if (free && (deadEnd || !deadEndOnly)) {
                candidates.add(cell);
            }
        }
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Aucune case libre convenable dans le labyrinthe");
        }
        Position cell = candidates.get(random.nextInt(candidates.size()));
        occupied.add(cell);
        return cell;
    }
}
