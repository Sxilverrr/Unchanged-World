package com.sxilverr.unchangedworld.mixins;

import java.util.Iterator;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.gen.structure.ComponentScatteredFeaturePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Generation164;
import com.sxilverr.unchangedworld.world.gen.Structures164;

@Mixin(ComponentScatteredFeaturePieces.DesertPyramid.class)
public abstract class DesertPyramidMixin {

    @Redirect(
        method = "addComponentParts",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/EnumFacing$Plane;iterator()Ljava/util/Iterator;",
            remap = false))
    private Iterator<EnumFacing> unchangedworld$chestOrderLike164(EnumFacing.Plane plane) {
        return Generation164.isActive() ? Structures164.HORIZONTALS.iterator() : plane.iterator();
    }

    @Redirect(
        method = "addComponentParts",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getDefaultState()Lnet/minecraft/block/state/IBlockState;"))
    private IBlockState unchangedworld$defaultLike164(Block block) {
        return Structures164.defaultState(block);
    }
}
