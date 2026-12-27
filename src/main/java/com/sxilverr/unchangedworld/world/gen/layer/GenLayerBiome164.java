package com.sxilverr.unchangedworld.world.gen.layer;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraftforge.common.BiomeManager.BiomeType;

import com.sxilverr.unchangedworld.world.Settings164;
import com.sxilverr.unchangedworld.world.biome.ModdedBiomes164;

public class GenLayerBiome164 extends GenLayer {

    static final int WARM = 0;
    static final int TEMPERATE = 1;
    static final int COOL = 2;
    static final int COLD = 3;

    private static final BiomeGenBase[] ALLOWED_BIOMES = { BiomeGenBase.desert, BiomeGenBase.forest,
        BiomeGenBase.extremeHills, BiomeGenBase.swampland, BiomeGenBase.plains, BiomeGenBase.taiga,
        BiomeGenBase.jungle };
    private final GenLayer zones;
    private final GenLayer dryness;
    private final boolean newBiomes;
    private final Pool temperatePool;
    private final Pool snowyPool;
    private final Pool[][] zonePools = new Pool[4][];

    public GenLayerBiome164(long seed, GenLayer parent, GenLayer zones, GenLayer dryness, Settings164 settings,
        boolean newBiomes, boolean layout164) {
        super(seed);
        this.parent = parent;
        this.zones = zones;
        this.dryness = dryness;
        this.newBiomes = newBiomes;
        BiomeGenBase[] allowed = layout164 ? ALLOWED_BIOMES : Arrays.copyOf(ALLOWED_BIOMES, ALLOWED_BIOMES.length - 1);
        BiomeGenBase[] snowy = new BiomeGenBase[allowed.length];

        for (int i = 0; i < snowy.length; ++i) {
            snowy[i] = layout164 && allowed[i] == BiomeGenBase.taiga ? BiomeGenBase.taiga : BiomeGenBase.icePlains;
        }

        Map<BiomeGenBase, Integer> none = Collections.emptyMap();
        this.temperatePool = new Pool(
            with(
                newBiomes,
                allowed,
                BiomeGenBase.savanna,
                BiomeGenBase.mesaPlateau,
                BiomeGenBase.roofedForest,
                BiomeGenBase.birchForest,
                BiomeGenBase.megaTaiga),
            settings.moddedBiomes ? ModdedBiomes164.temperateWeights() : none,
            settings);
        this.snowyPool = new Pool(
            with(newBiomes, snowy, BiomeGenBase.coldTaiga),
            settings.moddedBiomes ? ModdedBiomes164.snowyWeights() : none,
            settings);

        if (zones != null) {
            this.zonePools[WARM] = zone(
                settings.moddedBiomes ? ModdedBiomes164.weights(BiomeType.DESERT) : none,
                settings,
                new BiomeGenBase[] { BiomeGenBase.jungle, BiomeGenBase.jungle, BiomeGenBase.swampland },
                with(
                    newBiomes,
                    new BiomeGenBase[] { BiomeGenBase.desert, BiomeGenBase.plains },
                    BiomeGenBase.savanna,
                    BiomeGenBase.mesaPlateau));
            this.zonePools[TEMPERATE] = zone(
                settings.moddedBiomes ? ModdedBiomes164.weights(BiomeType.WARM) : none,
                settings,
                with(
                    newBiomes,
                    new BiomeGenBase[] { BiomeGenBase.forest, BiomeGenBase.forest, BiomeGenBase.swampland },
                    BiomeGenBase.roofedForest,
                    BiomeGenBase.birchForest),
                new BiomeGenBase[] { BiomeGenBase.plains, BiomeGenBase.extremeHills });
            this.zonePools[COOL] = zone(
                settings.moddedBiomes ? ModdedBiomes164.weights(BiomeType.COOL) : none,
                settings,
                with(newBiomes, new BiomeGenBase[] { BiomeGenBase.taiga, BiomeGenBase.forest }, BiomeGenBase.megaTaiga),
                new BiomeGenBase[] { BiomeGenBase.taiga, BiomeGenBase.extremeHills });
            this.zonePools[COLD] = zone(
                settings.moddedBiomes ? ModdedBiomes164.weights(BiomeType.ICY) : none,
                settings,
                with(
                    newBiomes,
                    new BiomeGenBase[] { BiomeGenBase.icePlains, BiomeGenBase.taiga },
                    BiomeGenBase.coldTaiga),
                new BiomeGenBase[] { BiomeGenBase.icePlains });
        }
    }

    private static BiomeGenBase[] with(boolean add, BiomeGenBase[] biomes, BiomeGenBase... extra) {
        if (!add) {
            return biomes;
        }

        BiomeGenBase[] all = Arrays.copyOf(biomes, biomes.length + extra.length);
        System.arraycopy(extra, 0, all, biomes.length, extra.length);
        return all;
    }

    private static Pool[] zone(Map<BiomeGenBase, Integer> modded, Settings164 settings, BiomeGenBase[] wet,
        BiomeGenBase[] dry) {
        Map<BiomeGenBase, Integer> wetModded = new LinkedHashMap<BiomeGenBase, Integer>(modded);
        Map<BiomeGenBase, Integer> dryModded = new LinkedHashMap<BiomeGenBase, Integer>(modded);
        wetModded.keySet()
            .removeIf(biome -> biome.rainfall < 0.5F);
        dryModded.keySet()
            .removeIf(biome -> biome.rainfall >= 0.5F);
        Pool wetPool = new Pool(wet, wetModded, settings);
        Pool dryPool = new Pool(dry, dryModded, settings);
        return new Pool[] { wetPool.empty ? dryPool : wetPool, dryPool.empty ? wetPool : dryPool };
    }

    @Override
    public void initWorldGenSeed(long seed) {
        if (this.zones != null) {
            this.zones.initWorldGenSeed(seed);
            this.dryness.initWorldGenSeed(seed);
        }

        super.initWorldGenSeed(seed);
    }

    @Override
    public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
        int[] parentInts = this.parent.getInts(areaX, areaY, areaWidth, areaHeight);
        int[] zoneInts = this.zones == null ? null : this.zones.getInts(areaX, areaY, areaWidth, areaHeight);
        int[] dryInts = this.zones == null ? null : this.dryness.getInts(areaX, areaY, areaWidth, areaHeight);
        int[] out = IntCache.getIntCache(areaWidth * areaHeight);

        for (int y = 0; y < areaHeight; ++y) {
            for (int x = 0; x < areaWidth; ++x) {
                int i = x + y * areaWidth;
                this.initChunkSeed(x + areaX, y + areaY);
                int value = parentInts[i];

                if (value == 0 || value == BiomeGenBase.mushroomIsland.biomeID
                    || value == BiomeGenBase.deepOcean.biomeID) {
                    out[i] = value;
                } else {
                    Pool pool = zoneInts != null ? this.zonePools[zoneInts[i]][dryInts[i]]
                        : value == 1 ? this.temperatePool : this.snowyPool;
                    int biome = pool.pick(this.nextInt(pool.totalWeight));

                    if (biome == BiomeGenBase.mesaPlateau.biomeID && this.nextInt(3) == 0) {
                        biome = BiomeGenBase.mesaPlateau_F.biomeID;
                    }

                    out[i] = this.newBiomes && this.nextInt(29) == 0
                        && biome < 128
                        && ModdedBiomes164.isVanilla(biome + 128) ? biome + 128 : biome;
                }
            }
        }

        return out;
    }

    private static final class Pool {

        private final int[] ids;
        private final int[] weights;
        private final int totalWeight;
        private final boolean empty;

        private Pool(BiomeGenBase[] vanilla, Map<BiomeGenBase, Integer> modded, Settings164 settings) {
            int size = vanilla.length + modded.size();
            this.ids = new int[size];
            this.weights = new int[size];
            int index = 0;

            for (BiomeGenBase biome : vanilla) {
                this.ids[index] = biome.biomeID;
                this.weights[index++] = settings.vanillaBiomeWeight
                    * settings.biomeWeights.getOrDefault(biome.biomeID, Settings164.DEFAULT_BIOME_WEIGHT);
            }

            for (Map.Entry<BiomeGenBase, Integer> entry : modded.entrySet()) {
                this.ids[index] = entry.getKey().biomeID;
                this.weights[index++] = entry.getValue() * Settings164.DEFAULT_BIOME_WEIGHT;
            }

            int divisor = 0;

            for (int weight : this.weights) {
                divisor = gcd(divisor, weight);
            }

            this.empty = divisor == 0;

            if (this.empty) {
                Arrays.fill(this.weights, 1);
                divisor = 1;
            }

            int total = 0;

            for (int i = 0; i < size; ++i) {
                this.weights[i] /= divisor;
                total += this.weights[i];
            }

            this.totalWeight = total;
        }

        private int pick(int roll) {
            for (int i = 0; i < this.ids.length; ++i) {
                roll -= this.weights[i];

                if (roll < 0) {
                    return this.ids[i];
                }
            }

            return this.ids[this.ids.length - 1];
        }

        private static int gcd(int a, int b) {
            return b == 0 ? a : gcd(b, a % b);
        }
    }
}
