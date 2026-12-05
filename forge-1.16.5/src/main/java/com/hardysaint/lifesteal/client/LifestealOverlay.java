package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Deque;
import java.util.Iterator;

/**
 * Client HUD overlay for the lifesteal heal visual.
 *
 * <p>Renders, in the top-right corner of the player's health-bar row:</p>
 * <ul>
 *   <li>a bouncing heart icon (the same wobble feel natural hunger-regen gives), and</li>
 *   <li>a "+N" HP popup that rises a few pixels and fades out over its lifetime.</li>
 * </ul>
 *
 * <p>This is purely a HUD draw — no potion effect is applied, so the player's
 * inventory never shows a "Regeneration" icon. The actual heal already happened
 * server-side; this just makes it feel good to land.</p>
 *
 * <p>1.16.5 predates the 1.20 layered GUI overlay API, so this is drawn from
 * {@link RenderGameOverlayEvent.Post} for the {@code ALL} element type, which
 * is the last render pass over the vanilla HUD.</p>
 */
@Mod.EventBusSubscriber(modid = LifestealMod.MOD_ID, value = Dist.CLIENT)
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
        render(event.getMatrixStack());
    }

    private static void render(MatrixStack matrix) {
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

        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null) {
            return;
        }

        // Config durations are in ticks (20 = 1s). Age in wall-clock millis so
        // the popup lasts the same real time at any frame rate or tick rate.
        long now = System.currentTimeMillis();
        long popupDurationMs = LifestealConfig.visualPopupDurationTicks() * 50L;
        long bounceDurationMs = LifestealConfig.visualHeartBounceDurationTicks() * 50L;
        // Keep an event around until both of its animations are done, otherwise a
        // bounce configured longer than the popup would be cut short.
        long keepDurationMs = Math.max(popupDurationMs, bounceDurationMs);

        // The vanilla health bar sits above the hotbar. Its right edge is at
        // screenWidth/2 + 91 (the hotbar right edge). We place our overlay just
        // above the topmost heart row, on the right end — the "top-right corner
        // of the health indicator".
        int rightEdge = mc.getWindow().getGuiScaledWidth() / 2 + 91;
        int topY = mc.getWindow().getGuiScaledHeight() - 39 - 10; // above first heart row
        int textX = rightEdge + 4;

        int baseColor = LifestealConfig.visualPopupColor();
        double risePixels = LifestealConfig.visualPopupRisePixels();

        // Single pass: evict finished events, draw the live popups, and remember
        // the newest one (added last) for the heart bounce.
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
                    : MathHelper.clamp((float) age / popupDurationMs, 0.0F, 1.0F);
            int alpha = (int) (255.0F * (1.0F - progress));
            if (alpha <= 0) {
                continue;
            }
            int drawColor = (alpha << 24) | (baseColor & 0x00FFFFFF);

            int y = (int) (topY - risePixels * progress) - row * POPUP_SPACING;
            mc.font.drawShadow(matrix, ev.label, (float) textX, (float) y, drawColor);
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
        mc.getTextureManager().bind(ICONS);
        AbstractGui.blit(matrix, textX, (int) (topY - 14 - bounce), 0,
                (float) HEART_U, (float) HEART_V, HEART_SIZE, HEART_SIZE, 256, 256);
    }
}
