package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.BlockBush;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(BlockBush.class)
public abstract class BlockBushMixin {

    @ModifyArg(
        method = "checkAndDropBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"))
    private int unchangedworld$removeQuietlyLike164(int flags) {
        return Generation164.isActive() ? 2 : flags;
    }
}
