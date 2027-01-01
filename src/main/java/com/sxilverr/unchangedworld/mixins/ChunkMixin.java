package com.sxilverr.unchangedworld.mixins;

import java.util.Iterator;

import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sxilverr.unchangedworld.world.World164;
import com.sxilverr.unchangedworld.world.WorldTypeDefault164;

@Mixin(Chunk.class)
public abstract class ChunkMixin {

    @Shadow
    @Final
    private World worldObj;

    @Shadow
    private boolean isTerrainPopulated;

    @Shadow
    @Final
    private boolean[] updateSkylightColumns;

    @Shadow
    private boolean isGapLightingUpdated;

    @Shadow
    @Final
    private ExtendedBlockStorage[] storageArrays;

    @Shadow
    @Final
    private int[] heightMap;

    @Shadow
    private int heightMapMinimum;

    @Shadow
    public abstract int getTopFilledSegment();

    @Shadow
    protected abstract int getBlockLightOpacity(int x, int y, int z);

    private boolean unchangedworld$usesVanillaLighting() {
        return WorldTypeDefault164.isLighting164(
            this.worldObj.getWorldInfo()
                .getTerrainType());
    }

    @Inject(method = "func_150809_p", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$deferLightPopulation(CallbackInfo ci) {
        if (!this.isTerrainPopulated && this.unchangedworld$usesVanillaLighting()) {
            this.isTerrainPopulated = true;
            ci.cancel();
        }
    }

    @Redirect(
        method = { "relightBlock", "recheckGaps" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/EnumFacing$Plane;iterator()Ljava/util/Iterator;",
            remap = false))
    private Iterator<EnumFacing> unchangedworld$relightOrderLike164(EnumFacing.Plane plane) {
        return this.unchangedworld$usesVanillaLighting() ? World164.SIDES.iterator() : plane.iterator();
    }

    @Inject(method = "generateSkylightMap", at = @At("RETURN"))
    private void unchangedworld$generateSkylightMapLike164(CallbackInfo ci) {
        if (!this.unchangedworld$usesVanillaLighting()) {
            return;
        }

        int top = this.getTopFilledSegment();

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                if (!this.worldObj.provider.getHasNoSky()) {
                    int light = 15;
                    int y = top + 16 - 1;

                    do {
                        light -= this.getBlockLightOpacity(x, y, z);

                        if (light > 0) {
                            ExtendedBlockStorage section = this.storageArrays[y >> 4];

                            if (section != null) {
                                section.setExtSkylightValue(x, y & 15, z, light);
                            }
                        }

                        --y;
                    } while (y > 0 && light > 0);
                }

                int height = top + 15;

                if (this.heightMap[z << 4 | x] > height) {
                    while (height > 0 && this.getBlockLightOpacity(x, height - 1, z) == 0) {
                        --height;
                    }

                    this.heightMap[z << 4 | x] = height;
                    this.heightMapMinimum = Math.min(this.heightMapMinimum, height);
                }

                this.updateSkylightColumns[x + z * 16] = true;
            }
        }

        this.isGapLightingUpdated = true;
    }
}
