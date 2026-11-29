package fr.ubordeaux.ao.dungeon.model.level;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.entity.Hero;
import fr.ubordeaux.ao.dungeon.model.entity.Spider;
import fr.ubordeaux.ao.dungeon.model.item.Chest;
import fr.ubordeaux.ao.dungeon.model.maze.Maze;
import fr.ubordeaux.ao.dungeon.model.observer.Subject;

import java.util.List;

/**
 * Un niveau : un labyrinthe, le héros, des araignées, des coffres et une
 * porte de sortie. La porte s'ouvre quand toutes les araignées sont mortes
 * et tous les coffres ouverts.
 *
 * <p>Les niveaux sont créés uniquement par {@link LevelFactory}.</p>
 */
public final class Level extends Subject {

    private final int number;
    private final Maze maze;
    private final Hero hero;
    private final List<Spider> spiders;
    private final List<Chest> chests;
    private final Exit exit;

    Level(int number, Maze maze, Hero hero, List<Spider> spiders, List<Chest> chests, Exit exit) {
        this.number = number;
        this.maze = maze;
        this.hero = hero;
        this.spiders = List.copyOf(spiders);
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
        for (Spider spider : spiders) {
            spider.update(dt, this);
        }
        if (!exit.isOpen() && isCleared()) {
            exit.open();
        }
        notifyObservers();
    }

    /** @return vrai quand toutes les araignées sont mortes et tous les coffres ouverts */
    public boolean isCleared() {
        return countAliveSpiders() == 0 && countOpenedChests() == chests.size();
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
        for (Spider spider : spiders) {
            if (spider.isAlive() && spider.getPosition().equals(cell)) {
                return spider;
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

    /** @return le nombre d'araignées encore en vie */
    public int countAliveSpiders() {
        int count = 0;
        for (Spider spider : spiders) {
            if (spider.isAlive()) {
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

    public List<Spider> getSpiders() {
        return spiders;
    }

    public List<Chest> getChests() {
        return chests;
    }

    public Exit getExit() {
        return exit;
    }
}
