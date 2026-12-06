package fr.ubordeaux.ao.dungeon.view;

import fr.ubordeaux.ao.dungeon.model.entity.CharacterState;
import fr.ubordeaux.ao.mazing.view.sound.CrusaderCombatSounds;
import fr.ubordeaux.ao.mazing.view.sound.CrusaderStaticSounds;
import fr.ubordeaux.ao.mazing.view.sound.FootstepSound;

/**
 * Effets sonores du héros, synthétisés par Mazing. Si la machine n'a pas de
 * sortie audio utilisable, le jeu continue simplement sans son.
 *
 * <p>Comme le demande le guide de Mazing, les ressources audio sont libérées
 * par {@link #close()} à la fermeture du jeu.</p>
 */
final class SoundEffects implements AutoCloseable {

    private final FootstepSound footsteps;
    private final CrusaderCombatSounds combat;
    private final CrusaderStaticSounds shield;

    private SoundEffects(FootstepSound footsteps, CrusaderCombatSounds combat, CrusaderStaticSounds shield) {
        this.footsteps = footsteps;
        this.combat = combat;
        this.shield = shield;
    }

    /** @return des effets sonores qui jouent vraiment, ou muets si l'audio est indisponible */
    static SoundEffects create() {
        try {
            return new SoundEffects(new FootstepSound(), new CrusaderCombatSounds(), new CrusaderStaticSounds());
        } catch (IllegalStateException audioUnavailable) {
            return silent();
        }
    }

    /** @return des effets sonores qui ne jouent rien */
    static SoundEffects silent() {
        return new SoundEffects(null, null, null);
    }

    /** Joue le son associé au nouvel état d'un personnage, s'il y en a un. */
    void stateChanged(CharacterState state) {
        if (combat == null) {
            return;
        }
        switch (state) {
            case ATTACKING -> combat.playAttack();
            case HURT -> combat.playHit();
            case DEAD -> combat.playDeathCry();
            default -> {
                // Pas de son pour les autres états.
            }
        }
    }

    /** Joue un bruit de pas. */
    void footstep() {
        if (footsteps != null) {
            footsteps.play();
        }
    }

    /** Joue le choc d'un coup arrêté par le bouclier. */
    void shieldBlock() {
        if (shield != null) {
            shield.playShieldBlock();
        }
    }

    /** Libère les ressources audio de Mazing ; aucun son ne doit être joué ensuite. */
    @Override
    public void close() {
        if (footsteps != null) {
            footsteps.close();
        }
        if (combat != null) {
            combat.close();
        }
        if (shield != null) {
            shield.close();
        }
    }
}
