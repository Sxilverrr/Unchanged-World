package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(StructureVillagePieces.Path.class)
public abstract class VillagePathMixin {

    @Redirect(
        method = "addComponentParts",
        at = @At(
            value = "INVOKE",
            ordinal = 1,
            target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"))
    private boolean unchangedworld$noCobblestoneLike164(World world, BlockPos pos, IBlockState state, int flags) {
        return !Generation164.isActive() && world.setBlockState(pos, state, flags);
    }
}
