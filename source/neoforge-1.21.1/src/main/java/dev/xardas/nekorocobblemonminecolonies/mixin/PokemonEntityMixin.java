package dev.xardas.nekorocobblemonminecolonies.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.xardas.nekorocobblemonminecolonies.CmcConfig;
import dev.xardas.nekorocobblemonminecolonies.Herds;

/** Pokemon a herder looks after stay when no player is near (keep_herd). */
@Mixin(value = PokemonEntity.class, remap = false)
public abstract class PokemonEntityMixin {
    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
    private void nekorocmc$keep(CallbackInfo ci) {
        if (CmcConfig.get().keepHerd && ((PokemonEntity) (Object) this).getTags().contains(Herds.TAG)) ci.cancel();
    }
}
