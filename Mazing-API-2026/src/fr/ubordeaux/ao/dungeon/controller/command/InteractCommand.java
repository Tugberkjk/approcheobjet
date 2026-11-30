package fr.ubordeaux.ao.dungeon.controller.command;

import fr.ubordeaux.ao.dungeon.model.Game;

/** Commande : le héros ouvre le coffre devant lui. */
public final class InteractCommand implements Command {

    private final Game game;

    public InteractCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.heroInteract();
    }
}
