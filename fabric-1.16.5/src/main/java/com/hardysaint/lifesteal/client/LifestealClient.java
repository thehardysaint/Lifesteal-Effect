package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.network.ModMessages;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

/**
 * Client entrypoint for the Lifesteal Effect mod (Fabric 1.16.5).
 *
 * <p>Registers the {@code lifesteal:heal} receiver and the HUD overlay. Only
 * loaded when the client entrypoint runs, so a dedicated server never touches
 * it.</p>
 */
public final class LifestealClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ModMessages.HEAL_PACKET_ID,
                (client, handler, buf, responseSender) -> {
                    float healAmount = buf.readFloat();
                    client.execute(() -> ModMessages.onHealReceived(healAmount));
                });

        HudRenderCallback.EVENT.register(LifestealOverlay::render);
    }
}
