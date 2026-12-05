package com.hardysaint.lifesteal.config;

import com.hardysaint.lifesteal.LifestealMod;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * Common configuration for the Lifesteal Effect mod (Forge 1.12.2).
 *
 * <p>1.12.2 uses the classic {@code Configuration} API and writes
 * {@code config/lifesteal.cfg}. The option names, categories, defaults and
 * ranges are the same as the modern TOML builds — the categories here
 * ({@code general}, {@code healing}, {@code sources}, {@code limits},
 * {@code visual}) mirror the TOML tables one-to-one, so a server owner's mental
 * model and every documented value carry over unchanged.</p>
 *
 * <p>Values are read once during preInit (1.12.2 has no live config spec), so
 * editing the file takes effect on the next game/server start.</p>
 */
public final class LifestealConfig {
    private static Data DATA = new Data();

    private LifestealConfig() {
    }

    /** Read (or create) {@code config/lifesteal.cfg}. Called from preInit. */
    public static void load(File file) {
        Configuration config = new Configuration(file);
        try {
            config.load();
            Data data = new Data();

            data.enabled = config.getBoolean("enabled", "general", true,
                    "Master toggle. When false the effect is registered but heals nothing.");

            String mode = config.getString("healMode", "healing", "FLAT",
                    "How amplifier maps to heal amount. FLAT = amplifier 0 heals healBaseAmount, amplifier N heals N. "
                            + "LINEAR = healBaseAmount + amplifier * healPerAmplifier.",
                    new String[]{"FLAT", "LINEAR"});
            data.healMode = "LINEAR".equalsIgnoreCase(mode) ? HealMode.LINEAR : HealMode.FLAT;

            data.healBaseAmount = config.getFloat("healBaseAmount", "healing", 0.5F, 0.0F, Float.MAX_VALUE,
                    "Base heal in HP (1 HP = half a heart). FLAT: the heal at amplifier 0. LINEAR: added to every level.");
            data.healPerAmplifier = config.getFloat("healPerAmplifier", "healing", 1.0F, 0.0F, Float.MAX_VALUE,
                    "LINEAR mode only: extra heal added per amplifier level.");
            data.healPercentageOfDamage = config.getFloat("healPercentageOfDamage", "healing", 0.0F, 0.0F, 1.0F,
                    "Optional bonus heal equal to this fraction of the damage dealt. 0.0 disables it.");
            data.maxHealPerHit = config.getFloat("maxHealPerHit", "healing", 0.0F, 0.0F, Float.MAX_VALUE,
                    "Hard cap on heal per single hit, in HP. 0.0 = uncapped.");
            data.amplifierCap = config.getInt("amplifierCap", "healing", 255, 0, 255,
                    "Clamps the effect amplifier before computing the heal.");
            data.minDamageToTrigger = config.getFloat("minDamageToTrigger", "healing", 0.0F, 0.0F, Float.MAX_VALUE,
                    "Damage below this threshold (in HP) does not trigger lifesteal. 0.0 = always trigger.");

            data.allowProjectile = config.getBoolean("allowProjectile", "sources", true,
                    "If false, only melee attacks trigger lifesteal (arrows, tridents, thrown items and fireballs are ignored).");
            data.allowIndirect = config.getBoolean("allowIndirect", "sources", true,
                    "If false, indirect damage that is not a projectile (thorns, TNT, fire spread) is ignored.");
            data.blacklistBosses = config.getBoolean("blacklistBosses", "sources", false,
                    "If true, damaging vanilla bosses (Ender Dragon, Wither, Elder Guardian) does not lifesteal.");
            data.blacklistPlayers = config.getBoolean("blacklistPlayers", "sources", false,
                    "If true, damaging other players does not lifesteal (PvP).");

            data.respectMaxHealth = config.getBoolean("respectMaxHealth", "limits", true,
                    "If true, the final heal is clamped to the attacker's missing health (no overheal).");

            data.overlayEnabled = config.getBoolean("overlayEnabled", "visual", true,
                    "Master toggle for the lifesteal HUD overlay: bouncing heart + '+N' popup. "
                            + "Purely visual — NO potion effect is applied, so no 'Regeneration' icon appears in the inventory.");
            data.popupColor = config.getInt("popupColor", "visual", 0xFF0000, 0x000000, 0xFFFFFF,
                    "Color of the '+N' popup text as 0xRRGGBB (0xFF0000 = red).");
            data.popupDurationTicks = config.getInt("popupDurationTicks", "visual", 40, 10, 200,
                    "How long the '+N' popup stays visible, in ticks (20 ticks = 1 second).");
            data.popupRisePixels = config.getFloat("popupRisePixels", "visual", 16.0F, 0.0F, 64.0F,
                    "How many pixels the '+N' popup rises (and fades) over its lifetime.");
            data.heartBounceEnabled = config.getBoolean("heartBounceEnabled", "visual", true,
                    "When true, the player's health-bar hearts do a brief bounce on a lifesteal heal. Purely cosmetic.");
            data.heartBounceDurationTicks = config.getInt("heartBounceDurationTicks", "visual", 10, 2, 60,
                    "How long the heart-bounce lasts, in ticks. Default 10 (0.5s).");
            data.popupShowDecimal = config.getBoolean("popupShowDecimal", "visual", false,
                    "If true, the popup shows the exact heal as a decimal (e.g. '+0.5') instead of rounding.");
            data.onlySelf = config.getBoolean("onlySelf", "visual", true,
                    "If true, the overlay only shows for the player who landed the hit. If false, players within "
                            + "32 blocks in the same dimension also see it on their own HUD.");

            DATA = data;
        } catch (Exception e) {
            LifestealMod.LOGGER.error("Failed to read lifesteal config; using defaults.", e);
            DATA = new Data();
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    // --- accessors ---

    public static boolean enabled() {
        return DATA.enabled;
    }

    public static HealMode healMode() {
        return DATA.healMode;
    }

    public static double healBaseAmount() {
        return DATA.healBaseAmount;
    }

    public static double healPerAmplifier() {
        return DATA.healPerAmplifier;
    }

    public static double healPercentageOfDamage() {
        return DATA.healPercentageOfDamage;
    }

    public static double maxHealPerHit() {
        return DATA.maxHealPerHit;
    }

    public static int amplifierCap() {
        return DATA.amplifierCap;
    }

    public static double minDamageToTrigger() {
        return DATA.minDamageToTrigger;
    }

    public static boolean allowProjectile() {
        return DATA.allowProjectile;
    }

    public static boolean allowIndirect() {
        return DATA.allowIndirect;
    }

    public static boolean blacklistBosses() {
        return DATA.blacklistBosses;
    }

    public static boolean blacklistPlayers() {
        return DATA.blacklistPlayers;
    }

    public static boolean respectMaxHealth() {
        return DATA.respectMaxHealth;
    }

    public static boolean visualOverlayEnabled() {
        return DATA.overlayEnabled;
    }

    public static int visualPopupColor() {
        return DATA.popupColor;
    }

    public static int visualPopupDurationTicks() {
        return DATA.popupDurationTicks;
    }

    public static double visualPopupRisePixels() {
        return DATA.popupRisePixels;
    }

    public static boolean visualHeartBounceEnabled() {
        return DATA.heartBounceEnabled;
    }

    public static int visualHeartBounceDurationTicks() {
        return DATA.heartBounceDurationTicks;
    }

    public static boolean visualPopupShowDecimal() {
        return DATA.popupShowDecimal;
    }

    public static boolean visualOnlySelf() {
        return DATA.onlySelf;
    }

    /** How the amplifier maps onto the heal amount. */
    public enum HealMode {
        /** Original 1.0.0 behaviour: amplifier 0 -> base, amplifier N -> N (N &gt; 0). */
        FLAT,
        /** Continuous: heal = base + amplifier * perAmplifier. */
        LINEAR
    }

    /** Snapshot of every config value, read once at preInit. */
    private static final class Data {
        boolean enabled = true;
        HealMode healMode = HealMode.FLAT;
        double healBaseAmount = 0.5;
        double healPerAmplifier = 1.0;
        double healPercentageOfDamage = 0.0;
        double maxHealPerHit = 0.0;
        int amplifierCap = 255;
        double minDamageToTrigger = 0.0;
        boolean allowProjectile = true;
        boolean allowIndirect = true;
        boolean blacklistBosses = false;
        boolean blacklistPlayers = false;
        boolean respectMaxHealth = true;
        boolean overlayEnabled = true;
        int popupColor = 0xFF0000;
        int popupDurationTicks = 40;
        double popupRisePixels = 16.0;
        boolean heartBounceEnabled = true;
        int heartBounceDurationTicks = 10;
        boolean popupShowDecimal = false;
        boolean onlySelf = true;
    }
}
