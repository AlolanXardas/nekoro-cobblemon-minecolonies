package dev.xardas.nekorocobblemonminecolonies.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.minecolonies.core.entity.ai.workers.production.herders.AbstractEntityAIHerder;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import dev.xardas.nekorocobblemonminecolonies.Herds;

/**
 * Breeding Pokemon: Cobblemon's PokemonEntity never agrees to mate and has no breeding goal, so the herder's pair
 * check accepts two Pokemon of one species, and feeding a Pokemon breeds it with a fed partner nearby.
 */
@Mixin(value = AbstractEntityAIHerder.class, remap = false)
public abstract class HerderAIMixin {
    @Redirect(method = "canMate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Animal;canMate(Lnet/minecraft/world/entity/animal/Animal;)Z"))
    private static boolean nekorocmc$canMate(Animal animal, Animal other) {
        if (animal instanceof PokemonEntity a && other instanceof PokemonEntity b) return Herds.canMate(a, b);
        return animal.canMate(other);
    }

    @Redirect(method = "breedTwoAnimals", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Animal;setInLove(Lnet/minecraft/world/entity/player/Player;)V"))
    private void nekorocmc$feed(Animal animal, Player player) {
        if (animal instanceof PokemonEntity pokemon) Herds.fed(pokemon);
        else animal.setInLove(player);
    }
}
