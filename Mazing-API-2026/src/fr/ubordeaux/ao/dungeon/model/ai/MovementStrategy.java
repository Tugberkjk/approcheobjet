package fr.ubordeaux.ao.dungeon.model.ai;

import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.level.Level;

/**
 * Stratégie de déplacement d'un monstre (pattern Strategy).
 *
 * <p>Un monstre ne sait pas lui-même comment choisir son chemin : il délègue
 * cette décision à une stratégie interchangeable. Ajouter un nouveau
 * comportement revient à écrire une nouvelle classe qui implémente cette
 * interface, sans modifier les monstres.</p>
 */
@FunctionalInterface
public interface MovementStrategy {

    /**
     * @param character le personnage qui doit se déplacer
     * @param level     le niveau en cours
     * @return la direction dans laquelle avancer, ou {@code null} pour rester sur place
     */
    Direction nextDirection(GameCharacter character, Level level);
}
