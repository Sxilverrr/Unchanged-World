package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Structures164;

@Mixin(StructureStrongholdPieces.Stronghold.class)
public abstract class StrongholdMixin {

    @Redirect(
        method = "placeDoor",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getDefaultState()Lnet/minecraft/block/state/IBlockState;"))
    private IBlockState unchangedworld$defaultLike164(Block block) {
        return Structures164.defaultState(block);
    }
}
