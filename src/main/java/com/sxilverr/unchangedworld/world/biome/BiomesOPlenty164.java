package com.sxilverr.unchangedworld.world.biome;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.BiomeManager.BiomeType;

import biomesoplenty.api.biome.BOPBiome;
import biomesoplenty.api.biome.BOPBiomes;
import biomesoplenty.common.enums.BOPClimates;
import biomesoplenty.common.world.TerrainSettings;

final class BiomesOPlenty164 {

    private static final double MAX_HEIGHT = 100.0D;

    private BiomesOPlenty164() {}

    static List<BiomeEntry> biomes(BiomeType type) {
        List<BiomeEntry> entries = new ArrayList<BiomeEntry>();

        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome instanceof BOPBiome) {
                for (Map.Entry<BOPClimates, Integer> weight : ((BOPBiome) biome).getWeightMap()
                    .entrySet()) {
                    if (weight.getKey().biomeType == type) {
                        entries.add(new BiomeEntry(biome, weight.getValue()));
                    }
                }
            }
        }

        return entries;
    }

    static BiomeGenBase.Height height(BiomeGenBase biome) {
        if (!(biome instanceof BOPBiome)) {
            return null;
        }

        TerrainSettings terrain = ((BOPBiome) biome).terrainSettings;
        return new BiomeGenBase.Height(
            (float) ((Math.min(terrain.avgHeight, MAX_HEIGHT) - 63.75D) / 17.0D),
            (float) (Math.max(0.0D, terrain.variationAbove - 7.0D) / 80.0D));
    }

    static int river(BiomeGenBase biome, int river) {
        if (!(biome instanceof BOPBiome)) {
            return river;
        }

        return !((BOPBiome) biome).canGenerateRivers ? biome.biomeID
            : biome.getEnableSnow() ? BiomeGenBase.frozenRiver.biomeID : river;
    }

    static int beach(BiomeGenBase biome, int beach) {
        if (!(biome instanceof BOPBiome)) {
            return beach;
        }

        int own = ((BOPBiome) biome).getBeachId();
        return own == -1 ? biome.biomeID : own == BiomeGenBase.beach.biomeID ? beach : own;
    }

    static boolean exclude(WorldType type, boolean exclude) {
        boolean excluded = BOPBiomes.excludedDecoratedWorldTypes.remove(type);

        if (exclude) {
            BOPBiomes.excludedDecoratedWorldTypes.add(type);
        }

        return excluded;
    }
}
