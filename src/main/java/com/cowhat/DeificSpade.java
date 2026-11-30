package com.cowhat;

import net.fabricmc.loader.api.FabricLoader;

import java.util.UUID;

/**
 * Gates replacing a held "Deific Spade" with a Menorah to an explicit allowlist of players,
 * checked by the wearer's own account name/UUID only. Also needs {@code /hatrix spade} turned
 * on (see {@link HatrixSettings}) — being on this list alone doesn't do anything.
 *
 * Edit {@code config/cowhat-spade.json} to authorize players, same format as the other
 * allowlists.
 */
public final class DeificSpade {
    private static final PlayerList LIST = new PlayerList(
            FabricLoader.getInstance().getConfigDir().resolve("cowhat-spade.json"),
            "Add Minecraft usernames and/or UUIDs here to let them replace a held Deific Spade with a Menorah (also needs /hatrix spade turned on).",
            "snowrain");

    private DeificSpade() {}

    public static void load() {
        LIST.load();
    }

    /** {@code lowerName} must already be lowercased (see {@link PlayerList#contains}). */
    public static boolean isAuthorized(String lowerName, UUID uuid) {
        return LIST.contains(lowerName, uuid);
    }
}
