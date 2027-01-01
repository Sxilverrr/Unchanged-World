package com.sxilverr.unchangedworld.world.gen.feature;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

import com.sxilverr.unchangedworld.world.World164;

public class WorldGenDungeons164 extends WorldGenerator164 {

    private static final String[] MOBS = { "Skeleton", "Zombie", "Zombie", "Spider" };
    private static final List<WeightedRandomChestContent> LOOT = Arrays.asList(
        new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.bread, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.wheat, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.gunpowder, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.string, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.bucket, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.redstone, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.record_13, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.record_cat, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.name_tag, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 2),
        new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1));

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        byte height = 3;
        int radiusX = rand.nextInt(2) + 2;
        int radiusZ = rand.nextInt(2) + 2;
        int openings = 0;

        for (int cx = x - radiusX - 1; cx <= x + radiusX + 1; ++cx) {
            for (int cy = y - 1; cy <= y + height + 1; ++cy) {
                for (int cz = z - radiusZ - 1; cz <= z + radiusZ + 1; ++cz) {
                    Material material = World164.getBlock(world, cx, cy, cz)
                        .getMaterial();

                    if (cy == y - 1 && !material.isSolid()) {
                        return false;
                    }

                    if (cy == y + height + 1 && !material.isSolid()) {
                        return false;
                    }

                    if ((cx == x - radiusX - 1 || cx == x + radiusX + 1
                        || cz == z - radiusZ - 1
                        || cz == z + radiusZ + 1) && cy == y
                        && World164.isAir(world, cx, cy, cz)
                        && World164.isAir(world, cx, cy + 1, cz)) {
                        ++openings;
                    }
                }
            }
        }

        if (openings < 1 || openings > 5) {
            return false;
        }

        for (int cx = x - radiusX - 1; cx <= x + radiusX + 1; ++cx) {
            for (int cy = y + height; cy >= y - 1; --cy) {
                for (int cz = z - radiusZ - 1; cz <= z + radiusZ + 1; ++cz) {
                    if (cx != x - radiusX - 1 && cy != y - 1
                        && cz != z - radiusZ - 1
                        && cx != x + radiusX + 1
                        && cy != y + height + 1
                        && cz != z + radiusZ + 1) {
                        world.setBlockToAir(new BlockPos(cx, cy, cz));
                    } else if (cy >= 0 && !World164.getBlock(world, cx, cy - 1, cz)
                        .getMaterial()
                        .isSolid()) {
                            world.setBlockToAir(new BlockPos(cx, cy, cz));
                        } else if (World164.getBlock(world, cx, cy, cz)
                            .getMaterial()
                            .isSolid()) {
                                if (cy == y - 1 && rand.nextInt(4) != 0) {
                                    World164.setBlock(world, cx, cy, cz, Blocks.mossy_cobblestone, 0, 2);
                                } else {
                                    World164.setBlock(world, cx, cy, cz, Blocks.cobblestone, 0, 2);
                                }
                            }
                }
            }
        }

        for (int chest = 0; chest < 2; ++chest) {
            for (int attempt = 0; attempt < 3; ++attempt) {
                int cx = x + rand.nextInt(radiusX * 2 + 1) - radiusX;
                int cz = z + rand.nextInt(radiusZ * 2 + 1) - radiusZ;

                if (World164.isAir(world, cx, y, cz)) {
                    int walls = (isSolid(world, cx - 1, y, cz) ? 1 : 0) + (isSolid(world, cx + 1, y, cz) ? 1 : 0)
                        + (isSolid(world, cx, y, cz - 1) ? 1 : 0)
                        + (isSolid(world, cx, y, cz + 1) ? 1 : 0);

                    if (walls == 1) {
                        BlockPos pos = new BlockPos(cx, y, cz);
                        world.setBlockState(
                            pos,
                            Blocks.chest.correctFacing(world, pos, Blocks.chest.getDefaultState()),
                            2);
                        List<WeightedRandomChestContent> items = WeightedRandomChestContent
                            .func_177629_a(LOOT, Loot164.enchantedBook(rand));
                        TileEntityChest tileChest = (TileEntityChest) world.getTileEntity(pos);

                        if (tileChest != null) {
                            WeightedRandomChestContent.generateChestContents(rand, items, tileChest, 8);
                        }

                        break;
                    }
                }
            }
        }

        World164.setBlock(world, x, y, z, Blocks.mob_spawner, 0, 2);
        TileEntityMobSpawner spawner = (TileEntityMobSpawner) world.getTileEntity(new BlockPos(x, y, z));

        if (spawner != null) {
            spawner.getSpawnerBaseLogic()
                .setEntityName(MOBS[rand.nextInt(4)]);
        }

        return true;
    }

    private static boolean isSolid(World world, int x, int y, int z) {
        return World164.getBlock(world, x, y, z)
            .getMaterial()
            .isSolid();
    }
}
