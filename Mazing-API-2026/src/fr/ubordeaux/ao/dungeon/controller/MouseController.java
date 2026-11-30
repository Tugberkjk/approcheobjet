package fr.ubordeaux.ao.dungeon.controller;

import fr.ubordeaux.ao.dungeon.controller.command.Command;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Associe la souris aux commandes du joueur : un clic gauche sur la scène
 * exécute la commande reçue.
 */
public final class MouseController {

    private final Command leftClickCommand;

    /**
     * @param leftClickCommand la commande à exécuter à chaque clic gauche
     * @param component        le composant de la vue qui reçoit les clics
     */
    public MouseController(Command leftClickCommand, JComponent component) {
        this.leftClickCommand = leftClickCommand;
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                onMousePressed(event);
            }
        });
    }

    private void onMousePressed(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) {
            leftClickCommand.execute();
        }
    }
}
