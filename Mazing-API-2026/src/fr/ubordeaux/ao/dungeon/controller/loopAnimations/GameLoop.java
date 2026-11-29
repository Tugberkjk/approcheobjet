package fr.ubordeaux.ao.dungeon.controller.loopAnimations;

import fr.ubordeaux.ao.dungeon.model.Game;
import fr.ubordeaux.ao.dungeon.view.GameView;

import javax.swing.Timer;

/**
 * Boucle de jeu : à intervalle régulier, fait évoluer le modèle puis fait
 * avancer les animations de la vue.
 *
 * <p>Mazing est utilisé en mode « manuel » ({@code animationTick()} puis
 * {@code repaint()}, voir {@link GameView#nextFrame()}) : le modèle et
 * l'affichage avancent ainsi au même rythme, dans une seule boucle.</p>
 */
public final class GameLoop {

    /** Images par seconde : les animations de Mazing sont prévues pour 24 images/s. */
    public static final int FRAMES_PER_SECOND = 24;
    /** Pas de temps maximal, pour éviter un grand saut après un ralentissement de la machine. */
    private static final double MAX_STEP_SECONDS = 0.1;
    private static final double NANOS_PER_SECOND = 1e9;

    private final Game game;
    private final GameView view;
    private final Timer timer;
    private long lastTickNanos;

    public GameLoop(Game game, GameView view) {
        this.game = game;
        this.view = view;
        this.timer = new Timer(1000 / FRAMES_PER_SECOND, event -> tick());
    }

    /** Démarre la boucle (sur le thread de Swing). */
    public void start() {
        lastTickNanos = System.nanoTime();
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min((now - lastTickNanos) / NANOS_PER_SECOND, MAX_STEP_SECONDS);
        lastTickNanos = now;
        game.update(dt);
        view.nextFrame();
    }
}
