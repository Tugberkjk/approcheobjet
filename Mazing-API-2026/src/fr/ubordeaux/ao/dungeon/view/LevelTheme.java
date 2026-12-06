package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.mazing.view.sprite.IsometricSprites;
import fr.ubordeaux.ao.mazing.view.sprite.Sprite;

/**
 * Thème visuel d'un niveau : les sprites Mazing du sol et des murs. Chacun
 * des trois niveaux a son propre thème.
 *
 * <p>Pour que le décor soit moins uniforme, certaines cases reçoivent une
 * variante du sol ou du mur extérieur. Elles sont choisies par une formule
 * fixe, et non au hasard : le décor d'une case ne change donc pas d'un
 * affichage à l'autre.</p>
 *
 * @param floor           sol ordinaire
 * @param floorAccent     variante du sol
 * @param outerWall       mur extérieur du fond (bords nord et ouest), haut
 * @param outerWallAccent variante du mur extérieur
 * @param innerWall       tous les autres murs, bas pour ne pas cacher les personnages
 */
record LevelTheme(
        Sprite floor,
        Sprite floorAccent,
        Sprite outerWall,
        Sprite outerWallAccent,
        Sprite innerWall) {

    /** Niveau 1 : crypte en pierre. */
    private static final LevelTheme STONE_CRYPT = new LevelTheme(
            IsometricSprites.STONE,
            IsometricSprites.STONE_UNEVEN,
            IsometricSprites.STONE_WALL,
            IsometricSprites.STONE_WALL_WINDOW,
            IsometricSprites.STONE_WALL_HALF);

    /** Niveau 2 : cave au plancher de bois. */
    private static final LevelTheme WOODEN_CELLAR = new LevelTheme(
            IsometricSprites.PLANKS,
            IsometricSprites.PLANKS_BROKEN,
            IsometricSprites.STONE_WALL_AGED,
            IsometricSprites.STONE_WALL_ARCHWAYS,
            IsometricSprites.STONE_WALL_HALF);

    /** Niveau 3 : caverne au sol de terre. */
    private static final LevelTheme DIRT_CAVERN = new LevelTheme(
            IsometricSprites.DIRT_TILES,
            IsometricSprites.DIRT,
            IsometricSprites.STONE_WALL_AGED,
            IsometricSprites.STONE_WALL_BROKEN,
            IsometricSprites.STONE_WALL_HALF);

    /** @return le thème du niveau donné (le dernier thème sert aussi au-delà du niveau 3) */
    static LevelTheme forLevel(int levelNumber) {
        return switch (levelNumber) {
            case 1 -> STONE_CRYPT;
            case 2 -> WOODEN_CELLAR;
            default -> DIRT_CAVERN;
        };
    }

    /** @return le sprite du sol de la case : sa variante pour environ une case sur cinq */
    Sprite floorAt(Position cell) {
        return isAccent(cell, 5) ? floorAccent : floor;
    }

    /** @return le sprite du mur extérieur de la case : sa variante pour environ un mur sur quatre */
    Sprite outerWallAt(Position cell) {
        return isAccent(cell, 4) ? outerWallAccent : outerWall;
    }

    /**
     * @return vrai pour environ une case sur {@code period} ; les coefficients 7
     *         et 13 combinent les deux coordonnées pour répartir ces cases sur
     *         toute la grille
     */
    private static boolean isAccent(Position cell, int period) {
        return Math.floorMod(cell.x() * 7 + cell.y() * 13, period) == 0;
    }
}