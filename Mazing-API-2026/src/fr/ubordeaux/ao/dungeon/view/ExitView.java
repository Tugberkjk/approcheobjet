package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.level.Exit;
import fr.ubordeaux.ao.dungeon.model.observer.Observer;
import fr.ubordeaux.ao.mazing.view.Renderable;
import fr.ubordeaux.ao.mazing.view.entity.OccludingEntity;
import fr.ubordeaux.ao.mazing.view.sprite.IsometricSprites;
import fr.ubordeaux.ao.mazing.view.sprite.Sprite;

/** Affiche la porte de sortie, fermée ou ouverte selon l'état du modèle. */
final class ExitView implements Observer, SceneElement {

    private final Exit exit;
    private final OccludingEntity entity;

    ExitView(Exit exit) {
        this.exit = exit;
        this.entity = new OccludingEntity(currentSprite(), Orientations.of(exit.getSide()),
                exit.getPosition().x(), exit.getPosition().y(), 0);
        exit.addObserver(this);
    }

    @Override
    public void update() {
        entity.setSprite(currentSprite());
    }

    private Sprite currentSprite() {
        return exit.isOpen() ? IsometricSprites.STONE_WALL_GATE_OPEN : IsometricSprites.STONE_WALL_GATE_CLOSED;
    }

    @Override
    public Renderable renderable() {
        return entity;
    }

    @Override
    public void dispose() {
        exit.removeObserver(this);
    }
}
