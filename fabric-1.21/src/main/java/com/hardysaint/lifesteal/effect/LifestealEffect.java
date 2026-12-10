package com.hardysaint.lifesteal.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Marker effect. The healing mechanic is handled entirely by the
 * {@link com.hardysaint.lifesteal.mixin.LivingEntityMixin} after
 * {@code LivingEntity#actuallyHurt} computes the final damage. This class only
 * selects the visual category and tint colour.
 */
public final class LifestealEffect extends MobEffect {
    public LifestealEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xC62845);
    }
}
