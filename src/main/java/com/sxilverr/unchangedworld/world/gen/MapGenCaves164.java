package com.sxilverr.unchangedworld.world.gen;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

import com.sxilverr.unchangedworld.world.World164;
import com.sxilverr.unchangedworld.world.biome.Biome164;

public class MapGenCaves164 extends MapGenBase {

    protected void generateCaveNode(long seed, int chunkX, int chunkZ, ChunkPrimer primer, double x, double y, double z,
        float radius, float yaw, float pitch, int step, int steps, double heightScale) {
        double centerX = (double) (chunkX * 16 + 8);
        double centerZ = (double) (chunkZ * 16 + 8);
        float yawDelta = 0.0F;
        float pitchDelta = 0.0F;
        Random random = new Random(seed);

        if (steps <= 0) {
            int maxSteps = this.range * 16 - 16;
            steps = maxSteps - random.nextInt(maxSteps / 4);
        }

        boolean single = false;

        if (step == -1) {
            step = steps / 2;
            single = true;
        }

        int branchStep = random.nextInt(steps / 2) + steps / 4;

        for (boolean steep = random.nextInt(6) == 0; step < steps; ++step) {
            double horizontal = 1.5D
                + (double) (MathHelper.sin((float) step * (float) Math.PI / (float) steps) * radius * 1.0F);
            double vertical = horizontal * heightScale;
            float cosPitch = MathHelper.cos(pitch);
            float sinPitch = MathHelper.sin(pitch);
            x += (double) (MathHelper.cos(yaw) * cosPitch);
            y += (double) sinPitch;
            z += (double) (MathHelper.sin(yaw) * cosPitch);
            pitch *= steep ? 0.92F : 0.7F;
            pitch += pitchDelta * 0.1F;
            yaw += yawDelta * 0.1F;
            pitchDelta *= 0.9F;
            yawDelta *= 0.75F;
            pitchDelta += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            yawDelta += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;

            if (!single && step == branchStep && radius > 1.0F && steps > 0) {
                for (int side = -1; side <= 1; side += 2) {
                    this.generateCaveNode(
                        random.nextLong(),
                        chunkX,
                        chunkZ,
                        primer,
                        x,
                        y,
                        z,
                        random.nextFloat() * 0.5F + 0.5F,
                        yaw + side * ((float) Math.PI / 2F),
                        pitch / 3.0F,
                        step,
                        steps,
                        1.0D);
                }

                return;
            }

            if (single || random.nextInt(4) != 0) {
                double offsetX = x - centerX;
                double offsetZ = z - centerZ;
                double remaining = (double) (steps - step);
                double reach = (double) (radius + 2.0F + 16.0F);

                if (offsetX * offsetX + offsetZ * offsetZ - remaining * remaining > reach * reach) {
                    return;
                }

                if (this.carve(chunkX, chunkZ, primer, x, y, z, horizontal, vertical) && single) {
                    break;
                }
            }
        }
    }

    protected boolean carve(int chunkX, int chunkZ, ChunkPrimer primer, double x, double y, double z, double horizontal,
        double vertical) {
        double centerX = (double) (chunkX * 16 + 8);
        double centerZ = (double) (chunkZ * 16 + 8);

        if (x < centerX - 16.0D - horizontal * 2.0D || z < centerZ - 16.0D - horizontal * 2.0D
            || x > centerX + 16.0D + horizontal * 2.0D
            || z > centerZ + 16.0D + horizontal * 2.0D) {
            return false;
        }

        int minX = Math.max(0, MathHelper.floor_double(x - horizontal) - chunkX * 16 - 1);
        int maxX = Math.min(16, MathHelper.floor_double(x + horizontal) - chunkX * 16 + 1);
        int minY = Math.max(1, MathHelper.floor_double(y - vertical) - 1);
        int maxY = Math.min(120, MathHelper.floor_double(y + vertical) + 1);
        int minZ = Math.max(0, MathHelper.floor_double(z - horizontal) - chunkZ * 16 - 1);
        int maxZ = Math.min(16, MathHelper.floor_double(z + horizontal) - chunkZ * 16 + 1);

        for (int bx = minX; bx < maxX; ++bx) {
            for (int bz = minZ; bz < maxZ; ++bz) {
                for (int by = maxY + 1; by >= minY - 1; --by) {
                    if (by >= 0 && by < 128) {
                        Block block = primer.getBlockState((bx * 16 + bz) * 256 + by)
                            .getBlock();

                        if (block == Blocks.flowing_water || block == Blocks.water) {
                            return false;
                        }

                        if (by != minY - 1 && bx != minX && bx != maxX - 1 && bz != minZ && bz != maxZ - 1) {
                            by = minY;
                        }
                    }
                }
            }
        }

        for (int bx = minX; bx < maxX; ++bx) {
            double nx = ((double) (bx + chunkX * 16) + 0.5D - x) / horizontal;

            for (int bz = minZ; bz < maxZ; ++bz) {
                double nz = ((double) (bz + chunkZ * 16) + 0.5D - z) / horizontal;
                int index = (bx * 16 + bz) * 256 + maxY;
                boolean foundGrass = false;

                if (nx * nx + nz * nz < 1.0D) {
                    for (int by = maxY - 1; by >= minY; --by) {
                        double ny = ((double) by + 0.5D - y) / vertical;

                        if (this.inside(nx, ny, nz, by)) {
                            Block block = primer.getBlockState(index)
                                .getBlock();

                            if (block == Blocks.grass) {
                                foundGrass = true;
                            }

                            if (block == Blocks.stone || block == Blocks.dirt || block == Blocks.grass) {
                                if (by < 10) {
                                    primer.setBlockState(index, Blocks.flowing_lava.getDefaultState());
                                } else {
                                    primer.setBlockState(index, Blocks.air.getDefaultState());

                                    if (foundGrass && primer.getBlockState(index - 1)
                                        .getBlock() == Blocks.dirt) {
                                        primer.setBlockState(
                                            index - 1,
                                            Biome164.get(
                                                World164.getBiome(
                                                    this.worldObj,
                                                    bx + chunkX * 16,
                                                    bz + chunkZ * 16)).topBlock);
                                    }
                                }
                            }
                        }

                        --index;
                    }
                }
            }
        }

        return true;
    }

    protected boolean inside(double nx, double ny, double nz, int y) {
        return ny > -0.7D && nx * nx + ny * ny + nz * nz < 1.0D;
    }

    @Override
    protected void recursiveGenerate(World world, int sourceX, int sourceZ, int chunkX, int chunkZ, ChunkPrimer primer) {
        int count = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(40) + 1) + 1);

        if (this.rand.nextInt(15) != 0) {
            count = 0;
        }

        for (int i = 0; i < count; ++i) {
            double x = (double) (sourceX * 16 + this.rand.nextInt(16));
            double y = (double) this.rand.nextInt(this.rand.nextInt(120) + 8);
            double z = (double) (sourceZ * 16 + this.rand.nextInt(16));
            int nodes = 1;

            if (this.rand.nextInt(4) == 0) {
                this.generateCaveNode(
                    this.rand.nextLong(),
                    chunkX,
                    chunkZ,
                    primer,
                    x,
                    y,
                    z,
                    1.0F + this.rand.nextFloat() * 6.0F,
                    0.0F,
                    0.0F,
                    -1,
                    -1,
                    0.5D);
                nodes += this.rand.nextInt(4);
            }

            for (int j = 0; j < nodes; ++j) {
                float yaw = this.rand.nextFloat() * (float) Math.PI * 2.0F;
                float pitch = (this.rand.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float radius = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();

                if (this.rand.nextInt(10) == 0) {
                    radius *= this.rand.nextFloat() * this.rand.nextFloat() * 3.0F + 1.0F;
                }

                this.generateCaveNode(
                    this.rand.nextLong(),
                    chunkX,
                    chunkZ,
                    primer,
                    x,
                    y,
                    z,
                    radius,
                    yaw,
                    pitch,
                    0,
                    0,
                    1.0D);
            }
        }
    }
}
