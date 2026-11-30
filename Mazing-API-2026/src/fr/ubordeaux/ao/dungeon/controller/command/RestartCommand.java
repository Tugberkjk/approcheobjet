package fr.ubordeaux.ao.dungeon.controller.command;

import fr.ubordeaux.ao.dungeon.model.Game;

/** Commande : recommencer la partie. */
public final class RestartCommand implements Command {

    private final Game game;

    public RestartCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.restart();
    }
}
