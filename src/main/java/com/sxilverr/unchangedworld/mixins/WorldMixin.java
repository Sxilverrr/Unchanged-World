package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(World.class)
public abstract class WorldMixin {

    @Redirect(
        method = "setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/Chunk;setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;"))
    private IBlockState unchangedworld$checkLightLike164(Chunk chunk, BlockPos pos, IBlockState state) {
        IBlockState previous = chunk.setBlockState(pos, state);

        if (Generation164.isActive() && (previous == null || previous.getBlock() != state.getBlock())) {
            chunk.getWorld()
                .checkLight(pos);
        }

        return previous;
    }

    @Redirect(
        method = "setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
        require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;checkLight(Lnet/minecraft/util/BlockPos;)Z"))
    private boolean unchangedworld$checkLightOnce(World world, BlockPos pos) {
        return !Generation164.isActive() && world.checkLight(pos);
    }
}
