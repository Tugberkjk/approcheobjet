package fr.ubordeaux.ao.dungeon.controller.command;

import fr.ubordeaux.ao.dungeon.model.Game;

/** Commande : le héros lève ou baisse son bouclier. */
public final class ShieldCommand implements Command {

    private final Game game;
    private final boolean raised;

    /** @param raised vrai pour lever le bouclier, faux pour le baisser */
    public ShieldCommand(Game game, boolean raised) {
        this.game = game;
        this.raised = raised;
    }

    @Override
    public void execute() {
        game.setHeroBlocking(raised);
    }
}
