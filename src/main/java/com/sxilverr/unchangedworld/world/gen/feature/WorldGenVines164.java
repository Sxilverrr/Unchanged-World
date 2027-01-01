package com.sxilverr.unchangedworld.world.gen.feature;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class WorldGenVines164 extends WorldGenerator164 {

    private static final EnumFacing[] SIDES = { EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST };

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        int startX = x;
        int startZ = z;

        for (; y < 128; ++y) {
            BlockPos pos = new BlockPos(x, y, z);

            if (world.isAirBlock(pos)) {
                for (EnumFacing side : SIDES) {
                    if (Blocks.vine.canPlaceBlockOnSide(world, pos, side)) {
                        int meta = 1 << side.getOpposite()
                            .getHorizontalIndex();
                        world.setBlockState(pos, Blocks.vine.getStateFromMeta(meta), 2);
                        break;
                    }
                }
            } else {
                x = startX + rand.nextInt(4) - rand.nextInt(4);
                z = startZ + rand.nextInt(4) - rand.nextInt(4);
            }
        }

        return true;
    }
}
