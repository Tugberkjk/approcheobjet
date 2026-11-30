package fr.ubordeaux.ao.dungeon.controller.command;

import fr.ubordeaux.ao.dungeon.model.Game;

/** Commande : le héros donne un coup d'épée. */
public final class AttackCommand implements Command {

    private final Game game;

    public AttackCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        game.heroAttack();
    }
}
