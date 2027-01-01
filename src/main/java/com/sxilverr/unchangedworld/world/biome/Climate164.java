package com.sxilverr.unchangedworld.world.biome;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;


public final class Climate164 {

    private Climate164() {}

    public static boolean canBlockFreeze(World world, BlockPos pos) {
        if (!isCold(world, pos)) {
            return false;
        }

        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        return (block == Blocks.water || block == Blocks.flowing_water) && state.getValue(BlockLiquid.LEVEL) == 0;
    }

    public static boolean canSnowAt(World world, BlockPos pos) {
        if (!isCold(world, pos)) {
            return false;
        }

        Block below = world.getBlockState(pos.down())
            .getBlock();
        return world.getBlockState(pos)
            .getBlock() == Blocks.air && Blocks.snow_layer.canPlaceBlockAt(world, pos)
            && below != Blocks.air
            && below != Blocks.ice
            && below.getMaterial()
                .blocksMovement();
    }

    private static boolean isCold(World world, BlockPos pos) {
        return Biome164.get(world.getBiomeGenForCoords(pos)).temperature <= 0.15F && pos.getY() >= 0
            && pos.getY() < 256
            && world.getLightFor(EnumSkyBlock.BLOCK, pos) < 10;
    }
}
