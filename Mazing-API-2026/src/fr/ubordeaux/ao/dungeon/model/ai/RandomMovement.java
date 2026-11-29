package fr.ubordeaux.ao.dungeon.model.ai;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Déplacement au hasard parmi les cases voisines libres. */
public final class RandomMovement implements MovementStrategy {

    private final Random random;

    public RandomMovement(Random random) {
        this.random = random;
    }

    @Override
    public Direction nextDirection(GameCharacter character, Level level) {
        List<Direction> freeDirections = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (level.canEnter(character.getPosition(), direction)) {
                freeDirections.add(direction);
            }
        }
        if (freeDirections.isEmpty()) {
            return null;
        }
        return freeDirections.get(random.nextInt(freeDirections.size()));
    }
}
