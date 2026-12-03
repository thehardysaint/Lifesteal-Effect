package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.LifestealMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Network channel for the Lifesteal Effect mod (Fabric).
 *
 * <p>The lifesteal heal runs on the logical server, but the HUD overlay
 * (bouncing heart + "+N" popup) is a client-side render. When the server
 * decides a lifesteal heal happened, it sends a one-float payload to the
 * attacking player's client so the overlay can fire. No potion effects are
 * involved — the visual is purely a HUD draw.</p>
 *
 * <p>On Fabric API 0.92.x for 1.20.1, networking uses the classic
 * {@code Identifier + PacketByteBuf} API. The receiver is registered on the
 * client only (via {@code ClientPlayNetworking.registerGlobalReceiver}); the
 * server never registers a receiver because this packet is strictly
 * server->client.</p>
 */
public final class ModMessages {
    /** Channel id: {@code lifesteal:heal}. */
    public static final ResourceLocation HEAL_PACKET_ID =
            new ResourceLocation(LifestealMod.MOD_ID, "heal");

    private ModMessages() {
    }

    /**
     * Register the receiver. This MUST be called from the client entrypoint
     * (not the common entrypoint), because {@link ClientPlayNetworking} is a
     * client-only class. The server side has no receiver — this packet is
     * strictly server->client.
     */
    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(HEAL_PACKET_ID,
                (client, handler, buf, responseSender) -> {
                    float healAmount = buf.readFloat();
                    client.execute(() -> onHealReceived(healAmount));
                });
    }

    /** Called on the client thread when a heal notification arrives. */
    private static void onHealReceived(float healAmount) {
        // Dispatched through a client-only proxy so this class never
        // references a client class directly (would crash a dedicated server).
        ClientProxy.onLifestealHeal(healAmount);
    }

    /**
     * Convenience: send a lifesteal-heal notification to the given player's
     * client. Called server-side from the damage mixin.
     */
    public static void sendHealTo(ServerPlayer player, float healAmount) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeFloat(healAmount);
        ServerPlayNetworking.send(player, HEAL_PACKET_ID, buf);
    }

    /** No-op kept for symmetry with the Forge build; registration is client-side. */
    public static void register() {
        // Intentionally empty. The common entrypoint calls this for clarity;
        // the actual receiver is registered client-side (registerClientReceiver).
    }
}
