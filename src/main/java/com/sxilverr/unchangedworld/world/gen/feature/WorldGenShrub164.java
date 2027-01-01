package com.sxilverr.unchangedworld.world.gen.feature;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.sxilverr.unchangedworld.world.World164;

public class WorldGenShrub164 extends WorldGenerator164 {

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        Block current;

        while (((current = World164.getBlock(world, x, y, z)) == Blocks.air || current == Blocks.leaves) && y > 0) {
            --y;
        }

        Block soil = World164.getBlock(world, x, y, z);

        if (soil == Blocks.dirt || soil == Blocks.grass) {
            ++y;
            this.setBlockAndNotifyAdequately(world, x, y, z, Blocks.log, 3);

            for (int cy = y; cy <= y + 2; ++cy) {
                int radius = 2 - (cy - y);

                for (int cx = x - radius; cx <= x + radius; ++cx) {
                    int dx = cx - x;

                    for (int cz = z - radius; cz <= z + radius; ++cz) {
                        int dz = cz - z;

                        if ((Math.abs(dx) != radius || Math.abs(dz) != radius || rand.nextInt(2) != 0)
                            && !World164.getBlock(world, cx, cy, cz)
                                .isFullBlock()) {
                            this.setBlockAndNotifyAdequately(world, cx, cy, cz, Blocks.leaves, 0);
                        }
                    }
                }
            }
        }

        return true;
    }
}
