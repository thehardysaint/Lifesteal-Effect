package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Deque;
import java.util.Iterator;

/**
 * Client HUD overlay for the lifesteal heal visual (Forge 1.12.2).
 *
 * <p>Renders, in the top-right corner of the player's health-bar row, a
 * bouncing heart icon and a "+N" HP popup that rises and fades out. Purely a
 * HUD draw — no potion effect is applied, so no "Regeneration" icon appears in
 * the inventory.</p>
 *
 * <p>1.12.2 predates the layered GUI overlay API, so this draws from
 * {@link RenderGameOverlayEvent.Post} for the {@code ALL} element type, the last
 * pass over the vanilla HUD.</p>
 */
@Mod.EventBusSubscriber(modid = LifestealMod.MOD_ID, value = Side.CLIENT)
public final class LifestealOverlay {

    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");
    /** Heart sprite in icons.png: full red heart at u=52,v=0, 9x9. */
    private static final int HEART_U = 52;
    private static final int HEART_V = 0;
    private static final int HEART_SIZE = 9;
    /** Vertical spacing between stacked "+N" popups. */
    private static final int POPUP_SPACING = 11;

    private LifestealOverlay() {
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        render();
    }

    private static void render() {
        Deque<ClientLifestealVisuals.HealEvent> active = ClientLifestealVisuals.active();

        if (!LifestealConfig.visualOverlayEnabled()) {
            if (!active.isEmpty()) {
                ClientLifestealVisuals.clear();
            }
            return;
        }
        if (active.isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) {
            return;
        }

        // Config durations are in ticks (20 = 1s). Age in wall-clock millis so
        // the popup lasts the same real time at any frame rate or tick rate.
        long now = System.currentTimeMillis();
        long popupDurationMs = LifestealConfig.visualPopupDurationTicks() * 50L;
        long bounceDurationMs = LifestealConfig.visualHeartBounceDurationTicks() * 50L;
        long keepDurationMs = Math.max(popupDurationMs, bounceDurationMs);

        ScaledResolution resolution = new ScaledResolution(mc);
        int rightEdge = resolution.getScaledWidth() / 2 + 91;
        int topY = resolution.getScaledHeight() - 39 - 10; // above first heart row
        int textX = rightEdge + 4;

        int baseColor = LifestealConfig.visualPopupColor();
        double risePixels = LifestealConfig.visualPopupRisePixels();

        ClientLifestealVisuals.HealEvent newest = null;
        int row = 0;
        Iterator<ClientLifestealVisuals.HealEvent> it = active.iterator();
        while (it.hasNext()) {
            ClientLifestealVisuals.HealEvent ev = it.next();
            long age = ev.ageMillis(now);

            if (age > keepDurationMs) {
                it.remove();
                continue;
            }
            newest = ev;

            if (age > popupDurationMs) {
                continue; // popup faded out, but its bounce may still be running
            }

            float progress = popupDurationMs <= 0L ? 1.0F
                    : Math.min(1.0F, Math.max(0.0F, (float) age / popupDurationMs));
            int alpha = (int) (255.0F * (1.0F - progress));
            if (alpha <= 0) {
                continue;
            }
            int drawColor = (alpha << 24) | (baseColor & 0x00FFFFFF);

            int y = (int) (topY - risePixels * progress) - row * POPUP_SPACING;
            mc.fontRenderer.drawStringWithShadow(ev.label, (float) textX, (float) y, drawColor);
            row++;
        }

        if (newest == null || !LifestealConfig.visualHeartBounceEnabled()) {
            return;
        }

        long newestAge = newest.ageMillis(now);
        if (newestAge > bounceDurationMs) {
            return;
        }

        // Bounce: sine arc — quick up, gentle down. Amplitude 3px.
        float bounceProgress = bounceDurationMs <= 0L ? 1.0F
                : (float) newestAge / bounceDurationMs;
        float bounce = (float) Math.sin(bounceProgress * Math.PI) * 3.0F;

        // Heart icon: blit the 9x9 full-heart slice from vanilla icons.png.
        mc.getTextureManager().bindTexture(ICONS);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.ingameGUI.drawTexturedModalRect(textX, (int) (topY - 14 - bounce), HEART_U, HEART_V,
                HEART_SIZE, HEART_SIZE);
    }
}
