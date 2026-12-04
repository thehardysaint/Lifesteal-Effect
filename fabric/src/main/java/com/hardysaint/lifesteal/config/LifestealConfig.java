package com.hardysaint.lifesteal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hardysaint.lifesteal.LifestealMod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Common configuration for the Lifesteal Effect mod (Fabric port).
 *
 * <p>Forge and NeoForge write a TOML spec to {@code config/lifesteal-common.toml}.
 * On Fabric we use a plain JSON file at {@code config/lifesteal.json5}. It is
 * loaded at mod-init time and reloaded on server start / datapack reload so
 * server owners can rebalance the effect without a rebuild. Edit the file,
 * then restart the world/server (or run {@code /reload}) to apply changes.</p>
 *
 * <p><b>Parity with the Forge/NeoForge builds.</b> Every option carries the
 * same name, default, range and semantics as the TOML builds — only the file
 * format (JSON instead of TOML) and the nesting (flat keys instead of
 * sectioned tables) differ. Out-of-range values are clamped to the same
 * bounds {@code ForgeConfigSpec#defineInRange} uses, so a nonsense value is
 * corrected with a log warning instead of silently changing gameplay.</p>
 *
 * <p>Files written by the 1.3.1 Fabric build used {@code visual}-prefixed
 * visual keys ({@code visualOverlayEnabled}, …). Those are still read and
 * migrated to the canonical names on load, so upgrading never resets a
 * server's tuning.</p>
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

    // --- config model ---

    /** How the amplifier maps onto the heal amount. */
    public enum HealMode {
        /** Original 1.0.0 behaviour: amplifier 0 -> base, amplifier N -> N (N > 0). */
        FLAT,
        /** Continuous: heal = base + amplifier * perAmplifier. */
        LINEAR
    }

    /**
     * POJO that mirrors the JSON config file. Field names are the config keys
     * and match the Forge/NeoForge TOML keys one-to-one.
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
        public boolean overlayEnabled = true;
        public int popupColor = 0xFF0000;
        public int popupDurationTicks = 40;
        public double popupRisePixels = 16.0;
        public boolean heartBounceEnabled = true;
        public int heartBounceDurationTicks = 10;
        public boolean popupShowDecimal = false;
        public boolean onlySelf = true;
    }

    // --- IO ---

    /**
     * Read {@code <game>/config/lifesteal.json5}, writing the default file on
     * first launch. A corrupt file is logged and replaced with defaults rather
     * than crashing the server.
     */
    private static Data read() {
        Path path = configPath();
        if (!Files.isRegularFile(path)) {
            Data defaults = sanitize(new Data());
            write(path, defaults);
            return defaults;
        }
        try {
            Data loaded = parse(Files.readString(path));
            if (loaded == null) {
                return sanitize(new Data());
            }
            return sanitize(loaded);
        } catch (Exception e) {
            // Never silently destroy a file the owner is editing: keep the broken
            // copy next to the new default one so its values can be recovered.
            LifestealMod.LOGGER.error("Failed to read lifesteal config at {}; using defaults.", path, e);
            Path backup = path.resolveSibling(CONFIG_FILE_NAME + ".broken");
            try {
                Files.copy(path, backup, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                LifestealMod.LOGGER.error("The unreadable config was kept at {}.", backup);
            } catch (IOException copyFailure) {
                LifestealMod.LOGGER.error("Could not back up the unreadable config.", copyFailure);
            }
            Data defaults = sanitize(new Data());
            write(path, defaults);
            return defaults;
        }
    }

    /** Parse the file text into a {@link Data} snapshot, migrating legacy keys. */
    private static Data parse(String json) {
        JsonObject object = JsonParser.parseString(preprocess(json)).getAsJsonObject();
        migrateLegacyKeys(object);
        return GSON.fromJson(object, Data.class);
    }

    /**
     * Rename the {@code visual*}-prefixed keys written by the 1.3.1 Fabric build
     * to their canonical (Forge-compatible) names. The canonical key always wins
     * if both are present.
     */
    private static void migrateLegacyKeys(JsonObject object) {
        migrate(object, "visualOverlayEnabled", "overlayEnabled");
        migrate(object, "visualPopupColor", "popupColor");
        migrate(object, "visualPopupDurationTicks", "popupDurationTicks");
        migrate(object, "visualPopupRisePixels", "popupRisePixels");
        migrate(object, "visualHeartBounceEnabled", "heartBounceEnabled");
        migrate(object, "visualHeartBounceDurationTicks", "heartBounceDurationTicks");
        migrate(object, "visualPopupShowDecimal", "popupShowDecimal");
        migrate(object, "visualOnlySelf", "onlySelf");
    }

    private static void migrate(JsonObject object, String legacyKey, String canonicalKey) {
        if (object.has(canonicalKey) || !object.has(legacyKey)) {
            return;
        }
        object.add(canonicalKey, object.get(legacyKey));
        object.remove(legacyKey);
        LifestealMod.LOGGER.info("Config: renamed '{}' to '{}'.", legacyKey, canonicalKey);
    }

    /**
     * Apply the same bounds {@code ForgeConfigSpec#defineInRange} enforces on
     * Forge/NeoForge, so all three builds accept and reject the same values.
     * A corrected value is logged once at load time.
     */
    private static Data sanitize(Data data) {
        if (data.healMode == null) {
            warn("healMode", null, HealMode.FLAT);
            data.healMode = HealMode.FLAT;
        }

        data.healBaseAmount = range("healBaseAmount", data.healBaseAmount, 0.0, Double.MAX_VALUE);
        data.healPerAmplifier = range("healPerAmplifier", data.healPerAmplifier, 0.0, Double.MAX_VALUE);
        data.healPercentageOfDamage = range("healPercentageOfDamage", data.healPercentageOfDamage, 0.0, 1.0);
        data.maxHealPerHit = range("maxHealPerHit", data.maxHealPerHit, 0.0, Double.MAX_VALUE);
        data.amplifierCap = range("amplifierCap", data.amplifierCap, 0, 255);
        data.minDamageToTrigger = range("minDamageToTrigger", data.minDamageToTrigger, 0.0, Double.MAX_VALUE);

        data.popupColor = range("popupColor", data.popupColor, 0x000000, 0xFFFFFF);
        data.popupDurationTicks = range("popupDurationTicks", data.popupDurationTicks, 10, 200);
        data.popupRisePixels = range("popupRisePixels", data.popupRisePixels, 0.0, 64.0);
        data.heartBounceDurationTicks = range("heartBounceDurationTicks", data.heartBounceDurationTicks, 2, 60);

        return data;
    }

    private static double range(String key, double value, double min, double max) {
        double clamped = Double.isNaN(value) ? min : Math.max(min, Math.min(max, value));
        if (clamped != value) {
            warn(key, value, clamped);
        }
        return clamped;
    }

    private static int range(String key, int value, int min, int max) {
        int clamped = Math.max(min, Math.min(max, value));
        if (clamped != value) {
            warn(key, value, clamped);
        }
        return clamped;
    }

    private static void warn(String key, Object value, Object corrected) {
        LifestealMod.LOGGER.warn("Config option '{}' = {} is outside the allowed range; using {}.", key, value, corrected);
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
                + "// All values are read server-side. Option names, defaults and ranges mirror the Forge/NeoForge\n"
                + "// config/lifesteal-common.toml (which nests these same keys under general/healing/sources/limits/visual).\n\n";
    }

    /**
     * Make the JSON5-ish file palatable to strict JSON in a single O(n) pass:
     * strips {@code // ...} comments that are not inside a string literal, and
     * expands {@code 0xRRGGBB} literals to decimal so {@code "popupColor"} can be
     * written the same way the Forge/NeoForge TOML files allow it.
     *
     * <p>The previous implementation split the file into lines and rebuilt it
     * with {@code reduce}, copying the whole document once per line on every
     * load.</p>
     */
    private static String preprocess(String json) {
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
            if (!inString && c == '0' && i + 1 < json.length() && (json.charAt(i + 1) == 'x' || json.charAt(i + 1) == 'X')) {
                int end = i + 2;
                while (end < json.length() && Character.digit(json.charAt(end), 16) >= 0) {
                    end++;
                }
                if (end > i + 2) {
                    out.append(Long.parseLong(json.substring(i + 2, end), 16));
                    i = end - 1;
                    continue;
                }
            }
            out.append(c);
        }
        return out.toString();
    }
}
