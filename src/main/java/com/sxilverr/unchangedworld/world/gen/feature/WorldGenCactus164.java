package com.sxilverr.unchangedworld.world.gen.feature;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenCactus164 extends WorldGenerator164 {

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        for (int i = 0; i < 10; ++i) {
            BlockPos pos = new BlockPos(
                x + rand.nextInt(8) - rand.nextInt(8),
                y + rand.nextInt(4) - rand.nextInt(4),
                z + rand.nextInt(8) - rand.nextInt(8));

            if (world.isAirBlock(pos)) {
                int height = 1 + rand.nextInt(rand.nextInt(3) + 1);

                for (int dy = 0; dy < height; ++dy) {
                    Block soil = world.getBlockState(pos.up(dy - 1))
                        .getBlock();

                    if ((soil == Blocks.sand || soil == Blocks.cactus) && Blocks.cactus.canBlockStay(world, pos.up(dy))) {
                        world.setBlockState(pos.up(dy), Blocks.cactus.getDefaultState(), 2);
                    }
                }
            }
        }

        return true;
    }
}
