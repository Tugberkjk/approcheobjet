package fr.ubordeaux.ao.dungeon.model.level;

import fr.ubordeaux.ao.dungeon.model.ai.ChaseHeroMovement;
import fr.ubordeaux.ao.dungeon.model.ai.MovementStrategy;
import fr.ubordeaux.ao.dungeon.model.ai.RandomMovement;

import java.util.Random;

/** Difficulté élevée : dès le premier niveau, les araignées poursuivent le héros où qu'il soit. */
public final class HardLevelFactory extends LevelFactory {

    /** Aucun chemin du labyrinthe n'est plus long : le héros est toujours repéré. */
    private static final int DETECTION_RANGE = MAZE_WIDTH * MAZE_HEIGHT;

    public HardLevelFactory(Random random) {
        super(random);
    }

    @Override
    protected MovementStrategy createSpiderMovement(int levelNumber) {
        return new ChaseHeroMovement(DETECTION_RANGE, new RandomMovement(getRandom()));
    }
}
