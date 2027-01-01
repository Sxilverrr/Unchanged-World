package com.sxilverr.unchangedworld.world.gen;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public final class Drops164 {

    private Drops164() {}

    public static Item getItemDropped(IBlockState state, Random rand, int fortune) {
        Block block = state.getBlock();

        if (block == Blocks.tallgrass) {
            return rand.nextInt(8) == 0 ? Items.wheat_seeds : null;
        }

        if (block == Blocks.deadbush) {
            return null;
        }

        return block.getItemDropped(state, rand, fortune);
    }
}
