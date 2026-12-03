package com.hardysaint.lifesteal.event;

import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import com.hardysaint.lifesteal.network.ModMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.player.Player;

/**
 * Server-side handler for Lifesteal Effect healing (Fabric port).
 *
 * <p>This is the direct port of the Forge 1.2.1
 * {@code LifestealEvents#onLivingDamage}. On Forge it ran from
 * {@code LivingDamageEvent} (post-armor, post-absorption final damage); on
 * Fabric it is invoked from
 * {@link com.hardysaint.lifesteal.mixin.LivingEntityMixin} after
 * {@code LivingEntity#actuallyHurt} finishes, with the actual health damage
 * dealt (health-before minus health-after). That preserves the same
 * "damage actually dealt" semantics as the Forge build.</p>
 *
 * <p>Filtering and heal computation are identical to the Forge build:</p>
 * <ul>
 *   <li>master toggle, min-damage threshold, amplifier clamp + cap;</li>
 *   <li>source filtering (melee always; projectile/indirect gated by config);</li>
 *   <li>target filtering (players / bosses blacklistable);</li>
 *   <li>heal computed per {@link LifestealConfig.HealMode}, optionally capped
 *       per hit and clamped to missing health;</li>
 *   <li>a server->client packet fires the HUD overlay (no potion effect).</li>
 * </ul>
 */
public final class LifestealEvents {
    private LifestealEvents() {
    }

    /**
     * Run after a {@link LivingEntity} took real health damage. Decides whether
     * the attacker (if any, and if it has the Lifesteal effect) should be healed
     * and notifies the attacker's client for the HUD overlay.
     *
     * @param target       the entity that was damaged.
     * @param source       the damage source.
     * @param damageDealt  actual health damage dealt (post-armor, post-absorption).
     */
    public static void onLivingDamaged(LivingEntity target, DamageSource source, float damageDealt) {
        if (damageDealt <= 0.0F) {
            return;
        }
        if (!LifestealConfig.enabled()) {
            return;
        }
        if (damageDealt < LifestealConfig.minDamageToTrigger()) {
            return;
        }

        // getEntity() on the DamageSource is the causing entity. For player-fired
        // projectiles this is the player who fired; for melee it is the player.
        Entity causingEntity = source.getEntity();
        if (!(causingEntity instanceof Player attacker)) {
            return;
        }

        // Run only on the logical server; the client receives the resulting health sync.
        if (attacker.level().isClientSide || !attacker.isAlive()) {
            return;
        }

        MobEffectInstance lifesteal = attacker.getEffect(ModEffects.LIFESTEAL);
        if (lifesteal == null) {
            return;
        }

        int amplifier = Math.max(0, Math.min(LifestealConfig.amplifierCap(), lifesteal.getAmplifier()));

        // --- Source filtering -------------------------------------------------
        // DamageTypes.PLAYER_ATTACK is the vanilla melee tag. Everything else caused
        // by the player is "indirect" (arrows, tridents, thorns, TNT, etc.). Projectiles
        // are a subset of indirect.
        boolean isMelee = source.is(DamageTypes.PLAYER_ATTACK);
        boolean isProjectile = source.is(DamageTypes.ARROW)
                || source.is(DamageTypes.TRIDENT)
                || source.is(DamageTypes.MOB_PROJECTILE)
                || source.is(DamageTypes.THROWN)
                || source.is(DamageTypes.FIREBALL);

        if (isMelee) {
            // Melee is always allowed (the core use case). No further source gate.
        } else if (isProjectile) {
            if (!LifestealConfig.allowProjectile()) {
                return;
            }
        } else {
            // Any other indirect source (thorns, fire_tick caused by player, etc.).
            if (!LifestealConfig.allowIndirect()) {
                return;
            }
        }

        // --- Target filtering -------------------------------------------------
        if (target == attacker) {
            // Self-inflicted damage never lifesteals, even from modded sources.
            return;
        }
        if (LifestealConfig.blacklistPlayers() && target instanceof Player) {
            return;
        }
        if (LifestealConfig.blacklistBosses() && isBoss(target)) {
            return;
        }

        // --- Compute heal -----------------------------------------------------
        double heal = computeHeal(amplifier, damageDealt);

        // Optional per-hit hard cap.
        double maxPerHit = LifestealConfig.maxHealPerHit();
        if (maxPerHit > 0.0 && heal > maxPerHit) {
            heal = maxPerHit;
        }

        // Clamp to missing health so we never "overheal".
        if (LifestealConfig.respectMaxHealth()) {
            float missing = attacker.getMaxHealth() - attacker.getHealth();
            if (missing <= 0.0F) {
                return;
            }
            if (heal > missing) {
                heal = missing;
            }
        }

        if (heal <= 0.0) {
            return;
        }

        attacker.heal((float) heal);

        // --- Visual feedback (HUD overlay only — no potion effect) -----------
        // Notify the attacker's client so it can render the bouncing-heart + "+N"
        // popup. Nothing is applied to the player as a status effect, so the
        // inventory never shows a "Regeneration" icon. Purely a HUD draw.
        if (LifestealConfig.visualOverlayEnabled() && attacker instanceof ServerPlayer sp) {
            ModMessages.sendHealTo(sp, (float) heal);
        }
    }

    /**
     * Maps the (amplifier, damage) pair onto a heal amount per the configured mode.
     */
    private static double computeHeal(int amplifier, float damage) {
        double base;
        if (LifestealConfig.healMode() == LifestealConfig.HealMode.LINEAR) {
            base = LifestealConfig.healBaseAmount() + amplifier * LifestealConfig.healPerAmplifier();
        } else {
            // FLAT: original 1.0.0 behaviour. Amplifier 0 heals the configured base;
            // any amplifier > 0 heals that amplifier value (clamped) for backward compat.
            base = amplifier == 0
                    ? LifestealConfig.healBaseAmount()
                    : (double) amplifier;
        }

        double pct = LifestealConfig.healPercentageOfDamage();
        if (pct > 0.0) {
            base += pct * damage;
        }
        return base;
    }

    /**
     * Vanilla boss classification used by the {@code blacklistBosses} option.
     * Uses instanceof rather than entity-type tags so it works without datapack edits.
     */
    private static boolean isBoss(LivingEntity entity) {
        return entity instanceof EnderDragon
                || entity instanceof WitherBoss
                || entity instanceof ElderGuardian;
    }
}
