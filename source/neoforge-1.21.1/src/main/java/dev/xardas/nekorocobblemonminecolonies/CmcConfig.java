package dev.xardas.nekorocobblemonminecolonies;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;

/** config/Nekoro/CobblemonMineColonies/herders.json */
public final class CmcConfig {
    private static volatile CmcConfig current;

    /** herder job id -> Pokemon species ids */
    public final Map<ResourceLocation, Set<ResourceLocation>> herders = new HashMap<>();
    public final boolean onlyWild;
    public final int babyLevel;
    public final int breedCooldownTicks;
    public final boolean keepHerd;

    private CmcConfig(JsonObject o) {
        for (Map.Entry<String, JsonElement> e : JsonFile.obj(o, "herders").entrySet()) {
            try {
                Set<ResourceLocation> species = new HashSet<>();
                for (String s : JsonFile.strings(JsonFile.obj(o, "herders"), e.getKey())) species.add(ResourceLocation.parse(s.trim()));
                herders.put(ResourceLocation.parse(e.getKey()), species);
            } catch (RuntimeException ex) {
                NekoroCobblemonMineColonies.LOGGER.warn("Skipping herder {} in herders.json: {}", e.getKey(), ex.getMessage());
            }
        }
        onlyWild = JsonFile.bool(o, "only_wild", true);
        babyLevel = Math.max(1, Math.min(100, JsonFile.integer(o, "baby_level", 1)));
        breedCooldownTicks = Math.max(0, JsonFile.integer(o, "breed_cooldown_seconds", 300)) * 20;
        keepHerd = JsonFile.bool(o, "keep_herd", true);
    }

    public static CmcConfig get() {
        if (current == null) load();
        return current;
    }

    public static synchronized void load() {
        current = new CmcConfig(JsonFile.read(FMLPaths.CONFIGDIR.get().resolve("Nekoro").resolve("CobblemonMineColonies").resolve("herders.json"), DEFAULTS));
    }

    private static final String DEFAULTS = """
            // Nekoro Cobblemon MineColonies. /reload applies changes.
            {
              // MineColonies herders and the Pokemon each one keeps besides its normal animals:
              // they feed and breed them (two of one species give a new one) and butcher extra ones.
              // Keys are MineColonies job ids, values Pokemon species ids.
              "herders": {
                "minecolonies:cowboy": ["cobblemon:miltank", "cobblemon:tauros", "cobblemon:bouffalant"],
                "minecolonies:shepherd": ["cobblemon:mareep", "cobblemon:wooloo", "cobblemon:dubwool"],
                "minecolonies:swineherder": ["cobblemon:lechonk", "cobblemon:oinkologne"],
                "minecolonies:chickenherder": ["cobblemon:doduo", "cobblemon:farfetchd"],
                "minecolonies:rabbitherder": ["cobblemon:buneary", "cobblemon:bunnelby"]
              },
              // only wild Pokemon, never ones that belong to a player
              "only_wild": true,
              // level of the Pokemon born in a herd
              "baby_level": 1,
              // how long a Pokemon waits before it can breed again
              "breed_cooldown_seconds": 300,
              // Pokemon a herder looks after never despawn
              "keep_herd": true
            }
            """;
}
