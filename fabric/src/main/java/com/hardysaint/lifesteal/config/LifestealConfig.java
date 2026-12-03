package com.hardysaint.lifesteal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hardysaint.lifesteal.LifestealMod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Common configuration for the Lifesteal Effect mod (Fabric port).
 *
 * <p>Forge writes a TOML spec to {@code config/lifesteal-common.toml}. On
 * Fabric we use a plain JSON file at {@code config/lifesteal.json5}. It is
 * loaded at mod-init time and reloaded on server start / datapack reload so
 * server owners can rebalance the effect without a rebuild. Edit the file,
 * then restart the world/server (or run {@code /reload}) to apply changes.</p>
 *
 * <p>Every option carries the same name, default and semantics as the Forge
 * build so config files are trivially portable between the two loaders.</p>
 *
 * <p>All numeric ranges are intentionally generous; the editor is trusted
 * rather than enforcing hard bounds at load time.</p>
 */
public final class LifestealConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE_NAME = "lifesteal.json5";
    private static volatile Data DATA = new Data();

    private LifestealConfig() {
    }

    // --- public load hook ---

    /** (Re)load the config from {@code <game>/config/lifesteal.json5}. */
    public static void load() {
        DATA = read();
    }

    // --- accessors (each resolves the snapshot once) ---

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
        return DATA.visualOverlayEnabled;
    }

    public static int visualPopupColor() {
        return DATA.visualPopupColor;
    }

    public static int visualPopupDurationTicks() {
        return DATA.visualPopupDurationTicks;
    }

    public static double visualPopupRisePixels() {
        return DATA.visualPopupRisePixels;
    }

    public static boolean visualHeartBounceEnabled() {
        return DATA.visualHeartBounceEnabled;
    }

    public static int visualHeartBounceDurationTicks() {
        return DATA.visualHeartBounceDurationTicks;
    }

    public static boolean visualPopupShowDecimal() {
        return DATA.visualPopupShowDecimal;
    }

    public static boolean visualOnlySelf() {
        return DATA.visualOnlySelf;
    }

    // --- config model ---

    /** How the amplifier maps onto the heal amount. */
    public enum HealMode {
        /** Original 1.0.0 behaviour: amplifier 0 -> base, amplifier N -> N (N > 0). */
        FLAT,
        /** Continuous: heal = base + amplifier * perAmplifier. */
        LINEAR
    }

    /**
     * POJO that mirrors the JSON config file. Field names are the config keys.
     */
    public static final class Data {
        // [general]
        public boolean enabled = true;

        // [healing]
        public HealMode healMode = HealMode.FLAT;
        public double healBaseAmount = 0.5;
        public double healPerAmplifier = 1.0;
        public double healPercentageOfDamage = 0.0;
        public double maxHealPerHit = 0.0;
        public int amplifierCap = 255;
        public double minDamageToTrigger = 0.0;

        // [sources]
        public boolean allowProjectile = true;
        public boolean allowIndirect = true;
        public boolean blacklistBosses = false;
        public boolean blacklistPlayers = false;

        // [limits]
        public boolean respectMaxHealth = true;

        // [visual]
        public boolean visualOverlayEnabled = true;
        public int visualPopupColor = 0xFF0000;
        public int visualPopupDurationTicks = 40;
        public double visualPopupRisePixels = 16.0;
        public boolean visualHeartBounceEnabled = true;
        public int visualHeartBounceDurationTicks = 10;
        public boolean visualPopupShowDecimal = false;
        public boolean visualOnlySelf = true;
    }

    // --- IO ---

    /**
     * Read {@code <game>/config/lifesteal.json5}, writing the default file on
     * first launch. A corrupt file is logged and replaced with defaults
     * rather than crashing the server.
     */
    private static Data read() {
        Path path = configPath();
        if (!Files.isRegularFile(path)) {
            Data defaults = new Data();
            write(path, defaults);
            return defaults;
        }
        try {
            String json = Files.readString(path);
            // The file uses a .json5 extension so JSON5 comments are allowed;
            // strip simple // line comments before parsing as strict JSON.
            Data loaded = GSON.fromJson(stripLineComments(json), Data.class);
            if (loaded == null) {
                return new Data();
            }
            return loaded;
        } catch (Exception e) {
            LifestealMod.LOGGER.error("Failed to read lifesteal config at {}; using defaults.", path, e);
            Data defaults = new Data();
            write(path, defaults);
            return defaults;
        }
    }

    private static void write(Path path, Data data) {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, header() + GSON.toJson(data));
        } catch (IOException e) {
            LifestealMod.LOGGER.error("Failed to write lifesteal config at {}.", path, e);
        }
    }

    private static Path configPath() {
        // On both client and dedicated server, the config dir is the
        // current working directory's "config" subfolder. Fabric runs the
        // game with the cwd set to the game root, so this is reliable.
        return Paths.get("config", CONFIG_FILE_NAME);
    }

    private static String header() {
        return "// Lifesteal Effect configuration (Fabric). Restart the world/server or run /reload after editing.\n"
                + "// All values are read server-side. Defaults mirror the Forge build.\n\n";
    }

    /**
     * Strip {@code // ...} comments that are not inside a string literal.
     *
     * <p>Single O(n) pass over the file: the previous implementation split the
     * file into lines and rebuilt it with {@code reduce}, which copied the whole
     * document once per line on every load.</p>
     */
    private static String stripLineComments(String json) {
        StringBuilder out = new StringBuilder(json.length());
        boolean inString = false;
        boolean escape = false;
        boolean inComment = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inComment) {
                if (c == '\n') {
                    inComment = false;
                    out.append(c);
                }
                continue;
            }
            if (escape) {
                escape = false;
                out.append(c);
                continue;
            }
            if (c == '\\') {
                escape = true;
                out.append(c);
                continue;
            }
            if (c == '"') {
                inString = !inString;
                out.append(c);
                continue;
            }
            if (!inString && c == '/' && i + 1 < json.length() && json.charAt(i + 1) == '/') {
                inComment = true;
                i++;
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }
}
