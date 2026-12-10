package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.network.LifestealHealPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

/**
 * Client entrypoint for the Fabric build.
 *
 * <p>Two things happen here: the HUD overlay is registered with
 * {@link HudRenderCallback}, and the {@link LifestealHealPayload} receiver is
 * registered so a server-side heal can fire the bouncing heart and the "+N"
 * popup. Registering the receiver here (and not in the common entrypoint)
 * keeps client-only networking classes off a dedicated server.</p>
 */
public final class LifestealClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(LifestealHealPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientLifestealVisuals.onLifestealHeal(payload.healAmount())));

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> LifestealOverlay.render(graphics));
    }
}
