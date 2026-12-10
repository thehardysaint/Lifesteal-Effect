package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.config.LifestealConfig;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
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
 * <p>The payload type is registered on both sides (it must be known to the
 * client to decode it); the receiver is registered client-side only, in
 * {@code LifestealClient}.</p>
 */
public final class ModMessages {
    /** How far (in blocks) other players see a lifesteal popup when {@code onlySelf} is false. */
    private static final double BROADCAST_RADIUS = 32.0;

    private ModMessages() {
    }

    /** Registers the payload type. Called from the common entrypoint. */
    public static void register() {
        PayloadTypeRegistry.playS2C().register(LifestealHealPayload.TYPE, LifestealHealPayload.STREAM_CODEC);
    }

    /**
     * Notifies the clients that should show a lifesteal heal.
     *
     * <p>With {@code onlySelf} (default) the payload goes to the attacker only.
     * With it disabled the attacker plus any player within {@value #BROADCAST_RADIUS}
     * blocks in the same dimension receives it, so their own HUD shows the popup.</p>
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
                    && (viewer.level() != attacker.level() || viewer.distanceToSqr(attacker) > radiusSq)) {
                continue;
            }
            send(viewer, healAmount);
        }
    }

    /** Writes one heal payload to a single player's client. */
    private static void send(ServerPlayer player, float healAmount) {
        ServerPlayNetworking.send(player, new LifestealHealPayload(healAmount));
    }
}
