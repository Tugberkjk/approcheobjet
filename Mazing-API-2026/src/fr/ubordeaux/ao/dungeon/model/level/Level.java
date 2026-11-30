package fr.ubordeaux.ao.dungeon.model.level;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.entity.Hero;
import fr.ubordeaux.ao.dungeon.model.item.Chest;
import fr.ubordeaux.ao.dungeon.model.maze.Maze;
import fr.ubordeaux.ao.dungeon.model.observer.Subject;

import java.util.List;

/**
 * Un niveau : un labyrinthe, le héros, des monstres, des coffres et une
 * porte de sortie. La porte s'ouvre quand tous les monstres sont morts
 * et tous les coffres ouverts.
 *
 * <p>Les niveaux sont créés uniquement par {@link LevelFactory}.</p>
 */
public final class Level extends Subject {

    private final int number;
    private final Maze maze;
    private final Hero hero;
    private final List<GameCharacter> monsters;
    private final List<Chest> chests;
    private final Exit exit;

    Level(int number, Maze maze, Hero hero, List<GameCharacter> monsters, List<Chest> chests, Exit exit) {
        this.number = number;
        this.maze = maze;
        this.hero = hero;
        this.monsters = List.copyOf(monsters);
        this.chests = List.copyOf(chests);
        this.exit = exit;
    }

    /**
     * Fait évoluer tout le niveau pendant {@code dt} secondes.
     *
     * @param dt temps écoulé depuis la mise à jour précédente, en secondes
     */
    public void update(double dt) {
        hero.update(dt, this);
        for (GameCharacter monster : monsters) {
            monster.update(dt, this);
        }
        if (!exit.isOpen() && isCleared()) {
            exit.open();
        }
        notifyObservers();
    }

    /** @return vrai quand tous les monstres sont morts et tous les coffres ouverts */
    public boolean isCleared() {
        return countAliveMonsters() == 0 && countOpenedChests() == chests.size();
    }

    /** @return vrai si le héros se trouve devant la porte et qu'elle est ouverte */
    public boolean isHeroAtOpenExit() {
        return exit.isOpen() && hero.getPosition().equals(exit.getPosition());
    }

    /**
     * @return vrai si un personnage situé en {@code from} peut entrer dans la
     *         case voisine : pas de mur, pas de coffre et personne de vivant
     */
    public boolean canEnter(Position from, Direction direction) {
        Position target = from.next(direction);
        return maze.canMove(from, direction) && characterAt(target) == null && chestAt(target) == null;
    }

    /** @return le personnage vivant qui occupe la case, ou {@code null} */
    public GameCharacter characterAt(Position cell) {
        if (hero.isAlive() && hero.getPosition().equals(cell)) {
            return hero;
        }
        for (GameCharacter monster : monsters) {
            if (monster.isAlive() && monster.getPosition().equals(cell)) {
                return monster;
            }
        }
        return null;
    }

    /** @return le coffre posé sur la case, ou {@code null} */
    public Chest chestAt(Position cell) {
        for (Chest chest : chests) {
            if (chest.getPosition().equals(cell)) {
                return chest;
            }
        }
        return null;
    }

    /**
     * @return le personnage vivant juste devant {@code character}, sans mur
     *         entre eux, ou {@code null}
     */
    public GameCharacter characterInFront(GameCharacter character) {
        Position from = character.getPosition();
        Direction facing = character.getFacing();
        return maze.canMove(from, facing) ? characterAt(from.next(facing)) : null;
    }

    /** @return le coffre juste devant {@code character}, sans mur entre eux, ou {@code null} */
    public Chest chestInFront(GameCharacter character) {
        Position from = character.getPosition();
        Direction facing = character.getFacing();
        return maze.canMove(from, facing) ? chestAt(from.next(facing)) : null;
    }

    /** @return le nombre de monstres encore en vie */
    public int countAliveMonsters() {
        int count = 0;
        for (GameCharacter monster : monsters) {
            if (monster.isAlive()) {
                count++;
            }
        }
        return count;
    }

    /** @return le nombre de coffres déjà ouverts */
    public int countOpenedChests() {
        int count = 0;
        for (Chest chest : chests) {
            if (chest.isOpened()) {
                count++;
            }
        }
        return count;
    }

    public int getNumber() {
        return number;
    }

    public Maze getMaze() {
        return maze;
    }

    public Hero getHero() {
        return hero;
    }

    public List<GameCharacter> getMonsters() {
        return monsters;
    }

    public List<Chest> getChests() {
        return chests;
    }

    public Exit getExit() {
        return exit;
    }
}
