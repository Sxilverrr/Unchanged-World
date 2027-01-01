package com.sxilverr.unchangedworld.world.gen.feature;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMinable164 extends WorldGenerator164 {

    private final IBlockState ore;
    private final int size;

    public WorldGenMinable164(Block ore, int size) {
        this.ore = ore.getDefaultState();
        this.size = size;
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        float angle = rand.nextFloat() * (float) Math.PI;
        double startX = (double) ((float) (x + 8) + MathHelper.sin(angle) * (float) this.size / 8.0F);
        double endX = (double) ((float) (x + 8) - MathHelper.sin(angle) * (float) this.size / 8.0F);
        double startZ = (double) ((float) (z + 8) + MathHelper.cos(angle) * (float) this.size / 8.0F);
        double endZ = (double) ((float) (z + 8) - MathHelper.cos(angle) * (float) this.size / 8.0F);
        double startY = (double) (y + rand.nextInt(3) - 2);
        double endY = (double) (y + rand.nextInt(3) - 2);

        for (int i = 0; i <= this.size; ++i) {
            double centerX = startX + (endX - startX) * (double) i / (double) this.size;
            double centerY = startY + (endY - startY) * (double) i / (double) this.size;
            double centerZ = startZ + (endZ - startZ) * (double) i / (double) this.size;
            double spread = rand.nextDouble() * (double) this.size / 16.0D;
            double diameter = (double) (MathHelper.sin((float) i * (float) Math.PI / (float) this.size) + 1.0F) * spread
                + 1.0D;
            double radius = diameter / 2.0D;

            for (int bx = MathHelper.floor_double(centerX - radius); bx
                <= MathHelper.floor_double(centerX + radius); ++bx) {
                double nx = ((double) bx + 0.5D - centerX) / radius;

                for (int by = MathHelper.floor_double(centerY - radius); nx * nx < 1.0D
                    && by <= MathHelper.floor_double(centerY + radius); ++by) {
                    double ny = ((double) by + 0.5D - centerY) / radius;

                    for (int bz = MathHelper.floor_double(centerZ - radius); nx * nx + ny * ny < 1.0D
                        && bz <= MathHelper.floor_double(centerZ + radius); ++bz) {
                        double nz = ((double) bz + 0.5D - centerZ) / radius;
                        BlockPos pos = new BlockPos(bx, by, bz);

                        if (nx * nx + ny * ny + nz * nz < 1.0D && world.getBlockState(pos)
                            .getBlock()
                            .isReplaceableOreGen(world, pos, BlockHelper.forBlock(Blocks.stone))) {
                            world.setBlockState(pos, this.ore, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}
