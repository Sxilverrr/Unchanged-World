package com.sxilverr.unchangedworld.mixins;

import java.util.Random;

import net.minecraftforge.common.ChestGenHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(value = ChestGenHooks.class, remap = false)
public abstract class ChestGenHooksMixin {

    @Shadow
    private String category;

    @Shadow
    private int countMin;

    @Shadow
    private int countMax;

    @Inject(method = "getCount(Ljava/util/Random;)I", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$countLike164(Random rand, CallbackInfoReturnable<Integer> cir) {
        if (!Generation164.isActive()) {
            return;
        }

        if (ChestGenHooks.MINESHAFT_CORRIDOR.equals(this.category) && this.countMin == 8 && this.countMax == 8) {
            cir.setReturnValue(3 + rand.nextInt(4));
        } else if (ChestGenHooks.VILLAGE_BLACKSMITH.equals(this.category) && this.countMin == 3 && this.countMax == 8) {
            cir.setReturnValue(3 + rand.nextInt(6));
        }
    }
}
