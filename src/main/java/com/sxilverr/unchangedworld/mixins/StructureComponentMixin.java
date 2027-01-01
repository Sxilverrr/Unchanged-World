package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.ComponentScatteredFeaturePieces;
import net.minecraft.world.gen.structure.StructureComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Generation164;
import com.sxilverr.unchangedworld.world.gen.Structures164;

@Mixin(StructureComponent.class)
public abstract class StructureComponentMixin {

    @Redirect(
        method = "setBlockState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"))
    private boolean unchangedworld$placeLike164(World world, BlockPos pos, IBlockState state, int flags) {
        if (Generation164.isActive()) {
            Block block = state.getBlock();

            if (block == Blocks.stained_hardened_clay
                && (Object) this instanceof ComponentScatteredFeaturePieces.DesertPyramid) {
                state = Blocks.wool.getStateFromMeta(block.getMetaFromState(state));
            } else {
                state = Structures164.block(world, pos, state);
            }
        }

        return world.setBlockState(pos, state, flags);
    }
}
