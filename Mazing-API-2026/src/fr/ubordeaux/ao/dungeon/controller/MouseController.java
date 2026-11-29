package fr.ubordeaux.ao.dungeon.controller;

import fr.ubordeaux.ao.dungeon.model.Game;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Transmet les clics de souris au modèle : un clic gauche sur la scène fait
 * frapper le héros dans la direction où il regarde.
 */
public final class MouseController {

    private final Game game;

    /**
     * @param game      la partie à piloter
     * @param component le composant de la vue qui reçoit les clics
     */
    public MouseController(Game game, JComponent component) {
        this.game = game;
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                onMousePressed(event);
            }
        });
    }

    private void onMousePressed(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) {
            game.heroAttack();
        }
    }
}
