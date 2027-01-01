package com.sxilverr.unchangedworld.mixins;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(StructureVillagePieces.Village.class)
public abstract class VillageMixin {

    @Redirect(
        method = "spawnVillagers",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/passive/EntityVillager;onInitialSpawn(Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/entity/IEntityLivingData;)Lnet/minecraft/entity/IEntityLivingData;"))
    private IEntityLivingData unchangedworld$farmerLike164(EntityVillager villager, DifficultyInstance difficulty,
        IEntityLivingData data) {
        return Generation164.isActive() ? data : villager.onInitialSpawn(difficulty, data);
    }
}
