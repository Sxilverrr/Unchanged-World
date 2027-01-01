package com.sxilverr.unchangedworld.world;

import net.minecraft.world.World;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderGenerate;

import com.sxilverr.unchangedworld.world.biome.BiomeDecorator164;
import com.sxilverr.unchangedworld.world.biome.BiomeDecoratorIntegrated164;

public class WorldTypeIntegrated164 extends WorldTypeDefault164 {

    public static final String NAME = "integrated_1_6_4";

    public WorldTypeIntegrated164() {
        super(NAME, false);
    }

    @Override
    public boolean climate164() {
        return !this.settings().climate189;
    }

    @Override
    public boolean lighting164() {
        return !this.settings().lighting189;
    }

    @Override
    public WorldChunkManager getChunkManager(World world) {
        return this.settings().layout189 ? new WorldChunkManager(world) : super.getChunkManager(world);
    }

    @Override
    public IChunkProvider getChunkGenerator(World world, String generatorOptions) {
        if (this.settings().terrain189) {
            return new ChunkProviderGenerate(
                world,
                world.getSeed(),
                world.getWorldInfo()
                    .isMapFeaturesEnabled(),
                generatorOptions);
        }

        return super.getChunkGenerator(world, generatorOptions);
    }

    @Override
    protected Settings164 settings() {
        return IntegratedConfig164.settings();
    }

    @Override
    protected BiomeDecorator164 createDecorator() {
        return new BiomeDecoratorIntegrated164(this.settings());
    }
}
