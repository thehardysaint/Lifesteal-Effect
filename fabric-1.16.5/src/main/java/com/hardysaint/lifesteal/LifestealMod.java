package com.hardysaint.lifesteal;

import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Main entry point for the Lifesteal Effect mod (Fabric, Minecraft 1.16.5).
 *
 * <p>Registers the custom status effect on the vanilla status effect registry,
 * loads/reloads the JSON config when the server starts or reloads, and leaves
 * the healing logic to the {@link com.hardysaint.lifesteal.mixin.LivingEntityMixin},
 * which runs after {@code LivingEntity#actuallyHurt} computes the final damage.</p>
 *
 * <p>1.16.5's Fabric API predates the SLF4J-backed logger every 1.18+ mod uses,
 * so this uses the log4j logger Minecraft itself ships with.</p>
 */
public final class LifestealMod implements ModInitializer {
    public static final String MOD_ID = "lifesteal";
    public static final Logger LOGGER = LogManager.getLogger("Lifesteal Effect");

    @Override
    public void onInitialize() {
        ModEffects.register();

        LifestealConfig.load();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> LifestealConfig.load());
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, rm) -> LifestealConfig.load());

        LOGGER.info("Lifesteal Effect initialized (Fabric 1.16.5).");
    }
}
