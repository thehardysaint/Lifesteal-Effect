package com.hardysaint.lifesteal.event;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import com.hardysaint.lifesteal.network.ModMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-side handler for Lifesteal Effect healing.
 *
 * <p>Subscribes to {@link LivingDamageEvent} at {@link EventPriority#LOWEST} so
 * earlier listeners can change the attack before lifesteal is processed. The
 * damage amount here is the final post-armor, post-potion, post-absorption
 * value, which is what we want for percentage-based healing.</p>
 */
@Mod.EventBusSubscriber(modid = LifestealMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifestealEvents {
    private LifestealEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.getAmount() <= 0.0F) {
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

        MobEffectInstance lifesteal = activeLifesteal(attacker);
        if (lifesteal == null) {
            return;
        }

        int amplifier = Math.max(0, Math.min(LifestealConfig.amplifierCap(), lifesteal.getAmplifier()));

        // --- Source filtering -----------------------------------------------------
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

        // --- Target filtering -----------------------------------------------------
        LivingEntity target = event.getEntity();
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
        if (LifestealConfig.visualOverlayEnabled() && attacker instanceof ServerPlayer sp) {
            ModMessages.sendHealTo(sp, (float) heal);
        }
    }

    /**
     * Finds the lifesteal effect instance on an entity.
     *
     * <p>Minecraft 1.20.5+ looks effects up by {@code Holder}, so the instance is
     * found by comparing the registered effect itself. This keeps the lookup
     * identical on Forge, NeoForge and Fabric.</p>
     */
    private static MobEffectInstance activeLifesteal(LivingEntity entity) {
        MobEffect lifesteal = ModEffects.LIFESTEAL.get();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getEffect().value() == lifesteal) {
                return instance;
            }
        }
        return null;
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
     */
    private static boolean isBoss(LivingEntity entity) {
        return entity instanceof EnderDragon
                || entity instanceof WitherBoss
                || entity instanceof ElderGuardian;
    }
}
