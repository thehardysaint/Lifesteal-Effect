package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.client.ClientLifestealVisuals;

/**
 * Client-only bridge to the lifesteal HUD visuals.
 *
 * <p>This class is referenced from
 * {@link ModMessages#onHealReceived(float)}, which itself only runs on the
 * client (the receiver is registered via {@code ClientPlayNetworking}).
 * Keeping the client-class reference isolated here means the dedicated server
 * never transitively loads {@link ClientLifestealVisuals} (which references
 * {@code Minecraft} and other client-only classes).</p>
 */
final class ClientProxy {
    private ClientProxy() {
    }

    static void onLifestealHeal(float healAmount) {
        ClientLifestealVisuals.onLifestealHeal(healAmount);
    }
}
