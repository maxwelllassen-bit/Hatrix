package com.cowhat;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Small persisted client-side settings, toggled via {@code /hatrix}:
 * - whether a matched custom texture replaces the head item (the default, same as before this
 *   setting existed) or sits above it additively, the same way cat ears do;
 * - whether a worn "Crown of Avarice" is hidden entirely, exposing the wearer's own skin. This
 *   one isn't gated by any allowlist — it applies to any wearer, since it's a personal display
 *   preference (like a transparent-armor option), not a cosmetic given to a specific player;
 * - whether a held "Deific Spade" is replaced with a Menorah. Unlike the Crown setting, this
 *   one IS also gated by an allowlist ({@link DeificSpade}) — both need to be true.
 *
 * Loaded once at client init; all three flags are read every frame per rendered player, so the
 * read path is a plain volatile read with no locking.
 */
public final class HatrixSettings {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("hatrix-settings.json");
    private static volatile boolean customTextureOverlay = false;
    private static volatile boolean hideCrownOfAvarice = false;
    private static volatile boolean replaceDeificSpade = false;

    private HatrixSettings() {}

    private static final class Data {
        boolean customTextureOverlay;
        boolean hideCrownOfAvarice;
        boolean replaceDeificSpade;
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG)) return;
        try {
            Data data = new Gson().fromJson(Files.readString(CONFIG, StandardCharsets.UTF_8), Data.class);
            if (data != null) {
                customTextureOverlay = data.customTextureOverlay;
                hideCrownOfAvarice = data.hideCrownOfAvarice;
                replaceDeificSpade = data.replaceDeificSpade;
            }
        } catch (IOException | RuntimeException e) {
            CowHatClient.LOGGER.warn("Hatrix: could not read {}, using defaults", CONFIG, e);
        }
    }

    public static boolean isCustomTextureOverlay() {
        return customTextureOverlay;
    }

    /** Flips the setting, persists it, and returns the new value. */
    public static synchronized boolean toggleCustomTextureOverlay() {
        customTextureOverlay = !customTextureOverlay;
        save();
        return customTextureOverlay;
    }

    public static boolean isHideCrownOfAvarice() {
        return hideCrownOfAvarice;
    }

    /** Flips the setting, persists it, and returns the new value. */
    public static synchronized boolean toggleHideCrownOfAvarice() {
        hideCrownOfAvarice = !hideCrownOfAvarice;
        save();
        return hideCrownOfAvarice;
    }

    public static boolean isReplaceDeificSpade() {
        return replaceDeificSpade;
    }

    /** Flips the setting, persists it, and returns the new value. */
    public static synchronized boolean toggleReplaceDeificSpade() {
        replaceDeificSpade = !replaceDeificSpade;
        save();
        return replaceDeificSpade;
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(CONFIG,
                    "{\n  \"customTextureOverlay\": " + customTextureOverlay + ",\n"
                    + "  \"hideCrownOfAvarice\": " + hideCrownOfAvarice + ",\n"
                    + "  \"replaceDeificSpade\": " + replaceDeificSpade + "\n}\n",
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            CowHatClient.LOGGER.warn("Hatrix: could not write {}", CONFIG, e);
        }
    }
}
