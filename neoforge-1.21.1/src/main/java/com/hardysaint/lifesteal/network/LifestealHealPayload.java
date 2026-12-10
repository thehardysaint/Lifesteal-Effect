package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server -> client notification that a lifesteal heal just happened to this
 * player, carrying the heal amount in HP so the HUD overlay can show a bouncing
 * heart and a "+N" popup. No gameplay state changes here — the actual heal
 * already happened server-side before this payload was sent.
 */
public record LifestealHealPayload(float healAmount) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<LifestealHealPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(LifestealMod.MOD_ID, "heal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LifestealHealPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeFloat(payload.healAmount()),
                    buf -> new LifestealHealPayload(buf.readFloat()));

    @Override
    public CustomPacketPayload.Type<LifestealHealPayload> type() {
        return TYPE;
    }
}
