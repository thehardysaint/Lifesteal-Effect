package com.hardysaint.lifesteal.event;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import com.hardysaint.lifesteal.network.ModMessages;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityElderGuardian;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Server-side handler for Lifesteal Effect healing (Forge 1.12.2 port).
 *
 * <p>Subscribes to {@link LivingDamageEvent} at {@link EventPriority#LOWEST}, the
 * same event and priority the 1.16.5/1.20.1 Forge builds use, so earlier
 * listeners can cancel the attack before lifesteal is processed and the damage
 * amount is the final post-armor value.</p>
 *
 * <p>Filtering and heal computation are identical to every other build. 1.12.2
 * has no damage-type tags, so the melee / projectile / indirect split comes from
 * the {@link DamageSource}: the attacker being the immediate source means melee,
 * {@code isProjectile()} means a projectile, anything else player-caused is
 * indirect.</p>
 */
@Mod.EventBusSubscriber(modid = LifestealMod.MOD_ID)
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

        // getTrueSource() is the causing entity: the player for melee, and the
        // shooter for player-fired projectiles.
        Entity causingEntity = source.getTrueSource();
        if (!(causingEntity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer attacker = (EntityPlayer) causingEntity;

        // Run only on the logical server; the client receives the resulting health sync.
        if (attacker.world.isRemote || !attacker.isEntityAlive()) {
            return;
        }

        PotionEffect lifesteal = attacker.getActivePotionEffect(ModEffects.LIFESTEAL);
        if (lifesteal == null) {
            return;
        }

        int amplifier = Math.max(0, Math.min(LifestealConfig.amplifierCap(), lifesteal.getAmplifier()));

        // --- Source filtering -------------------------------------------------
        boolean isMelee = source.getImmediateSource() == attacker;
        boolean isProjectile = !isMelee && source.isProjectile();

        if (!isMelee) {
            if (isProjectile) {
                if (!LifestealConfig.allowProjectile()) {
                    return;
                }
            } else {
                if (!LifestealConfig.allowIndirect()) {
                    return;
                }
            }
        }

        // --- Target filtering -------------------------------------------------
        EntityLivingBase target = event.getEntityLiving();
        if (target == attacker) {
            // Self-inflicted damage never lifesteals, even from modded sources.
            return;
        }
        if (LifestealConfig.blacklistPlayers() && target instanceof EntityPlayer) {
            return;
        }
        if (LifestealConfig.blacklistBosses() && isBoss(target)) {
            return;
        }

        // --- Compute heal -----------------------------------------------------
        double heal = computeHeal(amplifier, damage);

        double maxPerHit = LifestealConfig.maxHealPerHit();
        if (maxPerHit > 0.0 && heal > maxPerHit) {
            heal = maxPerHit;
        }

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
        if (LifestealConfig.visualOverlayEnabled() && attacker instanceof EntityPlayerMP) {
            ModMessages.sendHealTo((EntityPlayerMP) attacker, (float) heal);
        }
    }

    /** Maps the (amplifier, damage) pair onto a heal amount per the configured mode. */
    private static double computeHeal(int amplifier, float damage) {
        double base;
        if (LifestealConfig.healMode() == LifestealConfig.HealMode.LINEAR) {
            base = LifestealConfig.healBaseAmount() + amplifier * LifestealConfig.healPerAmplifier();
        } else {
            // FLAT: original 1.0.0 behaviour.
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

    /** Vanilla boss classification used by the {@code blacklistBosses} option. */
    private static boolean isBoss(EntityLivingBase entity) {
        return entity instanceof EntityDragon
                || entity instanceof EntityWither
                || entity instanceof EntityElderGuardian;
    }
}
