package fr.ubordeaux.ao.dungeon.model;

import fr.ubordeaux.ao.dungeon.model.entity.Hero;
import fr.ubordeaux.ao.dungeon.model.item.Chest;
import fr.ubordeaux.ao.dungeon.model.level.Level;
import fr.ubordeaux.ao.dungeon.model.level.LevelFactory;
import fr.ubordeaux.ao.dungeon.model.observer.Subject;

/**
 * Point d'entrée du modèle : une partie.
 *
 * <p>Le contrôleur n'agit sur le modèle qu'à travers les méthodes de cette
 * classe. C'est aussi un sujet observé : la vue est prévenue quand le
 * niveau, l'état de la partie ou le message affiché changent.</p>
 */
public final class Game extends Subject {

    private final LevelFactory levelFactory;
    private Hero hero;
    private Level level;
    private GameStatus status = GameStatus.PLAYING;
    private String message = "";

    public Game(LevelFactory levelFactory) {
        this.levelFactory = levelFactory;
    }

    /** Commence une nouvelle partie au niveau 1. */
    public void start() {
        hero = new Hero(LevelFactory.HERO_START);
        status = GameStatus.PLAYING;
        loadLevel(1);
    }

    /**
     * Fait évoluer la partie pendant {@code dt} secondes. Appelée à chaque
     * tour de la boucle de jeu.
     */
    public void update(double dt) {
        level.update(dt);
        if (status == GameStatus.PLAYING) {
            checkEndOfLevel();
        }
    }

    /** Termine la partie si le héros est mort, ou passe au niveau suivant s'il a atteint la sortie. */
    private void checkEndOfLevel() {
        if (!hero.isAlive()) {
            finish(GameStatus.LOST, "You died... (R to play again)");
        } else if (level.isHeroAtOpenExit()) {
            if (levelFactory.isLastLevel(level.getNumber())) {
                finish(GameStatus.WON, "Victory! (R to play again)");
            } else {
                loadLevel(level.getNumber() + 1);
            }
        }
    }

    // ------------------------------------------------------------------
    // Commandes du joueur (appelées par le contrôleur)
    // ------------------------------------------------------------------

    /** @param direction direction demandée par le joueur, ou {@code null} pour s'arrêter */
    public void setHeroDirection(Direction direction) {
        if (status == GameStatus.PLAYING) {
            hero.setWantedDirection(direction);
        }
    }

    /** Le héros donne un coup d'épée devant lui. */
    public void heroAttack() {
        if (status == GameStatus.PLAYING) {
            hero.requestAttack();
        }
    }

    /** @param blocking vrai pour lever le bouclier du héros, faux pour le baisser */
    public void setHeroBlocking(boolean blocking) {
        if (status == GameStatus.PLAYING) {
            hero.setBlocking(blocking);
        }
    }

    /** @param sprinting vrai pour activer le sprint du héros, faux pour le désactiver */
    public void setHeroSprinting(boolean sprinting) {
        if (status == GameStatus.PLAYING) {
            hero.setSprinting(sprinting);
        }
    }

    /** Le héros ouvre le coffre qui se trouve devant lui, s'il y en a un. */
    public void heroInteract() {
        if (status != GameStatus.PLAYING) {
            return;
        }
        Chest chest = level.chestInFront(hero);
        if (chest != null && chest.open(hero)) {
            showMessage("Chest opened: " + chest.getContent().description());
        }
    }

    /** Abandonne la partie en cours et en commence une nouvelle. */
    public void restart() {
        start();
    }

    // ------------------------------------------------------------------
    // Consultation (utilisée par la vue)
    // ------------------------------------------------------------------

    public Hero getHero() {
        return hero;
    }

    public Level getLevel() {
        return level;
    }

    public GameStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public int getLevelCount() {
        return LevelFactory.LEVEL_COUNT;
    }

    // ------------------------------------------------------------------

    private void loadLevel(int number) {
        hero.restoreFullHealth(); // chaque niveau commence avec tous les points de vie
        level = levelFactory.createLevel(number, hero);
        showMessage("Level " + number + ": kill the monsters and open the chests");
    }

    private void finish(GameStatus result, String text) {
        status = result;
        hero.setWantedDirection(null);
        hero.setBlocking(false);
        hero.setSprinting(false);
        showMessage(text);
    }

    private void showMessage(String text) {
        message = text;
        notifyObservers();
    }
}
