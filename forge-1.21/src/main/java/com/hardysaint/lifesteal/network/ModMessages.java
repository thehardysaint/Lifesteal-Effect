package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/**
 * Network channel for the Lifesteal Effect mod.
 *
 * <p>The lifesteal heal runs on the logical server, but the HUD overlay
 * (bouncing heart + "+N" popup) is a client-side render. When the server
 * decides a lifesteal heal happened, it sends a {@link LifestealHealPacket}
 * to the attacking player's client (and, with {@code onlySelf = false}, to
 * nearby players too) so the overlay can fire. No potion effects are involved
 * — the visual is purely a HUD draw.</p>
 *
 * <p>Forge 1.20.5+ replaced the old {@code NetworkRegistry.newSimpleChannel}
 * factory with the {@link ChannelBuilder} API, and the handler context type is
 * {@link CustomPayloadEvent.Context}.</p>
 */
public final class ModMessages {
    private static final int PROTOCOL_VERSION = 1;

    /** How far (in blocks) other players see a lifesteal popup when {@code onlySelf} is false. */
    private static final double BROADCAST_RADIUS = 32.0;

    /** Built once from the mod constructor, before any damage event can fire. */
    private static SimpleChannel channel;

    private ModMessages() {
    }

    public static void register() {
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(LifestealMod.MOD_ID, "main"))
                .networkProtocolVersion(PROTOCOL_VERSION)
                .simpleChannel();

        channel.messageBuilder(LifestealHealPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> buf.writeFloat(msg.healAmount()))
                .decoder(buf -> new LifestealHealPacket(buf.readFloat()))
                .consumerMainThread(ModMessages::handle)
                .add();
    }

    /**
     * Runs on the client main thread. This packet is only ever sent to clients,
     * so the client bridge is never loaded on a dedicated server.
     */
    private static void handle(LifestealHealPacket msg, CustomPayloadEvent.Context context) {
        ClientProxy.onLifestealHeal(msg.healAmount());
    }

    /**
     * Notifies the clients that should show a lifesteal heal.
     *
     * <p>With {@code onlySelf} (default) the packet goes to the attacker only.
     * With it disabled the attacker plus any player within {@value #BROADCAST_RADIUS}
     * blocks in the same dimension receives it, so their own HUD shows the popup.</p>
     */
    public static void sendHealTo(ServerPlayer attacker, float healAmount) {
        // The packet is an immutable record, so one instance can be encoded for
        // every recipient instead of allocating one per viewer.
        LifestealHealPacket packet = new LifestealHealPacket(healAmount);
        if (LifestealConfig.visualOnlySelf() || attacker.server == null) {
            channel.send(packet, PacketDistributor.PLAYER.with(attacker));
            return;
        }

        double radiusSq = BROADCAST_RADIUS * BROADCAST_RADIUS;
        for (ServerPlayer viewer : attacker.server.getPlayerList().getPlayers()) {
            if (viewer != attacker
                    && (viewer.level() != attacker.level() || viewer.distanceToSqr(attacker) > radiusSq)) {
                continue;
            }
            channel.send(packet, PacketDistributor.PLAYER.with(viewer));
        }
    }
}
