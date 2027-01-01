package com.sxilverr.unchangedworld.world;

import net.minecraft.block.Block;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.google.common.collect.ImmutableSet;

public final class World164 {

    public static final ImmutableSet<EnumFacing> SIDES = ImmutableSet
        .of(EnumFacing.WEST, EnumFacing.EAST, EnumFacing.NORTH, EnumFacing.SOUTH);

    private World164() {}

    public static Block getBlock(World world, int x, int y, int z) {
        return world.getBlockState(new BlockPos(x, y, z))
            .getBlock();
    }

    public static void setBlock(World world, int x, int y, int z, Block block, int meta, int flags) {
        world.setBlockState(new BlockPos(x, y, z), block.getStateFromMeta(meta), flags);
    }

    public static boolean isAir(World world, int x, int y, int z) {
        return world.isAirBlock(new BlockPos(x, y, z));
    }

    public static int getHeight(World world, int x, int z) {
        return world.getHeight(new BlockPos(x, 0, z))
            .getY();
    }

    public static int getTopSolid(World world, int x, int z) {
        return world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z))
            .getY();
    }

    public static int getLight(World world, EnumSkyBlock type, int x, int y, int z) {
        return world.getLightFor(type, new BlockPos(x, y, z));
    }

    public static BiomeGenBase getBiome(World world, int x, int z) {
        return world.getBiomeGenForCoords(new BlockPos(x, 0, z));
    }
}
