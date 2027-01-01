package com.sxilverr.unchangedworld.mixins;

import java.util.Random;

import net.minecraft.world.gen.feature.WorldGenBigMushroom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(WorldGenBigMushroom.class)
public abstract class WorldGenBigMushroomMixin {

    @Redirect(
        method = "generate",
        at = @At(value = "INVOKE", target = "Ljava/util/Random;nextBoolean()Z", remap = false))
    private boolean unchangedworld$pickLike164(Random rand) {
        return rand.nextBoolean() != Generation164.isActive();
    }
}
