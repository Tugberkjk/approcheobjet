package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.mazing.view.sprite.IsometricSprites;
import fr.ubordeaux.ao.mazing.view.sprite.Sprite;

record LevelTheme(
        Sprite floor,
        Sprite floorAccent,
        Sprite outerWall,
        Sprite outerWallAccent,
        Sprite innerWall) {

    private static final LevelTheme STONE_CRYPT = new LevelTheme(
            IsometricSprites.STONE,
            IsometricSprites.STONE_UNEVEN,
            IsometricSprites.STONE_WALL,
            IsometricSprites.STONE_WALL_WINDOW,
            IsometricSprites.STONE_WALL_HALF);

    private static final LevelTheme WOODEN_CELLAR = new LevelTheme(
            IsometricSprites.PLANKS,
            IsometricSprites.PLANKS_BROKEN,
            IsometricSprites.STONE_WALL_AGED,
            IsometricSprites.STONE_WALL_ARCHWAYS,
            IsometricSprites.STONE_WALL_HALF);

    private static final LevelTheme DIRT_CAVERN = new LevelTheme(
            IsometricSprites.DIRT_TILES,
            IsometricSprites.DIRT,
            IsometricSprites.STONE_WALL_AGED,
            IsometricSprites.STONE_WALL_BROKEN,
            IsometricSprites.STONE_WALL_HALF);

    static LevelTheme forLevel(int levelNumber) {
        return switch (levelNumber) {
            case 1 -> STONE_CRYPT;
            case 2 -> WOODEN_CELLAR;
            default -> DIRT_CAVERN;
        };
    }

    Sprite floorAt(Position cell) {
        return isAccent(cell, 5) ? floorAccent : floor;
    }

    Sprite outerWallAt(Position cell) {
        return isAccent(cell, 4) ? outerWallAccent : outerWall;
    }

    private static boolean isAccent(Position cell, int period) {
        return Math.floorMod(cell.x() * 7 + cell.y() * 13, period) == 0;
    }
}