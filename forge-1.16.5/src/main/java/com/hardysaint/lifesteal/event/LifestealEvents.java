package com.hardysaint.lifesteal.event;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import com.hardysaint.lifesteal.network.ModMessages;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.monster.ElderGuardianEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-side handler for Lifesteal Effect healing.
 *
 * <p>Subscribes to {@link LivingDamageEvent} at {@link EventPriority#LOWEST} so
 * earlier listeners can cancel the attack before lifesteal is processed. The
 * damage amount here is the final post-armor, post-potion, post-absorption
 * value, which is what we want for percentage-based healing.</p>
 *
 * <p>1.16.5 has no damage-type tags, so the melee / projectile / indirect split
 * is derived from the {@link DamageSource} itself: the immediate source being
 * the attacker means melee, {@code isProjectile()} means a projectile, and
 * anything else caused by the player is indirect. That reproduces the exact
 * classification the 1.20.1 build gets from {@code DamageTypes}.</p>
 */
@Mod.EventBusSubscriber(modid = LifestealMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifestealEvents {
    private LifestealEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }

        if (!LifestealConfig.enabled()) {
            return;
        }

        float damage = event.getAmount();
        if (damage < LifestealConfig.minDamageToTrigger()) {
            return;
        }

        DamageSource source = event.getSource();

        // getEntity() is the causing entity. For player-fired projectiles this is
        // the player who fired; for melee it is the player.
        Entity causingEntity = source.getEntity();
        if (!(causingEntity instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity attacker = (PlayerEntity) causingEntity;

        // Run only on the logical server; the client receives the resulting health sync.
        if (attacker.level.isClientSide || !attacker.isAlive()) {
            return;
        }

        EffectInstance lifesteal = attacker.getEffect(ModEffects.LIFESTEAL.get());
        if (lifesteal == null) {
            return;
        }

        int amplifier = Math.max(0, Math.min(LifestealConfig.amplifierCap(), lifesteal.getAmplifier()));

        // --- Source filtering -----------------------------------------------------
        // Melee: the attacker is the direct source of the damage. Projectiles are a
        // subset of indirect damage; everything else player-caused is "indirect"
        // (thorns, TNT, fire spread, etc.).
        boolean isMelee = source.getDirectEntity() == attacker;
        boolean isProjectile = !isMelee && source.isProjectile();

        if (!isMelee) {
            if (isProjectile) {
                if (!LifestealConfig.allowProjectile()) {
                    return;
                }
            } else {
                // Any other indirect source (thorns, fire_tick caused by player, etc.).
                if (!LifestealConfig.allowIndirect()) {
                    return;
                }
            }
        }

        // --- Target filtering -----------------------------------------------------
        LivingEntity target = event.getEntityLiving();
        if (target == attacker) {
            // Self-inflicted damage never lifesteals, even from modded sources.
            return;
        }
        if (LifestealConfig.blacklistPlayers() && target instanceof PlayerEntity) {
            return;
        }
        if (LifestealConfig.blacklistBosses() && isBoss(target)) {
            return;
        }

        // --- Compute heal ---------------------------------------------------------
        double heal = computeHeal(amplifier, damage);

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

        // --- Visual feedback (HUD overlay only — no potion effect) ---------------
        // Notify the attacker's client (and, when onlySelf = false, nearby players'
        // clients) so it can render the bouncing-heart + "+N" popup. Nothing is
        // applied as a status effect, so the inventory never shows a
        // "Regeneration" icon. Purely a HUD draw.
        if (LifestealConfig.visualOverlayEnabled() && attacker instanceof ServerPlayerEntity) {
            ModMessages.sendHealTo((ServerPlayerEntity) attacker, (float) heal);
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
        return entity instanceof EnderDragonEntity
                || entity instanceof WitherEntity
                || entity instanceof ElderGuardianEntity;
    }
}
