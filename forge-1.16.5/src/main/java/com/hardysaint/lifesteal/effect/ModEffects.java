package com.hardysaint.lifesteal.effect;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraft.potion.Effect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Registers the Lifesteal Effect's custom status effect.
 *
 * <p>On 1.16.5 effects live in {@link ForgeRegistries#POTIONS} and the class is
 * {@link Effect}.</p>
 */
public final class ModEffects {
    public static final DeferredRegister<Effect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.POTIONS, LifestealMod.MOD_ID);

    public static final RegistryObject<Effect> LIFESTEAL =
            EFFECTS.register("lifesteal", LifestealEffect::new);

    private ModEffects() {
    }

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
