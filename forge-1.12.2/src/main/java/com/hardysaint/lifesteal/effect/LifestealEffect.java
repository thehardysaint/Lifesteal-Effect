package com.hardysaint.lifesteal.effect;

import net.minecraft.potion.Potion;

/**
 * Marker potion. The healing mechanic is handled entirely by the server-side
 * damage event (see {@link com.hardysaint.lifesteal.event.LifestealEvents}).
 *
 * <p>On 1.12.2 a status effect is a {@link Potion}; its HUD icon comes from the
 * vanilla {@code textures/gui/container/inventory.png} effect atlas, so this
 * build points at a vanilla atlas cell instead of shipping a custom 1.20.1-style
 * {@code textures/mob_effect} sprite (1.12.2 has no per-effect icon files).</p>
 */
public final class LifestealEffect extends Potion {
    public LifestealEffect() {
        super(false, 0xC62845);
        setPotionName("effect.lifesteal.lifesteal");
        // Vanilla atlas cell for the "regeneration"-style heart icon.
        setIconIndex(6, 1);
    }
}
