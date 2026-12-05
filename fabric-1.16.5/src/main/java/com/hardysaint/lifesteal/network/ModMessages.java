package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Network channel for the Lifesteal Effect mod (Fabric 1.16.5).
 *
 * <p>The lifesteal heal runs on the logical server, but the HUD overlay is a
 * client-side render. When the server decides a heal happened it sends a
 * one-float payload to the attacker's client (and, with {@code onlySelf =
 * false}, to nearby players too) so the overlay can fire.</p>
 *
 * <p>The client-side receiver is registered in {@code LifestealClient}; this
 * class references no client classes, so it is safe on a dedicated server.</p>
 */
public final class ModMessages {
    /** Channel id: {@code lifesteal:heal}. */
    public static final ResourceLocation HEAL_PACKET_ID =
            new ResourceLocation(LifestealMod.MOD_ID, "heal");

    /** How far (in blocks) other players see a lifesteal popup when {@code onlySelf} is false. */
    private static final double BROADCAST_RADIUS = 32.0;

    private ModMessages() {
    }

    /** Called on the client thread when a heal notification arrives. */
    public static void onHealReceived(float healAmount) {
        // Dispatched through a client-only proxy so this class never references a
        // client class directly (would crash a dedicated server).
        ClientProxy.onLifestealHeal(healAmount);
    }

    /**
     * Notifies the clients that should show a lifesteal heal.
     *
     * <p>With {@code onlySelf} (default) the packet goes to the attacker only.
     * With it disabled the attacker plus any player within
     * {@value #BROADCAST_RADIUS} blocks in the same dimension receives it.</p>
     */
    public static void sendHealTo(ServerPlayer attacker, float healAmount) {
        MinecraftServer server = attacker.server;
        if (LifestealConfig.visualOnlySelf() || server == null) {
            send(attacker, healAmount);
            return;
        }

        double radiusSq = BROADCAST_RADIUS * BROADCAST_RADIUS;
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (viewer != attacker
                    && (viewer.level != attacker.level || viewer.distanceToSqr(attacker) > radiusSq)) {
                continue;
            }
            send(viewer, healAmount);
        }
    }

    /** Writes one heal payload to a single player's client. */
    private static void send(ServerPlayer player, float healAmount) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeFloat(healAmount);
        ServerPlayNetworking.send(player, HEAL_PACKET_ID, buf);
    }
}
