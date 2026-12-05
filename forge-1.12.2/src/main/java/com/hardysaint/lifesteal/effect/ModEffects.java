package com.hardysaint.lifesteal.effect;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;

/**
 * Registers the Lifesteal Effect's custom potion.
 *
 * <p>On 1.12.2 mods register status effects from
 * {@link RegistryEvent.Register} for {@link Potion}, giving the instance a
 * registry name ({@code lifesteal:lifesteal}) before it is added.</p>
 */
@Mod.EventBusSubscriber(modid = LifestealMod.MOD_ID)
public final class ModEffects {
    /** The single Lifesteal potion instance. */
    public static final Potion LIFESTEAL = new LifestealEffect();

    private ModEffects() {
    }

    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<Potion> event) {
        IForgeRegistry<Potion> registry = event.getRegistry();
        registry.register(LIFESTEAL.setRegistryName(LifestealMod.MOD_ID, "lifesteal"));
    }
}
