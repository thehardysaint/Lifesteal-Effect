package com.hardysaint.lifesteal.mixin;

import com.hardysaint.lifesteal.event.LifestealEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
 * Forge {@code LivingDamageEvent#getAmount} gave (final post-everything damage).
 * If {@code actuallyHurt} returns early or the entity dies, {@code damageDealt}
 * is still correct (health went down by exactly the hit's effect).</p>
 *
 * <p>A {@link ThreadLocal} holds the HEAD snapshot so the two injections share
 * state without fields on the target instance (which would be shared across
 * recursive calls).</p>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private static final ThreadLocal<Float> HEALTH_BEFORE = ThreadLocal.withInitial(() -> -1.0F);

    /**
     * Capture health at the head of {@code actuallyHurt}. Marked to fire even
     * if the vanilla body returns early, so the TAIL always has a valid
     * snapshot to diff against (guard: we only act when {@code healthBefore >= 0}).
     */
    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void lifesteal$captureHealthBefore(DamageSource source, float amount,
                                              CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        HEALTH_BEFORE.set(self.getHealth());
    }

    /**
     * At the tail, compute the real health damage and hand off to the
     * server-side lifesteal handler. {@code cancellable = false} so we never
     * alter vanilla behaviour.
     */
    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void lifesteal$afterHurt(DamageSource source, float amount,
                                     CallbackInfoReturnable<Boolean> cir) {
        Float before = HEALTH_BEFORE.get();
        // Always clean up the thread-local, even on early returns.
        HEALTH_BEFORE.remove();
        if (before == null || before < 0.0F) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        float after = self.getHealth();
        float damageDealt = before - after;
        if (damageDealt <= 0.0F) {
            return;
        }
        // The handler does all filtering (master toggle, source, target,
        // amplifier, heal mode, caps) and the server->client overlay packet.
        LifestealEvents.onLivingDamaged(self, source, damageDealt);
    }
}
