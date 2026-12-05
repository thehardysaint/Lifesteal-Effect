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
 * <p>Identical strategy to the 1.20.1 Fabric build: capture health at the HEAD
 * of {@code actuallyHurt}, then at the TAIL compute the actual HP lost to this
 * hit (post-armor, post-potion, post-absorption) — the same "damage actually
 * dealt" semantics the Forge builds get from {@code LivingDamageEvent}.</p>
 *
 * <p>{@code actuallyHurt} is {@code protected} on 1.16.5, which is fine for a
 * mixin target. The snapshot lives in a {@link Unique} float field on the
 * damaged entity, so nested damage resolution cannot clobber it.</p>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Health of this entity at the HEAD of {@code actuallyHurt}; negative = no snapshot. */
    @Unique
    private float lifesteal$healthBefore = -1.0F;

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void lifesteal$captureHealthBefore(DamageSource source, float amount, CallbackInfo ci) {
        lifesteal$healthBefore = ((LivingEntity) (Object) this).getHealth();
    }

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
