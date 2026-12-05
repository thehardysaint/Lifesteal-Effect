package com.hardysaint.lifesteal.effect;

import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;

/**
 * Marker effect. The healing mechanic is handled entirely by the server-side
 * damage event (see {@link com.hardysaint.lifesteal.event.LifestealEvents}).
 * This class only selects the visual category and tint colour.
 *
 * <p>On 1.16.5 the effect base class is {@link Effect} and its category is an
 * {@link EffectType} instead of the 1.19+ {@code MobEffect}/{@code
 * MobEffectCategory} pair; everything else is unchanged.</p>
 */
public final class LifestealEffect extends Effect {
    public LifestealEffect() {
        super(EffectType.BENEFICIAL, 0xC62845);
    }
}
