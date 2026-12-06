package dev.xardas.nekorocobblemonminecolonies.mixin;

import com.minecolonies.api.colony.jobs.registry.JobEntry;
import com.minecolonies.core.colony.buildings.modules.AnimalHerdingModule;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.xardas.nekorocobblemonminecolonies.Herds;

/** A herder building also counts the Pokemon of its config list as its animals. */
@Mixin(value = AnimalHerdingModule.class, remap = false)
public abstract class AnimalHerdingModuleMixin {
    @Shadow @Final private JobEntry jobEntry;

    @Inject(method = "isCompatible", at = @At("RETURN"), cancellable = true)
    private void nekorocmc$pokemon(Animal animal, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && Herds.compatible(jobEntry.getKey(), animal)) cir.setReturnValue(true);
    }
}
