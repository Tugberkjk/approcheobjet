package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.item.Chest;
import fr.ubordeaux.ao.dungeon.model.Direction;
import fr.ubordeaux.ao.dungeon.model.observer.Observer;
import fr.ubordeaux.ao.mazing.view.Renderable;
import fr.ubordeaux.ao.mazing.view.entity.Entity;
import fr.ubordeaux.ao.mazing.view.sprite.IsometricSprites;
import fr.ubordeaux.ao.mazing.view.sprite.Sprite;

/** Affiche un coffre, fermé ou ouvert selon l'état du modèle. */
final class ChestView implements Observer, SceneElement {

    private final Chest chest;
    private final Entity entity;

    ChestView(Chest chest, Direction facing) {
        this.chest = chest;
        this.entity = new Entity(currentSprite(), Orientations.of(facing),
                chest.getPosition().x(), chest.getPosition().y(), 0, 1.3);
        entity.setRenderOffset(0, -28);
        chest.addObserver(this);
    }

    @Override
    public void update() {
        entity.setSprite(currentSprite());
    }

    private Sprite currentSprite() {
        return chest.isOpened() ? IsometricSprites.CHEST_OPEN : IsometricSprites.CHEST_CLOSED;
    }

    @Override
    public Renderable renderable() {
        return entity;
    }

    @Override
    public void dispose() {
        chest.removeObserver(this);
    }
}
