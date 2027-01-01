package com.sxilverr.unchangedworld.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sxilverr.unchangedworld.world.gen.Drops164;
import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(Block.class)
public abstract class BlockMixin {

    @Inject(method = "dropBlockAsItemWithChance", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$dropLike164(World world, BlockPos pos, IBlockState state, float chance, int fortune,
        CallbackInfo ci) {
        Block block = (Block) (Object) this;

        if (!Generation164.isActive() || !block.getClass()
            .getName()
            .startsWith("net.minecraft.")) {
            return;
        }

        ci.cancel();

        if (world.isRemote) {
            return;
        }

        int count = block.quantityDroppedWithBonus(fortune, world.rand);

        for (int i = 0; i < count; ++i) {
            if (world.rand.nextFloat() <= chance) {
                Item item = Drops164.getItemDropped(state, world.rand, fortune);

                if (item != null) {
                    Block.spawnAsEntity(world, pos, new ItemStack(item, 1, block.damageDropped(state)));
                }
            }
        }
    }
}
