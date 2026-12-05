package com.hardysaint.lifesteal;

import com.hardysaint.lifesteal.config.LifestealConfig;
import com.hardysaint.lifesteal.network.ModMessages;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Main entry point for the Lifesteal Effect mod (Forge, Minecraft 1.12.2).
 *
 * <p>1.12.2 has no {@code DeferredRegister} and no {@code ForgeConfigSpec}: the
 * status effect is registered from a {@code RegistryEvent.Register<Potion>}
 * handler (see {@link com.hardysaint.lifesteal.effect.ModEffects}), the config
 * is a classic {@code config/lifesteal.cfg} {@code Configuration} file, and the
 * HUD-overlay packet goes over a {@code SimpleNetworkWrapper} channel.</p>
 */
@Mod(modid = LifestealMod.MOD_ID, name = "Lifesteal Effect", version = "@VERSION@",
        acceptedMinecraftVersions = "[1.12.2]",
        acceptableRemoteVersions = "*")
public final class LifestealMod {
    public static final String MOD_ID = "lifesteal";
    public static final Logger LOGGER = LogManager.getLogger("Lifesteal Effect");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Read config/lifesteal.cfg (written with defaults on first launch).
        LifestealConfig.load(event.getSuggestedConfigurationFile());

        // Register the server->client HUD-overlay channel. Done in preInit so it
        // is ready long before any LivingDamageEvent can fire.
        ModMessages.register();

        LOGGER.info("Lifesteal Effect preInit complete (Forge 1.12.2).");
    }
}
