package com.hardysaint.lifesteal.client;

import com.hardysaint.lifesteal.config.LifestealConfig;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * Client-side state for the lifesteal HUD overlay (Fabric 1.16.5).
 *
 * <p>Receives heal notifications from the server and exposes the currently
 * active "popup" + "heart bounce" so {@link LifestealOverlay} can render them.
 * All access is on the client render thread; the queue is small and short-lived.
 * The display label is a pre-formatted String because Java 8 / 1.16.5 use the
 * raw-string font API.</p>
 */
public final class ClientLifestealVisuals {

    /** A single heal popup event. */
    public static final class HealEvent {
        public final float healAmount;
        /** Wall-clock millis when this event was created. */
        public final long startMillis;
        /** Pre-formatted "+N" label, built once so the render loop allocates nothing. */
        public final String label;

        HealEvent(float healAmount, long startMillis, String label) {
            this.healAmount = healAmount;
            this.startMillis = startMillis;
            this.label = label;
        }

        /** Milliseconds since this event was created. */
        public long ageMillis(long now) {
            return now - startMillis;
        }
    }

    private static final Deque<HealEvent> ACTIVE = new ArrayDeque<HealEvent>();
    private static final int MAX_EVENTS = 4;

    private ClientLifestealVisuals() {
    }

    /** Called from the packet handler on the client thread. */
    public static void onLifestealHeal(float healAmount) {
        ACTIVE.addLast(new HealEvent(healAmount, System.currentTimeMillis(), formatHeal(healAmount)));
        while (ACTIVE.size() > MAX_EVENTS) {
            ACTIVE.removeFirst();
        }
    }

    /** Deque of currently-active heal events (oldest first). */
    public static Deque<HealEvent> active() {
        return ACTIVE;
    }

    /** Removes all active popups (used when toggling the overlay off). */
    public static void clear() {
        ACTIVE.clear();
    }

    /** Formats the heal for display; the decimal choice applies on the next hit. */
    private static String formatHeal(float hp) {
        if (LifestealConfig.visualPopupShowDecimal()) {
            return "+" + String.format(Locale.ROOT, "%.1f", hp);
        }
        return "+" + Math.round(hp);
    }
}
