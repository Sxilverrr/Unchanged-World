package com.sxilverr.unchangedworld.world.biome;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.BiomeManager.BiomeType;

import net.minecraftforge.fml.common.Loader;

public final class ModdedBiomes164 {

    private static final boolean BIOMES_O_PLENTY = Loader.isModLoaded("BiomesOPlenty");
    private static final int VANILLA_IDS = 40;
    private static final int MUTATION_OFFSET = 128;
    private static final int[] MUTATED_VANILLA = { 1, 2, 3, 4, 5, 6, 12, 21, 23, 27, 28, 29, 30, 32, 34, 35, 36, 37, 38,
        39 };
    private static final boolean[] VANILLA = new boolean[256];

    static {
        for (int id = 0; id < VANILLA_IDS; ++id) {
            VANILLA[id] = true;
        }

        for (int id : MUTATED_VANILLA) {
            VANILLA[id + MUTATION_OFFSET] = true;
        }
    }

    private ModdedBiomes164() {}

    public static boolean isVanilla(int biomeId) {
        return biomeId >= 0 && biomeId < VANILLA.length && VANILLA[biomeId];
    }

    public static boolean isModded(BiomeGenBase biome) {
        return biome != null && !isVanilla(biome.biomeID);
    }

    public static Map<BiomeGenBase, Integer> temperateWeights() {
        return weights(BiomeType.DESERT, BiomeType.WARM, BiomeType.COOL);
    }

    public static Map<BiomeGenBase, Integer> snowyWeights() {
        return weights(BiomeType.ICY);
    }

    public static Map<BiomeGenBase, Integer> weights(BiomeType... types) {
        Map<BiomeGenBase, Integer> weights = new LinkedHashMap<BiomeGenBase, Integer>();

        for (BiomeType type : types) {
            add(weights, BiomeManager.getBiomes(type));
        }

        if (BIOMES_O_PLENTY) {
            for (BiomeType type : types) {
                add(weights, BiomesOPlenty164.biomes(type));
            }
        }

        return weights;
    }

    public static List<BiomeGenBase> generating() {
        List<BiomeGenBase> biomes = new ArrayList<BiomeGenBase>();
        biomes.addAll(temperateWeights().keySet());

        for (BiomeGenBase biome : snowyWeights().keySet()) {
            if (!biomes.contains(biome)) {
                biomes.add(biome);
            }
        }

        return biomes;
    }

    public static List<BiomeGenBase> among(Collection<BiomeGenBase> biomes) {
        List<BiomeGenBase> modded = new ArrayList<BiomeGenBase>();

        for (BiomeGenBase biome : biomes) {
            if (isModded(biome) && !modded.contains(biome)) {
                modded.add(biome);
            }
        }

        return modded;
    }

    static BiomeGenBase.Height height(BiomeGenBase biome) {
        BiomeGenBase.Height height = BIOMES_O_PLENTY ? BiomesOPlenty164.height(biome) : null;
        return height != null ? height : new BiomeGenBase.Height(biome.minHeight, biome.maxHeight);
    }

    public static int river(int biomeId, int river) {
        return BIOMES_O_PLENTY ? BiomesOPlenty164.river(BiomeGenBase.getBiome(biomeId), river) : river;
    }

    public static int beach(int biomeId, int beach) {
        return BIOMES_O_PLENTY ? BiomesOPlenty164.beach(BiomeGenBase.getBiome(biomeId), beach) : beach;
    }

    public static boolean excludeBiomesOPlenty(WorldType type, boolean exclude) {
        return BIOMES_O_PLENTY && BiomesOPlenty164.exclude(type, exclude);
    }

    private static void add(Map<BiomeGenBase, Integer> weights, Collection<BiomeEntry> entries) {
        if (entries == null) {
            return;
        }

        for (BiomeEntry entry : entries) {
            if (entry == null || entry.itemWeight <= 0 || !isModded(entry.biome)) {
                continue;
            }

            Integer known = weights.get(entry.biome);

            if (known == null || known < entry.itemWeight) {
                weights.put(entry.biome, entry.itemWeight);
            }
        }
    }
}
