package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.client.ClientLifestealVisuals;

/**
 * Client-only bridge to the lifesteal HUD visuals, so no server-loaded class
 * ever references {@link ClientLifestealVisuals} (which touches {@code Minecraft}).
 */
final class ClientProxy {
    private ClientProxy() {
    }

    static void onLifestealHeal(float healAmount) {
        ClientLifestealVisuals.onLifestealHeal(healAmount);
    }
}
