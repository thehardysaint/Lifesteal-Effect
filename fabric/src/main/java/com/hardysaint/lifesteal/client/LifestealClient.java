package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.network.ModMessages;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

/**
 * Client entrypoint for the Lifesteal Effect mod (Fabric).
 *
 * <p>Registered as the {@code client} entrypoint in {@code fabric.mod.json}.
 * Responsibilities:</p>
 * <ol>
 *   <li>Register the {@code lifesteal:heal} packet receiver (client side).</li>
 *   <li>Register the HUD overlay that draws the bouncing heart + "+N" popup.</li>
 * </ol>
 *
 * <p>Both are client-only; this class must not be class-loaded on a dedicated
 * server, which is guaranteed by Fabric only invoking the {@code client}
 * entrypoint when the client environment is present.</p>
 */
public final class LifestealClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Register the receiver for the server->client heal packet.
        ModMessages.registerClientReceiver();

        // Register the HUD overlay. HudRenderCallback fires every frame
        // after the vanilla HUD is drawn.
        HudRenderCallback.EVENT.register(LifestealOverlay::render);
    }
}
