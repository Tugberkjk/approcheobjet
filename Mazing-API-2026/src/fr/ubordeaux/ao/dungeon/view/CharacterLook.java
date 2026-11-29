package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.entity.CharacterState;
import fr.ubordeaux.ao.mazing.view.sprite.AnimatedOrientedSprite;
import fr.ubordeaux.ao.mazing.view.sprite.AnimatedSprites;

/**
 * Apparence d'une sorte de personnage : l'animation Mazing à jouer pour
 * chaque état du modèle.
 */
record CharacterLook(AnimatedOrientedSprite idle,
                     AnimatedOrientedSprite walk,
                     AnimatedOrientedSprite attack,
                     AnimatedOrientedSprite block,
                     AnimatedOrientedSprite hurt,
                     AnimatedOrientedSprite death) {

    static final CharacterLook HERO = new CharacterLook(
            AnimatedSprites.CRUSADER_IDLE,
            AnimatedSprites.CRUSADER_WALK,
            AnimatedSprites.CRUSADER_ATTACK,
            AnimatedSprites.CRUSADER_BLOCK,
            AnimatedSprites.CRUSADER_HIT,
            AnimatedSprites.CRUSADER_DEATH);

    /**
     * Mazing n'a pas d'animation d'attente, de bouclier ni de blessure pour
     * l'araignée : on réutilise la marche.
     */
    static final CharacterLook SPIDER = new CharacterLook(
            AnimatedSprites.SPIDER_WALK,
            AnimatedSprites.SPIDER_WALK,
            AnimatedSprites.SPIDER_ATTACK,
            AnimatedSprites.SPIDER_WALK,
            AnimatedSprites.SPIDER_WALK,
            AnimatedSprites.SPIDER_DEATH);

    /** @return l'animation correspondant à l'état donné */
    AnimatedOrientedSprite spriteFor(CharacterState state) {
        return switch (state) {
            case IDLE -> idle;
            case WALKING -> walk;
            case ATTACKING -> attack;
            case BLOCKING -> block;
            case HURT -> hurt;
            case DEAD -> death;
        };
    }
}
