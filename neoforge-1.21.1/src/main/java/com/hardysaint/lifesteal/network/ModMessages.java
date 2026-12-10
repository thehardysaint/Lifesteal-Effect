package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.config.LifestealConfig;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Network channel for the Lifesteal Effect mod (NeoForge).
 *
 * <p>NeoForge 1.20.5+ replaced the old {@code SimpleChannel} with typed
 * payloads registered through {@link RegisterPayloadHandlersEvent}. The heal
 * notification is server-to-client only.</p>
 */
public final class ModMessages {
    /** How far (in blocks) other players see a lifesteal popup when {@code onlySelf} is false. */
    private static final double BROADCAST_RADIUS = 32.0;

    /** Protocol version, kept in step with the other loaders. */
    private static final String PROTOCOL_VERSION = "1";

    private ModMessages() {
    }

    /** Registers the payload type. Called from the mod constructor. */
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar(PROTOCOL_VERSION).playToClient(
                LifestealHealPayload.TYPE,
                LifestealHealPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientProxy.onLifestealHeal(payload.healAmount())));
    }

    /**
     * Notifies the clients that should show a lifesteal heal.
     *
     * <p>With {@code onlySelf} (default) the payload goes to the attacker only.
     * With it disabled the attacker plus any player within {@value #BROADCAST_RADIUS}
     * blocks in the same dimension receives it, so their own HUD shows the popup.</p>
     */
    public static void sendHealTo(ServerPlayer attacker, float healAmount) {
        // The payload is an immutable record, so one instance can be encoded for
        // every recipient instead of allocating one per viewer.
        LifestealHealPayload payload = new LifestealHealPayload(healAmount);
        if (LifestealConfig.visualOnlySelf() || attacker.server == null) {
            PacketDistributor.sendToPlayer(attacker, payload);
            return;
        }

        double radiusSq = BROADCAST_RADIUS * BROADCAST_RADIUS;
        for (ServerPlayer viewer : attacker.server.getPlayerList().getPlayers()) {
            if (viewer != attacker
                    && (viewer.level() != attacker.level() || viewer.distanceToSqr(attacker) > radiusSq)) {
                continue;
            }
            PacketDistributor.sendToPlayer(viewer, payload);
        }
    }
}
