package com.hardysaint.lifesteal.network;

/**
 * Server -> client notification that a lifesteal heal just happened to this
 * player. Carries the heal amount (in HP) so the HUD overlay can show a
 * bouncing heart and a "+N" popup. No gameplay state changes here — the
 * actual heal already happened server-side before this packet was sent.
 *
 * <p>Encoding and decoding live in {@link ModMessages}, next to the channel
 * registration.</p>
 */
public record LifestealHealPacket(float healAmount) {
}
