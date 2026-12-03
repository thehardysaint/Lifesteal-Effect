package com.hardysaint.lifesteal;

import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.effect.ModEffects;
import com.hardysaint.lifesteal.network.ModMessages;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the Lifesteal Effect mod (Fabric).
 *
 * <p>Registers the custom status effect on the common registry, sets up the
 * networking channel used to tell the client when a lifesteal heal happened
 * (so the HUD overlay can fire), and loads/reloads the JSON config when the
 * server starts/reloads.</p>
 *
 * <p>The actual healing logic lives in the
 * {@link com.hardysaint.lifesteal.mixin.LivingEntityMixin}, which runs after
 * {@code LivingEntity#actuallyHurt} computes the final post-armor damage.</p>
 */
public final class LifestealMod implements ModInitializer {
    public static final String MOD_ID = "lifesteal";
    public static final Logger LOGGER = LoggerFactory.getLogger("Lifesteal Effect");

    @Override
    public void onInitialize() {
        // Register the custom status effect (vanilla status effect registry).
        ModEffects.register();

        // The server->client HUD-overlay channel needs no server-side
        // registration: the receiver is registered client-side in
        // LifestealClient via ModMessages#registerClientReceiver.

        // (Re)load the JSON config when the integrated/dedicated server is
        // starting, and again when the server is reloading (e.g. /reload).
        LifestealConfig.load();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> LifestealConfig.load());
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, rm) -> LifestealConfig.load());

        LOGGER.info("Lifesteal Effect initialized (Fabric).");
    }
}
