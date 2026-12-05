package com.hardysaint.lifesteal.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/**
 * Server -> client notification that a lifesteal heal just happened to this
 * player. Carries the heal amount (in HP) so the HUD overlay can show a
 * bouncing heart and a "+N" popup. No gameplay state changes here — the actual
 * heal already happened server-side before this message was sent.
 */
public final class LifestealHealMessage implements IMessage {

    public float healAmount;

    /** Required by the 1.12.2 network registry. */
    public LifestealHealMessage() {
    }

    public LifestealHealMessage(float healAmount) {
        this.healAmount = healAmount;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        healAmount = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(healAmount);
    }
}
