package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.BlockDoublePlant;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(BlockDoublePlant.class)
public abstract class BlockDoublePlantMixin {

    @Inject(method = "placeAt", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$noDoubleTallGrass(World world, BlockPos pos, BlockDoublePlant.EnumPlantType type,
        int flags, CallbackInfo ci) {
        if (type == BlockDoublePlant.EnumPlantType.GRASS && Generation164.noDoubleTallGrass()) {
            ci.cancel();
        }
    }
}
