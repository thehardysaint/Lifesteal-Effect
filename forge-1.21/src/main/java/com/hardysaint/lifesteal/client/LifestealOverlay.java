package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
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
 * <p>Minecraft 1.20.5+ draws the HUD through {@code LayeredDraw}, so Forge 1.21
 * exposes {@link AddGuiOverlayLayersEvent} instead of the old
 * {@code RegisterGuiOverlaysEvent}. The layer is added last, which puts it above
 * the vanilla health row.</p>
 */
@Mod.EventBusSubscriber(value = net.minecraftforge.api.distmarker.Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LifestealOverlay {

    /** Full red heart sprite in the vanilla GUI atlas. */
    private static final ResourceLocation HEART_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final int HEART_SIZE = 9;
    /** Vertical spacing between stacked "+N" popups. */
    private static final int POPUP_SPACING = 11;

    private LifestealOverlay() {
    }

    @SubscribeEvent
    public static void registerLayer(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(
                ResourceLocation.fromNamespaceAndPath(LifestealMod.MOD_ID, "lifesteal_heal"),
                (graphics, deltaTracker) -> render(graphics));
    }

    private static void render(GuiGraphics graphics) {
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
        LocalPlayer player = mc.player;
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
                    : Mth.clamp((float) age / popupDurationMs, 0.0F, 1.0F);
            int alpha = (int) (255.0F * (1.0F - progress));
            if (alpha <= 0) {
                continue;
            }
            int drawColor = (alpha << 24) | (baseColor & 0x00FFFFFF);

            int y = (int) (topY - risePixels * progress) - row * POPUP_SPACING;
            graphics.drawString(mc.font, ev.label, textX, y, drawColor, true);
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

        // Heart icon: the vanilla 9x9 full heart sprite.
        graphics.blitSprite(HEART_SPRITE, textX, (int) (topY - 14 - bounce), HEART_SIZE, HEART_SIZE);
    }
}
