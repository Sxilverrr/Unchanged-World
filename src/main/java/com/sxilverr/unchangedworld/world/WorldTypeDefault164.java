package com.sxilverr.unchangedworld.world;

import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.IChunkProvider;

import com.sxilverr.unchangedworld.world.biome.BiomeDecorator164;
import com.sxilverr.unchangedworld.world.biome.WorldChunkManager164;
import com.sxilverr.unchangedworld.world.gen.ChunkProvider164;

public class WorldTypeDefault164 extends WorldType {

    public static final String NAME = "default_1_6_4";
    public static final String LARGE_NAME = "large_1_6_4";

    private static final int LARGE_BIOME_SIZE = 6;

    public static boolean current;

    private final boolean largeBiomes;

    public WorldTypeDefault164(String name, boolean largeBiomes) {
        super(name);
        this.largeBiomes = largeBiomes;
    }

    public static boolean isClimate164(WorldType type) {
        return type instanceof WorldTypeDefault164 && ((WorldTypeDefault164) type).climate164();
    }

    public static WorldType asStandard(WorldType type) {
        return type instanceof WorldTypeDefault164 ? WorldType.DEFAULT : type;
    }

    public static boolean isLighting164(WorldType type) {
        return type instanceof WorldTypeDefault164 && ((WorldTypeDefault164) type).lighting164();
    }

    public boolean climate164() {
        return true;
    }

    public boolean lighting164() {
        return true;
    }

    @Override
    public WorldChunkManager getChunkManager(World world) {
        return new WorldChunkManager164(world, this.settings());
    }

    @Override
    public IChunkProvider getChunkGenerator(World world, String generatorOptions) {
        return new ChunkProvider164(
            world,
            world.getSeed(),
            world.getWorldInfo()
                .isMapFeaturesEnabled(),
            this.settings(),
            this.createDecorator());
    }

    protected Settings164 settings() {
        Settings164 settings = new Settings164();

        if (this.largeBiomes) {
            settings.biomeSize = LARGE_BIOME_SIZE;
        }

        return settings;
    }

    protected BiomeDecorator164 createDecorator() {
        return new BiomeDecorator164();
    }
}
