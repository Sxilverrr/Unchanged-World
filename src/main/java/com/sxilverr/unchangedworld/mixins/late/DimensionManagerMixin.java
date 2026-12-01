package com.sxilverr.unchangedworld.mixins.late;

import net.minecraft.world.WorldType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sxilverr.unchangedworld.world.WorldTypeDefault164;

import climateControl.DimensionManager;
import climateControl.api.ClimateControlSettings;

@Mixin(value = DimensionManager.class, remap = false)
public abstract class DimensionManagerMixin {

    @Inject(method = "ignore", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$treat164AsStandard(WorldType type, ClimateControlSettings settings,
        CallbackInfoReturnable<Boolean> cir) {
        if (type instanceof WorldTypeDefault164) {
            cir.setReturnValue(settings.suppressInStandardWorlds.value());
        }
    }
}
