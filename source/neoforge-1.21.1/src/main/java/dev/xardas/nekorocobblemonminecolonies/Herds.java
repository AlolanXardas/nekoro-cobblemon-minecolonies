package dev.xardas.nekorocobblemonminecolonies;

import java.util.List;
import java.util.Set;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.Vec3;

/** Pokemon in MineColonies herds: which ones a herder takes, and breeding, which Pokemon do not do on their own. */
public final class Herds {
    /** Pokemon with this tag are looked after by a herder and never despawn (keep_herd). */
    public static final String TAG = "nekoro_herd";
    private static final String COOLDOWN = "nekorocobblemonminecolonies:bred_at";

    private Herds() { }

    public static ResourceLocation species(PokemonEntity pokemon) {
        return pokemon.getPokemon().getSpecies().getResourceIdentifier();
    }

    /** Whether the herder with this job keeps this animal. */
    public static boolean compatible(ResourceLocation job, Animal animal) {
        if (!(animal instanceof PokemonEntity pokemon)) return false;
        CmcConfig cfg = CmcConfig.get();
        Set<ResourceLocation> species = cfg.herders.get(job);
        if (species == null || !species.contains(species(pokemon))) return false;
        if (cfg.onlyWild && !pokemon.getPokemon().isWild()) return false;
        if (pokemon.isBusy()) return false;
        pokemon.addTag(TAG);
        return true;
    }

    /** Two Pokemon of one species, neither waiting after breeding. */
    public static boolean canMate(PokemonEntity a, PokemonEntity b) {
        return a != b && species(a).equals(species(b)) && ready(a) && ready(b);
    }

    private static boolean ready(PokemonEntity pokemon) {
        long last = pokemon.getPersistentData().getLong(COOLDOWN);
        return last == 0 || pokemon.level().getGameTime() - last >= CmcConfig.get().breedCooldownTicks;
    }

    /** The herder fed this Pokemon: with a fed partner of its species nearby, a new Pokemon is born. */
    public static void fed(PokemonEntity pokemon) {
        pokemon.setInLove(null);
        if (!(pokemon.level() instanceof ServerLevel level)) return;
        List<PokemonEntity> partners = level.getEntitiesOfClass(PokemonEntity.class, pokemon.getBoundingBox().inflate(8),
                other -> other != pokemon && other.isInLove() && canMate(pokemon, other));
        if (partners.isEmpty()) return;
        PokemonEntity partner = partners.get(0);
        ResourceLocation id = species(pokemon);
        String name = id.getNamespace().equals("cobblemon") ? id.getPath() : id.toString();
        try {
            PokemonEntity baby = PokemonProperties.Companion.parse(name + " level=" + CmcConfig.get().babyLevel).createEntity(level);
            Vec3 middle = pokemon.position().add(partner.position()).scale(0.5);
            baby.moveTo(middle.x, middle.y, middle.z, level.random.nextFloat() * 360F, 0F);
            baby.addTag(TAG);
            level.addFreshEntity(baby);
        } catch (RuntimeException e) {
            NekoroCobblemonMineColonies.LOGGER.warn("Could not breed {}: {}", id, e.getMessage());
            return;
        }
        long now = level.getGameTime();
        for (PokemonEntity parent : List.of(pokemon, partner)) {
            parent.resetLove();
            parent.getPersistentData().putLong(COOLDOWN, now);
        }
    }
}
