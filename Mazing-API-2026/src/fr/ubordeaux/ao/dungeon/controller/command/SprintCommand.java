package fr.ubordeaux.ao.dungeon.controller.command;

import fr.ubordeaux.ao.dungeon.model.Game;

/** Commande : active ou désactive le sprint du héros. */
public final class SprintCommand implements Command {

    private final Game game;
    private final boolean sprinting;

    /** @param sprinting vrai pour se mettre à courir, faux pour revenir à la marche */
    public SprintCommand(Game game, boolean sprinting) {
        this.game = game;
        this.sprinting = sprinting;
    }

    @Override
    public void execute() {
        game.setHeroSprinting(sprinting);
    }
}