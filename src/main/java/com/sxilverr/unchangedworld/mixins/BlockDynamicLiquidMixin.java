package com.sxilverr.unchangedworld.mixins;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.google.common.base.Predicates;
import com.google.common.collect.Sets;
import com.sxilverr.unchangedworld.world.World164;
import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(BlockDynamicLiquid.class)
public abstract class BlockDynamicLiquidMixin {

    private static final int unchangedworld$NO_ROUTE = 1000;

    private final Set<EnumFacing> unchangedworld$sharedFlow = EnumSet.noneOf(EnumFacing.class);

    @Shadow
    private Set<EnumFacing> getPossibleFlowDirections(World world, BlockPos pos) {
        throw new AssertionError();
    }

    @Shadow
    private int func_176374_a(World world, BlockPos pos, int distance, EnumFacing from) {
        throw new AssertionError();
    }

    @Shadow
    private boolean isBlocked(World world, BlockPos pos, IBlockState state) {
        throw new AssertionError();
    }

    @Redirect(
        method = "updateTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockDynamicLiquid;getPossibleFlowDirections(Lnet/minecraft/world/World;Lnet/minecraft/util/BlockPos;)Ljava/util/Set;"))
    private Set<EnumFacing> unchangedworld$flowLike164(BlockDynamicLiquid liquid, World world, BlockPos pos) {
        Set<EnumFacing> directions = this.getPossibleFlowDirections(world, pos);

        if (!Generation164.isActive()) {
            return directions;
        }

        this.unchangedworld$sharedFlow.clear();
        this.unchangedworld$sharedFlow
            .addAll(this.unchangedworld$hasRoute(world, pos, directions) ? directions : World164.SIDES);
        return Sets.filter(World164.SIDES, Predicates.in(this.unchangedworld$sharedFlow));
    }

    private boolean unchangedworld$hasRoute(World world, BlockPos pos, Set<EnumFacing> directions) {
        if (directions.isEmpty()) {
            return false;
        }

        EnumFacing facing = directions.iterator()
            .next();
        BlockPos side = pos.offset(facing);
        return !this.isBlocked(world, side.down(), world.getBlockState(side.down()))
            || this.func_176374_a(world, side, 1, facing.getOpposite()) < unchangedworld$NO_ROUTE;
    }
}
