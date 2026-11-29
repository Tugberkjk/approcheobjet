package fr.ubordeaux.ao.dungeon.model.ai;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.level.Level;
import fr.ubordeaux.ao.dungeon.model.maze.PathFinder;

import java.util.List;

/**
 * Poursuit le héros par le plus court chemin lorsqu'il est assez proche ;
 * sinon, délègue à une autre stratégie.
 */
public final class ChaseHeroMovement implements MovementStrategy {

    private final int detectionRange;
    private final MovementStrategy whenHeroIsFar;

    /**
     * @param detectionRange longueur de chemin maximale à laquelle le héros est repéré
     * @param whenHeroIsFar  stratégie utilisée quand le héros est trop loin
     */
    public ChaseHeroMovement(int detectionRange, MovementStrategy whenHeroIsFar) {
        this.detectionRange = detectionRange;
        this.whenHeroIsFar = whenHeroIsFar;
    }

    @Override
    public Direction nextDirection(GameCharacter character, Level level) {
        Position here = character.getPosition();
        List<Position> path = PathFinder.shortestPath(level.getMaze(), here, level.getHero().getPosition());
        boolean heroIsClose = !path.isEmpty() && path.size() <= detectionRange;
        if (heroIsClose) {
            return here.directionTo(path.get(0));
        }
        return whenHeroIsFar.nextDirection(character, level);
    }
}
