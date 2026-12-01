package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.Game;
import fr.ubordeaux.ao.dungeon.model.entity.Hero;
import fr.ubordeaux.ao.dungeon.model.level.Level;
import fr.ubordeaux.ao.dungeon.model.observer.Observer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bandeau d'informations sous la scène : niveau, points de vie, attaque,
 * objectifs restants et dernier message de la partie.
 */
final class Hud implements Observer {

    private static final String CONTROLS = "Arrows: move   Left click or Space: attack"
            + "   Hold B: shield   E: open chest   R: restart"
            + "   Hold S: sprint";

    private final Game game;
    private final JPanel panel = new JPanel();
    private final JLabel stats = new JLabel();
    private final JLabel message = new JLabel();

    Hud(Game game) {
        this.game = game;
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        panel.add(stats);
        panel.add(message);
        panel.add(Box.createVerticalStrut(4));
        panel.add(new JLabel(CONTROLS));
    }

    /** @return le composant Swing du bandeau */
    JComponent component() {
        return panel;
    }

    @Override
    public void update() {
        Level level = game.getLevel();
        Hero hero = game.getHero();
        stats.setText(String.format(
                "<html><b>Level %d/%d</b> &nbsp; HP %d/%d &nbsp; Attack %d"
                        + " &nbsp; Monsters left %d &nbsp; Chests opened %d/%d</html>",
                level.getNumber(), game.getLevelCount(),
                hero.getHealth(), hero.getMaxHealth(), hero.getAttackPower(),
                level.countAliveMonsters(), level.countOpenedChests(), level.getChests().size()));
        message.setText(game.getMessage());
    }
}
