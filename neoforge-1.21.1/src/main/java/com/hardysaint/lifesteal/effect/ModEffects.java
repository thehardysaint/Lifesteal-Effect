package com.hardysaint.lifesteal.effect;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the Lifesteal Effect's custom status effect.
 *
 * <p>NeoForge 1.21 registers against the vanilla {@code Registries.MOB_EFFECT}
 * key and returns a {@link DeferredHolder}, which is itself a
 * {@code Holder<MobEffect>} — that is what 1.20.5+ effect lookups expect.</p>
 */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, LifestealMod.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> LIFESTEAL =
            EFFECTS.register("lifesteal", LifestealEffect::new);

    private ModEffects() {
    }

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
