package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.client.ClientLifestealVisuals;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * Client-side receiver for {@link LifestealHealMessage}.
 *
 * <p>Registered with {@code Side.CLIENT} on the channel, so a dedicated server
 * never instantiates it and never loads the client classes it references.</p>
 */
public final class HealMessageHandler implements IMessageHandler<LifestealHealMessage, IMessage> {

    @Override
    public IMessage onMessage(LifestealHealMessage message, MessageContext ctx) {
        final float healAmount = message.healAmount;
        // Hop onto the client thread; the netty handler thread must not touch
        // render/game state.
        Minecraft.getMinecraft().addScheduledTask(() -> ClientLifestealVisuals.onLifestealHeal(healAmount));
        return null;
    }
}
