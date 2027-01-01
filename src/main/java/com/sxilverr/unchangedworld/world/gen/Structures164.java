package com.sxilverr.unchangedworld.world.gen;

import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public final class Structures164 {

    public static final List<EnumFacing> HORIZONTALS = Arrays
        .asList(EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.NORTH, EnumFacing.EAST);

    private static final int RED_MUSHROOM_POT = 7;
    private static final EnumFacing[] TORCH_ORDER = { EnumFacing.EAST, EnumFacing.WEST, EnumFacing.SOUTH,
        EnumFacing.NORTH };

    private Structures164() {}

    public static IBlockState defaultState(Block block) {
        return Generation164.isActive() ? block.getStateFromMeta(0) : block.getDefaultState();
    }

    public static IBlockState block(World world, BlockPos pos, IBlockState state) {
        Block block = state.getBlock();

        if (block == Blocks.torch) {
            return torch(world, pos);
        }

        if (block == Blocks.flower_pot) {
            return state.withProperty(BlockFlowerPot.LEGACY_DATA, RED_MUSHROOM_POT);
        }

        if (block == Blocks.tripwire) {
            return block.getStateFromMeta(0);
        }

        if (block == Blocks.furnace) {
            return state.withProperty(BlockFurnace.FACING, openSide(world, pos));
        }

        return state;
    }

    private static IBlockState torch(World world, BlockPos pos) {
        for (EnumFacing facing : TORCH_ORDER) {
            if (world.isSideSolid(pos.offset(facing.getOpposite()), facing, true)) {
                return Blocks.torch.getDefaultState()
                    .withProperty(BlockTorch.FACING, facing);
            }
        }

        return Blocks.torch.getDefaultState();
    }

    public static EnumFacing openSide(World world, BlockPos pos) {
        EnumFacing facing = EnumFacing.SOUTH;

        for (EnumFacing side : new EnumFacing[] { EnumFacing.SOUTH, EnumFacing.NORTH, EnumFacing.EAST,
            EnumFacing.WEST }) {
            if (isOpaque(world, pos.offset(side.getOpposite())) && !isOpaque(world, pos.offset(side))) {
                facing = side;
            }
        }

        return facing;
    }

    private static boolean isOpaque(World world, BlockPos pos) {
        return world.getBlockState(pos)
            .getBlock()
            .isFullBlock();
    }
}
