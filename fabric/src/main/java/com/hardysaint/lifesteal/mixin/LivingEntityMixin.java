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
 * <p>A {@link ThreadLocal} holds the HEAD snapshot so the two injections share
 * state without fields on the target instance (which would be shared across
 * recursive calls). The snapshot is a one-element {@code float[]} reused per
 * thread so no {@code Float} is boxed on every damage event.</p>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Sentinel meaning "no snapshot captured". */
    @Unique
    private static final float LIFESTEAL_NO_SNAPSHOT = -1.0F;

    /** Per-thread snapshot holder: {@code float[0]} = health before the hit. */
    @Unique
    private static final ThreadLocal<float[]> LIFESTEAL_HEALTH_BEFORE =
            ThreadLocal.withInitial(() -> new float[]{LIFESTEAL_NO_SNAPSHOT});

    /**
     * Capture health at the head of {@code actuallyHurt}. The TAIL handler only
     * acts when a snapshot is present, so an early return in vanilla's body can
     * never produce a bogus damage value.
     */
    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void lifesteal$captureHealthBefore(DamageSource source, float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        LIFESTEAL_HEALTH_BEFORE.get()[0] = self.getHealth();
    }

    /**
     * At the tail, compute the real health damage and hand off to the
     * server-side lifesteal handler. Never alters vanilla behaviour — the
     * injection is not cancellable and touches no vanilla state.
     */
    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void lifesteal$afterHurt(DamageSource source, float amount, CallbackInfo ci) {
        float[] slot = LIFESTEAL_HEALTH_BEFORE.get();
        float before = slot[0];
        slot[0] = LIFESTEAL_NO_SNAPSHOT;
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
