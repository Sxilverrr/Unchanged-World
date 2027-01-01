package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.BlockChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sxilverr.unchangedworld.world.gen.Generation164;
import com.sxilverr.unchangedworld.world.gen.Structures164;

@Mixin(BlockChest.class)
public abstract class BlockChestMixin {

    @Inject(method = "correctFacing", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$faceLike164(World world, BlockPos pos, IBlockState state,
        CallbackInfoReturnable<IBlockState> cir) {
        if (Generation164.isActive()) {
            cir.setReturnValue(state.withProperty(BlockChest.FACING, Structures164.openSide(world, pos)));
        }
    }
}
