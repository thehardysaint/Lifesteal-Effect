package com.hardysaint.lifesteal;

import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import com.hardysaint.lifesteal.network.ModMessages;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Main entry point for the Lifesteal Effect mod (NeoForge).
 *
 * <p>Registers the custom mob effect on the mod event bus, registers the config
 * spec, and registers the payload type used to tell the client when a lifesteal
 * heal happened (so the HUD overlay can fire).</p>
 *
 * <p>NeoForge 1.20.5+ injects the mod event bus and the {@link ModContainer}
 * into the mod constructor; the old {@code ModLoadingContext} is gone.</p>
 */
@Mod(LifestealMod.MOD_ID)
public final class LifestealMod {
    public static final String MOD_ID = "lifesteal";

    public LifestealMod(IEventBus modEventBus, ModContainer modContainer) {
        ModEffects.register(modEventBus);

        // Register the payload type. Done at construction so it is ready before
        // any LivingDamageEvent can fire.
        modEventBus.addListener(ModMessages::register);

        // Register the config. The file config/lifesteal-common.toml is written
        // on first launch with the spec defaults.
        modContainer.registerConfig(ModConfig.Type.COMMON, LifestealConfig.SPEC, "lifesteal-common.toml");
    }
}
