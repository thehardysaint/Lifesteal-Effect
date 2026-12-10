package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server -> client notification that a lifesteal heal just happened to this
 * player, carrying the heal amount in HP.
 *
 * <p>Minecraft 1.20.5+ replaced the old {@code Identifier + PacketByteBuf}
 * networking with typed payloads, so this record is registered as a
 * {@link CustomPacketPayload} with a {@link StreamCodec}.</p>
 */
public record LifestealHealPayload(float healAmount) implements CustomPacketPayload {

    /** Channel id: {@code lifesteal:heal}. */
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
