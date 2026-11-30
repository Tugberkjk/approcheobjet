package fr.ubordeaux.ao.dungeon.model.level;

import fr.ubordeaux.ao.dungeon.model.ai.ChaseHeroMovement;
import fr.ubordeaux.ao.dungeon.model.ai.MovementStrategy;
import fr.ubordeaux.ao.dungeon.model.ai.RandomMovement;

import java.util.Random;

/** Difficulté normale : les araignées ne poursuivent le héros qu'à partir du niveau 2. */
public final class NormalLevelFactory extends LevelFactory {

    /** Longueur de chemin à partir de laquelle une araignée repère le héros. */
    private static final int DETECTION_RANGE = 6;

    public NormalLevelFactory(Random random) {
        super(random);
    }

    @Override
    protected MovementStrategy createSpiderMovement(int levelNumber) {
        MovementStrategy wander = new RandomMovement(getRandom());
        return levelNumber == 1 ? wander : new ChaseHeroMovement(DETECTION_RANGE, wander);
    }
}
