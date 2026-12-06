package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.Position;
import fr.ubordeaux.ao.dungeon.model.entity.CharacterState;
import fr.ubordeaux.ao.dungeon.model.entity.GameCharacter;
import fr.ubordeaux.ao.dungeon.model.observer.Observer;
import fr.ubordeaux.ao.mazing.view.Renderable;
import fr.ubordeaux.ao.mazing.view.entity.AnimatedEntity;
import fr.ubordeaux.ao.mazing.view.sprite.AnimatedOrientedSprite;

/**
 * Affiche un personnage du modèle avec un {@link AnimatedEntity} de Mazing.
 * Observe ce personnage et recopie sa position, son orientation et son état
 * à chaque changement.
 */
final class CharacterView implements Observer, SceneElement {

    /** Images de l'animation de marche où l'on entend un pas. */
    private static final int FIRST_STEP_FRAME = 0;
    private static final int SECOND_STEP_FRAME = 7;
    /** Image de l'animation CRUSADER_BLOCK où le bouclier est complètement levé. */
    private static final int SHIELD_RAISED_FRAME = 7;
    /** Vitesse d'origine des animations de Mazing. */
    private static final double NORMAL_ANIMATION_SPEED = 1.0;
    /** Le bouclier se lève deux fois plus vite que l'animation d'origine, pour être réactif. */
    private static final double SHIELD_ANIMATION_SPEED = 2.0;
    /** L'animation de course est jouée un peu plus vite que la vitesse d'origine. */
    private static final double RUNNING_ANIMATION_SPEED = 1.2;

    private final GameCharacter character;
    private final CharacterLook look;
    private final SoundEffects sounds;
    private final AnimatedEntity entity;
    private CharacterState shownState;
    private int shownBlockedHits;

    CharacterView(GameCharacter character, CharacterLook look, SoundEffects sounds) {
        this.character = character;
        this.look = look;
        this.sounds = sounds;
        this.shownState = character.getState();
        this.shownBlockedHits = character.getBlockedHits();
        Position cell = character.getPosition();
        this.entity = new AnimatedEntity(look.spriteFor(shownState),
                Orientations.of(character.getFacing()), cell.x(), cell.y(), 0);
        entity.setAnimationFrameListener(this::onNewFrame);
        character.addObserver(this);
        update();
    }

    @Override
    public void update() {
        entity.setPosition(character.getPreciseX(), character.getPreciseY(), 0);
        entity.setOrientation(Orientations.of(character.getFacing()));
        if (character.getState() != shownState) {
            showState(character.getState());
        }
        if (character.getBlockedHits() > shownBlockedHits) {
            shownBlockedHits = character.getBlockedHits();
            sounds.shieldBlock();
        }
    }

    private void showState(CharacterState state) {
        shownState = state;
        AnimatedOrientedSprite sprite = look.spriteFor(state);
        // setSprite relance l'animation depuis le début : on ne l'appelle que si elle change.
        if (entity.getSprite() != sprite) {
            entity.setSprite(sprite);
        }
        // La vitesse est conservée d'une animation à l'autre : on la fixe à chaque changement.
        entity.setAnimationSpeed(state == CharacterState.BLOCKING ? SHIELD_ANIMATION_SPEED : state == CharacterState.RUNNING ? RUNNING_ANIMATION_SPEED : NORMAL_ANIMATION_SPEED);
        entity.setAnimationPaused(false);
        sounds.stateChanged(state);
    }

    /** Appelée par Mazing à chaque nouvelle image de l'animation. */
    private void onNewFrame(int frame) {
        if (shouldFreezeOn(frame)) {
            entity.setAnimationPaused(true);
        } else if ((shownState == CharacterState.WALKING || shownState == CharacterState.RUNNING)
                && (frame == FIRST_STEP_FRAME || frame == SECOND_STEP_FRAME)) {
            sounds.footstep();
        }
    }

    /**
     * @return vrai si l'animation doit s'arrêter sur cette image : le corps
     *         reste au sol après la mort, et le bouclier reste levé tant que
     *         le personnage se protège
     */
    private boolean shouldFreezeOn(int frame) {
        return switch (shownState) {
            case DEAD -> frame == entity.getSprite().animationSize() - 1;
            case BLOCKING -> frame >= SHIELD_RAISED_FRAME;
            default -> false;
        };
    }

    @Override
    public Renderable renderable() {
        return entity;
    }

    @Override
    public void dispose() {
        character.removeObserver(this);
    }
}
