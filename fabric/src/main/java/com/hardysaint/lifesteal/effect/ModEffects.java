package com.hardysaint.lifesteal.effect;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

/**
 * Registers the Lifesteal Effect's custom status effect on the Fabric
 * common registry. On Fabric 1.20.1 the registration happens imperatively
 * at mod-init time via {@link Registry#register}, rather than through a
 * Forge-style {@code DeferredRegister}.
 */
public final class ModEffects {
    /** The registered Lifesteal status effect. */
    public static final MobEffect LIFESTEAL = new LifestealEffect();

    private ModEffects() {
    }

    /** Register the effect. Called from {@link LifestealMod#onInitialize()}. */
    public static void register() {
        Registry.register(BuiltInRegistries.MOB_EFFECT,
                new ResourceLocation(LifestealMod.MOD_ID, "lifesteal"),
                LIFESTEAL);
    }
}
