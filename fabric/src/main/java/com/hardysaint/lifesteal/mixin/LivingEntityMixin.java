package com.hardysaint.lifesteal.mixin;

import com.hardysaint.lifesteal.event.LifestealEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin on {@link LivingEntity#actuallyHurt} to drive the Lifesteal heal.
 *
 * <p>The Forge build used {@code LivingDamageEvent} (post-armor final damage).
 * On Fabric the closest hook that runs with the final post-armor, post-potion,
 * post-absorption health delta is the end of
 * {@code LivingEntity#actuallyHurt(DamageSource, float)}.</p>
 *
 * <p>Strategy: capture the entity's health at the HEAD of {@code actuallyHurt}
 * (before any of vanilla's armor/potion/absorption reduction has been applied
 * to health), then at the TAIL compute {@code damageDealt = healthBefore -
 * healthAfter}. This is the actual HP lost to this hit — the same semantics the
 * Forge {@code LivingDamageEvent#getAmount} gave (final post-everything damage).</p>
 *
 * <p>{@code actuallyHurt} returns {@code void} on 1.20.1, so both injectors use
 * {@link CallbackInfo} (not {@code CallbackInfoReturnable} — that only applies to
 * {@code hurt}, which returns {@code boolean}).</p>
 *
 * <p>The HEAD snapshot lives in a {@link Unique} field on the target instance,
 * so nested damage resolution can never clobber it: a shared per-thread slot
 * would be overwritten if {@code actuallyHurt} on entity A ended up damaging
 * entity B (death drops, modded damage-on-death hooks, …) before A's TAIL ran.
 * The field is a primitive {@code float}, so no boxing happens per hit.</p>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Health of this entity at the HEAD of {@code actuallyHurt}; negative = no snapshot. */
    @Unique
    private float lifesteal$healthBefore = -1.0F;

    /**
     * Capture health at the head of {@code actuallyHurt}. The TAIL handler only
     * acts when a snapshot is present, so an early return in vanilla's body can
     * never produce a bogus damage value.
     */
    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void lifesteal$captureHealthBefore(DamageSource source, float amount, CallbackInfo ci) {
        lifesteal$healthBefore = ((LivingEntity) (Object) this).getHealth();
    }

    /**
     * At the tail, compute the real health damage and hand off to the
     * server-side lifesteal handler. Never alters vanilla behaviour — the
     * injection is not cancellable and touches no vanilla state.
     */
    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void lifesteal$afterHurt(DamageSource source, float amount, CallbackInfo ci) {
        float before = lifesteal$healthBefore;
        lifesteal$healthBefore = -1.0F;
        if (before < 0.0F) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        float damageDealt = before - self.getHealth();
        if (damageDealt <= 0.0F) {
            return;
        }
        // The handler does all filtering (master toggle, source, target,
        // amplifier, heal mode, caps) and the server->client overlay packet.
        LifestealEvents.onLivingDamaged(self, source, damageDealt);
    }
}
