package com.sxilverr.unchangedworld.mixins;

import net.minecraft.world.gen.structure.StructureVillagePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(StructureVillagePieces.Start.class)
public abstract class VillageStartMixin {

    @ModifyArg(
        method = "<init>(Lnet/minecraft/world/biome/WorldChunkManager;ILjava/util/Random;IILjava/util/List;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/gen/structure/StructureVillagePieces$Start;func_175846_a(Z)V"))
    private boolean unchangedworld$cobblestoneWellLike164(boolean desert) {
        return desert && !Generation164.isActive();
    }
}
