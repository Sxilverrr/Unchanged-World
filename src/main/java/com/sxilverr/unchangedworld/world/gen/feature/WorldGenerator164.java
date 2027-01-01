package com.sxilverr.unchangedworld.world.gen.feature;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public abstract class WorldGenerator164 extends WorldGenerator {

    public abstract boolean generate(World world, Random rand, int x, int y, int z);

    @Override
    public boolean generate(World world, Random rand, BlockPos pos) {
        return this.generate(world, rand, pos.getX(), pos.getY(), pos.getZ());
    }

    protected void setBlockAndNotifyAdequately(World world, int x, int y, int z, Block block, int meta) {
        BlockPos pos = new BlockPos(x, y, z);
        IBlockState previous = world.getBlockState(pos);
        IBlockState state = block.getStateFromMeta(meta);

        boolean changesMeta = previous.getBlock() == block && previous != state;

        if (changesMeta) {
            block.breakBlock(world, pos, previous);
        }

        this.setBlockAndNotifyAdequately(world, pos, state);

        if (changesMeta) {
            world.checkLight(pos);
        }
    }
}
