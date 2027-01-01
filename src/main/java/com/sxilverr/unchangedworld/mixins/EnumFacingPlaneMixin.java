package com.sxilverr.unchangedworld.mixins;

import java.util.Random;

import net.minecraft.util.EnumFacing;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(EnumFacing.Plane.class)
public abstract class EnumFacingPlaneMixin {

    @Inject(method = "random", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$randomLike164(Random rand, CallbackInfoReturnable<EnumFacing> cir) {
        if (Generation164.isActive() && (Object) this == EnumFacing.Plane.HORIZONTAL) {
            cir.setReturnValue(EnumFacing.getHorizontal(rand.nextInt(4)));
        }
    }
}
