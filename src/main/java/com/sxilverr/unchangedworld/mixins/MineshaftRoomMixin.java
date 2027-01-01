package com.sxilverr.unchangedworld.mixins;

import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureMineshaftPieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sxilverr.unchangedworld.world.gen.Generation164;

@Mixin(StructureMineshaftPieces.Room.class)
public abstract class MineshaftRoomMixin {

    @Inject(method = "func_181138_a", at = @At("HEAD"), cancellable = true)
    private void unchangedworld$keepOpeningsLike164(int x, int y, int z, CallbackInfo ci) {
        if (Generation164.isActive()) {
            ((StructureComponent) (Object) this).getBoundingBox()
                .offset(x, y, z);
            ci.cancel();
        }
    }
}
