package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(BlockLiquid.class)
public abstract class BlockLiquidMixin {

    @Shadow
    protected abstract void triggerMixEffects(World world, BlockPos pos);

    @Inject(method = "checkForMixing", at = @At("RETURN"))
    private void unchangedworld$fizzLike164(World world, BlockPos pos, IBlockState state,
        CallbackInfoReturnable<Boolean> cir) {
        if (!Generation164.isActive() || cir.getReturnValue() || ((Block) (Object) this).getMaterial() != Material.lava) {
            return;
        }

        for (EnumFacing side : EnumFacing.values()) {
            if (side != EnumFacing.DOWN && world.getBlockState(pos.offset(side))
                .getBlock()
                .getMaterial() == Material.water) {
                this.triggerMixEffects(world, pos);
                return;
            }
        }
    }
}
