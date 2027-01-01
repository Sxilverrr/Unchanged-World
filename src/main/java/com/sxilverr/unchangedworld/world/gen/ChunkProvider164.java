package com.sxilverr.unchangedworld.world.gen;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import net.minecraft.world.gen.MapGenRavine;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.ChunkProviderEvent;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Populate.EventType;
import net.minecraftforge.event.terraingen.TerrainGen;

import com.sxilverr.unchangedworld.world.Settings164;
import com.sxilverr.unchangedworld.world.World164;
import com.sxilverr.unchangedworld.world.biome.Biome164;
import com.sxilverr.unchangedworld.world.biome.BiomeDecorator164;
import com.sxilverr.unchangedworld.world.biome.Climate164;
import com.sxilverr.unchangedworld.world.biome.ModdedBiomes164;
import com.sxilverr.unchangedworld.world.biome.SpawnerAnimals164;
import com.sxilverr.unchangedworld.world.gen.feature.WorldGenDungeons164;
import com.sxilverr.unchangedworld.world.gen.feature.WorldGenLakes164;

import net.minecraftforge.fml.common.eventhandler.Event.Result;

public class ChunkProvider164 implements IChunkProvider {

    private static final IBlockState AIR = Blocks.air.getDefaultState();
    private static final IBlockState STONE = Blocks.stone.getDefaultState();
    private static final IBlockState WATER = Blocks.water.getDefaultState();

    private static final List<BiomeGenBase> STRONGHOLD_BIOMES = Arrays.asList(
        BiomeGenBase.desert,
        BiomeGenBase.forest,
        BiomeGenBase.extremeHills,
        BiomeGenBase.swampland,
        BiomeGenBase.taiga,
        BiomeGenBase.icePlains,
        BiomeGenBase.iceMountains,
        BiomeGenBase.desertHills,
        BiomeGenBase.forestHills,
        BiomeGenBase.extremeHillsEdge,
        BiomeGenBase.jungle,
        BiomeGenBase.jungleHills);

    private final World worldObj;
    private final boolean mapFeaturesEnabled;
    private final Random rand;
    private final NoiseGeneratorOctaves noiseGen1;
    private final NoiseGeneratorOctaves noiseGen2;
    private final NoiseGeneratorOctaves noiseGen3;
    private final NoiseGeneratorOctaves noiseGen4;
    private final NoiseGeneratorOctaves noiseGen6;
    private double[] noiseArray;
    private double[] stoneNoise = new double[256];
    private float[] parabolicField;
    private double[] noise1;
    private double[] noise2;
    private double[] noise3;
    private double[] noise6;
    private BiomeGenBase[] biomesForGeneration;
    private final MapGenBase caveGenerator;
    private final MapGenStronghold strongholdGenerator;
    private final MapGenVillage villageGenerator;
    private final MapGenMineshaft mineshaftGenerator;
    private final MapGenScatteredFeature scatteredFeatureGenerator;
    private final StructureOceanMonument monumentGenerator;
    private final MapGenStructure[] structureGenerators;
    private final MapGenBase ravineGenerator;
    private final Settings164 settings;
    private final BiomeDecorator164 decorator;
    private final NoiseGeneratorPerlin stoneNoise189;
    private final int height;

    public ChunkProvider164(World world, long seed, boolean mapFeaturesEnabled, Settings164 settings,
        BiomeDecorator164 decorator) {
        this.worldObj = world;
        this.settings = settings;
        this.height = settings.height();
        this.decorator = decorator;
        this.mapFeaturesEnabled = mapFeaturesEnabled;
        this.rand = new Random(seed);
        this.noiseGen1 = new NoiseGeneratorOctaves(this.rand, 16);
        this.noiseGen2 = new NoiseGeneratorOctaves(this.rand, 16);
        this.noiseGen3 = new NoiseGeneratorOctaves(this.rand, 8);
        this.noiseGen4 = new NoiseGeneratorOctaves(this.rand, 4);
        new NoiseGeneratorOctaves(this.rand, 10);
        this.noiseGen6 = new NoiseGeneratorOctaves(this.rand, 16);
        new NoiseGeneratorOctaves(this.rand, 8);
        this.stoneNoise189 = settings.surfaceRules189 ? new NoiseGeneratorPerlin(this.rand, 4) : null;
        this.caveGenerator = TerrainGen.getModdedMapGen(
            settings.caves189 ? new MapGenCaves() : new MapGenCaves164(),
            InitMapGenEvent.EventType.CAVE);
        this.strongholdGenerator = (MapGenStronghold) TerrainGen
            .getModdedMapGen(new MapGenStronghold(), InitMapGenEvent.EventType.STRONGHOLD);
        this.villageGenerator = (MapGenVillage) TerrainGen
            .getModdedMapGen(new MapGenVillage(), InitMapGenEvent.EventType.VILLAGE);
        this.mineshaftGenerator = (MapGenMineshaft) TerrainGen.getModdedMapGen(
            settings.mineshafts189 ? new MapGenMineshaft()
                : new MapGenMineshaft(Collections.singletonMap("chance", "0.01")),
            InitMapGenEvent.EventType.MINESHAFT);
        this.scatteredFeatureGenerator = (MapGenScatteredFeature) TerrainGen
            .getModdedMapGen(new MapGenScatteredFeature(), InitMapGenEvent.EventType.SCATTERED_FEATURE);
        this.ravineGenerator = TerrainGen.getModdedMapGen(
            settings.ravines189 ? new MapGenRavine() : new MapGenRavine164(),
            InitMapGenEvent.EventType.RAVINE);
        this.monumentGenerator = settings.newBiomes && settings.oceanMonuments
            ? (StructureOceanMonument) TerrainGen
                .getModdedMapGen(new StructureOceanMonument(), InitMapGenEvent.EventType.OCEAN_MONUMENT)
            : null;
        this.structureGenerators = this.monumentGenerator == null
            ? new MapGenStructure[] { this.mineshaftGenerator, this.villageGenerator, this.strongholdGenerator,
                this.scatteredFeatureGenerator }
            : new MapGenStructure[] { this.mineshaftGenerator, this.villageGenerator, this.strongholdGenerator,
                this.scatteredFeatureGenerator, this.monumentGenerator };

        if (!settings.strongholdBiomes189) {
            this.strongholdGenerator.field_151546_e.clear();
            this.strongholdGenerator.field_151546_e.addAll(STRONGHOLD_BIOMES);

            for (BiomeGenBase biome : ModdedBiomes164.generating()) {
                if (biome.minHeight > 0.0F && !BiomeManager.strongHoldBiomesBlackList.contains(biome)) {
                    this.strongholdGenerator.field_151546_e.add(biome);
                }
            }

            for (BiomeGenBase biome : ModdedBiomes164.among(BiomeManager.strongHoldBiomes)) {
                if (!this.strongholdGenerator.field_151546_e.contains(biome)) {
                    this.strongholdGenerator.field_151546_e.add(biome);
                }
            }
        }
    }

    public void generateTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        this.biomesForGeneration = this.worldObj.getWorldChunkManager()
            .getBiomesForGeneration(this.biomesForGeneration, chunkX * 4 - 2, chunkZ * 4 - 2, 10, 10);
        int sizeY = this.height / 8 + 1;
        this.noiseArray = this.initializeNoiseField(this.noiseArray, chunkX * 4, 0, chunkZ * 4, 5, sizeY, 5);

        for (int cx = 0; cx < 4; ++cx) {
            for (int cz = 0; cz < 4; ++cz) {
                for (int cy = 0; cy < sizeY - 1; ++cy) {
                    int i00 = (cx * 5 + cz) * sizeY + cy;
                    int i01 = i00 + sizeY;
                    int i10 = i00 + sizeY * 5;
                    int i11 = i10 + sizeY;
                    double n00 = this.noiseArray[i00];
                    double n01 = this.noiseArray[i01];
                    double n10 = this.noiseArray[i10];
                    double n11 = this.noiseArray[i11];
                    double d00 = (this.noiseArray[i00 + 1] - n00) * 0.125D;
                    double d01 = (this.noiseArray[i01 + 1] - n01) * 0.125D;
                    double d10 = (this.noiseArray[i10 + 1] - n10) * 0.125D;
                    double d11 = (this.noiseArray[i11 + 1] - n11) * 0.125D;

                    for (int dy = 0; dy < 8; ++dy) {
                        int y = cy * 8 + dy;
                        double z0 = n00;
                        double z1 = n01;
                        double dx0 = (n10 - n00) * 0.25D;
                        double dx1 = (n11 - n01) * 0.25D;

                        for (int dx = 0; dx < 4; ++dx) {
                            int index = (dx + cx * 4) << 12 | (cz * 4) << 8 | y;
                            double dz = (z1 - z0) * 0.25D;
                            double density = z0 - dz;

                            for (int dzi = 0; dzi < 4; ++dzi) {
                                primer.setBlockState(index, (density += dz) > 0.0D ? STONE : (y < 63 ? WATER : AIR));
                                index += 256;
                            }

                            z0 += dx0;
                            z1 += dx1;
                        }

                        n00 += d00;
                        n01 += d01;
                        n10 += d10;
                        n11 += d11;
                    }
                }
            }
        }
    }

    public void replaceBlocksForBiome(int chunkX, int chunkZ, ChunkPrimer primer, BiomeGenBase[] biomes) {
        ChunkProviderEvent.ReplaceBiomeBlocks event = new ChunkProviderEvent.ReplaceBiomeBlocks(
            this,
            chunkX,
            chunkZ,
            primer,
            this.worldObj);
        MinecraftForge.EVENT_BUS.post(event);

        if (event.getResult() == Result.DENY) {
            return;
        }

        if (this.settings.surfaceRules189) {
            this.replaceBlocksForBiome189(chunkX, chunkZ, primer, biomes);
            return;
        }

        byte seaLevel = 63;
        double scale = 0.03125D;
        this.stoneNoise = this.noiseGen4.generateNoiseOctaves(
            this.stoneNoise,
            chunkX * 16,
            chunkZ * 16,
            0,
            16,
            16,
            1,
            scale * 2.0D,
            scale * 2.0D,
            scale * 2.0D);

        for (int z = 0; z < 16; ++z) {
            for (int x = 0; x < 16; ++x) {
                Biome164 biome = Biome164.find(biomes[x + z * 16]);

                if (biome == null) {
                    biomes[x + z * 16].genTerrainBlocks(
                        this.worldObj,
                        this.rand,
                        primer,
                        chunkX * 16 + z,
                        chunkZ * 16 + x,
                        this.stoneNoise[z + x * 16]);
                    continue;
                }

                float temperature = biome.temperature;
                double noise = this.stoneNoise[z + x * 16];
                int depth = (int) (noise / 3.0D + 3.0D + this.rand.nextDouble() * 0.25D);
                int remaining = -1;
                boolean stonePatch = this.settings.hillsStonePatches && biomes[x + z * 16] == BiomeGenBase.extremeHills
                    && noise > 1.0D;
                IBlockState columnTop = stonePatch ? STONE : biome.topBlock;
                IBlockState columnFiller = stonePatch ? STONE : biome.fillerBlock;
                IBlockState top = columnTop;
                IBlockState filler = columnFiller;

                for (int y = this.height - 1; y >= 0; --y) {
                    int index = (x * 16 + z) * 256 + y;

                    if (y <= 0 + this.rand.nextInt(5)) {
                        primer.setBlockState(index, Blocks.bedrock.getDefaultState());
                    } else {
                        Block block = primer.getBlockState(index)
                            .getBlock();

                        if (block == Blocks.air) {
                            remaining = -1;
                        } else if (block == Blocks.stone) {
                            if (remaining == -1) {
                                if (depth <= 0) {
                                    top = AIR;
                                    filler = STONE;
                                } else if (y >= seaLevel - 4 && y <= seaLevel + 1) {
                                    top = columnTop;
                                    filler = columnFiller;
                                }

                                if (y < seaLevel && top == AIR) {
                                    top = temperature < 0.15F ? Blocks.ice.getDefaultState() : WATER;
                                }

                                remaining = depth;

                                if (y >= seaLevel - 1) {
                                    primer.setBlockState(index, top);
                                } else if (this.settings.gravelOceanFloor && y < 56 - depth) {
                                    top = AIR;
                                    filler = STONE;
                                    primer.setBlockState(index, Blocks.gravel.getDefaultState());
                                } else {
                                    primer.setBlockState(index, filler);
                                }
                            } else if (remaining > 0) {
                                --remaining;
                                primer.setBlockState(index, filler);

                                if (remaining == 0 && filler.getBlock() == Blocks.sand) {
                                    remaining = this.rand.nextInt(4)
                                        + (this.settings.deepSandstone ? Math.max(0, y - 63) : 0);
                                    filler = Blocks.sandstone.getDefaultState();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void replaceBlocksForBiome189(int chunkX, int chunkZ, ChunkPrimer primer, BiomeGenBase[] biomes) {
        double scale = 0.03125D;
        this.stoneNoise = this.stoneNoise189
            .func_151599_a(this.stoneNoise, chunkX * 16, chunkZ * 16, 16, 16, scale * 2.0D, scale * 2.0D, 1.0D);

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                biomes[z + x * 16].genTerrainBlocks(
                    this.worldObj,
                    this.rand,
                    primer,
                    chunkX * 16 + x,
                    chunkZ * 16 + z,
                    this.stoneNoise[z + x * 16]);
            }
        }
    }

    @Override
    public Chunk provideChunk(BlockPos pos) {
        return this.provideChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    @Override
    public Chunk provideChunk(int chunkX, int chunkZ) {
        this.rand.setSeed((long) chunkX * 341873128712L + (long) chunkZ * 132897987541L);
        ChunkPrimer primer = new ChunkPrimer();
        this.generateTerrain(chunkX, chunkZ, primer);
        this.biomesForGeneration = this.worldObj.getWorldChunkManager()
            .loadBlockGeneratorData(this.biomesForGeneration, chunkX * 16, chunkZ * 16, 16, 16);
        this.replaceBlocksForBiome(chunkX, chunkZ, primer, this.biomesForGeneration);
        this.caveGenerator.generate(this, this.worldObj, chunkX, chunkZ, primer);
        this.ravineGenerator.generate(this, this.worldObj, chunkX, chunkZ, primer);
        this.generateStructures(chunkX, chunkZ, primer);

        Chunk chunk = new Chunk(this.worldObj, primer, chunkX, chunkZ);
        byte[] biomeArray = chunk.getBiomeArray();

        for (int i = 0; i < biomeArray.length; ++i) {
            biomeArray[i] = (byte) this.biomesForGeneration[i].biomeID;
        }

        chunk.generateSkylightMap();
        return chunk;
    }

    private double[] initializeNoiseField(double[] noise, int x, int y, int z, int sizeX, int sizeY, int sizeZ) {
        if (noise == null) {
            noise = new double[sizeX * sizeY * sizeZ];
        }

        if (this.parabolicField == null) {
            this.parabolicField = new float[25];

            for (int ox = -2; ox <= 2; ++ox) {
                for (int oz = -2; oz <= 2; ++oz) {
                    float weight = 10.0F / MathHelper.sqrt_float((float) (ox * ox + oz * oz) + 0.2F);
                    this.parabolicField[ox + 2 + (oz + 2) * 5] = weight;
                }
            }
        }

        double horizontalScale = 684.412D;
        double verticalScale = 684.412D;
        this.noise6 = this.noiseGen6.generateNoiseOctaves(this.noise6, x, z, sizeX, sizeZ, 200.0D, 200.0D, 0.5D);
        this.noise3 = this.noiseGen3.generateNoiseOctaves(
            this.noise3,
            x,
            y,
            z,
            sizeX,
            sizeY,
            sizeZ,
            horizontalScale / 80.0D,
            verticalScale / 160.0D,
            horizontalScale / 80.0D);
        this.noise1 = this.noiseGen1.generateNoiseOctaves(
            this.noise1,
            x,
            y,
            z,
            sizeX,
            sizeY,
            sizeZ,
            horizontalScale,
            verticalScale,
            horizontalScale);
        this.noise2 = this.noiseGen2.generateNoiseOctaves(
            this.noise2,
            x,
            y,
            z,
            sizeX,
            sizeY,
            sizeZ,
            horizontalScale,
            verticalScale,
            horizontalScale);
        int index = 0;
        int index2D = 0;

        for (int ix = 0; ix < sizeX; ++ix) {
            for (int iz = 0; iz < sizeZ; ++iz) {
                float maxSum = 0.0F;
                float minSum = 0.0F;
                float weightSum = 0.0F;
                byte radius = 2;
                Biome164 center = Biome164
                    .get(this.biomesForGeneration[ix + 2 + (iz + 2) * (sizeX + 5)], this.settings.biomeHeights);

                for (int ox = -radius; ox <= radius; ++ox) {
                    for (int oz = -radius; oz <= radius; ++oz) {
                        Biome164 neighbour = Biome164.get(
                            this.biomesForGeneration[ix + ox + 2 + (iz + oz + 2) * (sizeX + 5)],
                            this.settings.biomeHeights);
                        float min = neighbour.minHeight;
                        float max = neighbour.maxHeight;

                        if (this.settings.amplified && min > 0.0F) {
                            min = 1.0F + min * 2.0F;
                            max = 1.0F + max * 4.0F;
                        }

                        float weight = this.parabolicField[ox + 2 + (oz + 2) * 5] / (min + 2.0F);

                        if (neighbour.minHeight > center.minHeight) {
                            weight /= 2.0F;
                        }

                        maxSum += max * weight;
                        minSum += min * weight;
                        weightSum += weight;
                    }
                }

                maxSum /= weightSum;
                minSum /= weightSum;
                maxSum = maxSum * 0.9F + 0.1F;
                minSum = (minSum * 4.0F - 1.0F) / 8.0F;
                double depthNoise = this.noise6[index2D] / 8000.0D;

                if (depthNoise < 0.0D) {
                    depthNoise = -depthNoise * 0.3D;
                }

                depthNoise = depthNoise * 3.0D - 2.0D;

                if (depthNoise < 0.0D) {
                    depthNoise /= 2.0D;

                    if (depthNoise < -1.0D) {
                        depthNoise = -1.0D;
                    }

                    depthNoise /= 1.4D;
                    depthNoise /= 2.0D;
                } else {
                    if (depthNoise > 1.0D) {
                        depthNoise = 1.0D;
                    }

                    depthNoise /= 8.0D;
                }

                ++index2D;

                for (int iy = 0; iy < sizeY; ++iy) {
                    double offset = (double) minSum;
                    double scale = (double) maxSum;
                    offset += depthNoise * 0.2D;
                    offset = offset * 17.0D / 16.0D;
                    double midpoint = 8.5D + offset * 4.0D;
                    double density = 0.0D;
                    double falloff = ((double) iy - midpoint) * 12.0D * 128.0D / 128.0D / scale;

                    if (falloff < 0.0D) {
                        falloff *= 4.0D;
                    }

                    double low = this.noise1[index] / 512.0D;
                    double high = this.noise2[index] / 512.0D;
                    double selector = (this.noise3[index] / 10.0D + 1.0D) / 2.0D;

                    if (selector < 0.0D) {
                        density = low;
                    } else if (selector > 1.0D) {
                        density = high;
                    } else {
                        density = low + (high - low) * selector;
                    }

                    density -= falloff;

                    if (iy > sizeY - 4) {
                        double taper = (double) ((float) (iy - (sizeY - 4)) / 3.0F);
                        density = density * (1.0D - taper) + -10.0D * taper;
                    }

                    noise[index] = density;
                    ++index;
                }
            }
        }

        return noise;
    }

    @Override
    public boolean chunkExists(int chunkX, int chunkZ) {
        return true;
    }

    @Override
    public void populate(IChunkProvider provider, int chunkX, int chunkZ) {
        Settings164 outer = Generation164.swap(this.settings);

        try {
            this.populate164(provider, chunkX, chunkZ);
        } finally {
            Generation164.swap(outer);
        }
    }

    private void populate164(IChunkProvider provider, int chunkX, int chunkZ) {
        BlockFalling.fallInstantly = true;
        int x = chunkX * 16;
        int z = chunkZ * 16;
        BiomeGenBase biome = World164.getBiome(this.worldObj, x + 16, z + 16);
        this.rand.setSeed(this.worldObj.getSeed());
        long xSeed = this.rand.nextLong() / 2L * 2L + 1L;
        long zSeed = this.rand.nextLong() / 2L * 2L + 1L;
        this.rand.setSeed((long) chunkX * xSeed + (long) chunkZ * zSeed ^ this.worldObj.getSeed());
        boolean villageGenerated = false;
        ChunkCoordIntPair chunk = new ChunkCoordIntPair(chunkX, chunkZ);

        MinecraftForge.EVENT_BUS
            .post(new PopulateChunkEvent.Pre(provider, this.worldObj, this.rand, chunkX, chunkZ, villageGenerated));

        if (this.mapFeaturesEnabled) {
            this.mineshaftGenerator.generateStructure(this.worldObj, this.rand, chunk);
            villageGenerated = this.villageGenerator.generateStructure(this.worldObj, this.rand, chunk);
            this.strongholdGenerator.generateStructure(this.worldObj, this.rand, chunk);
            this.scatteredFeatureGenerator.generateStructure(this.worldObj, this.rand, chunk);

            if (this.monumentGenerator != null) {
                this.monumentGenerator.generateStructure(this.worldObj, this.rand, chunk);
            }
        }

        if (biome != BiomeGenBase.desert && biome != BiomeGenBase.desertHills
            && !villageGenerated
            && this.rand.nextInt(4) == 0
            && this.populates(provider, chunkX, chunkZ, villageGenerated, EventType.LAKE)) {
            this.lake(Blocks.water)
                .generate(
                    this.worldObj,
                    this.rand,
                    new BlockPos(
                        x + this.rand.nextInt(16) + 8,
                        this.rand.nextInt(this.height),
                        z + this.rand.nextInt(16) + 8));
        }

        if (this.populates(provider, chunkX, chunkZ, villageGenerated, EventType.LAVA) && !villageGenerated
            && this.rand.nextInt(8) == 0) {
            int px = x + this.rand.nextInt(16) + 8;
            int py = this.rand.nextInt(this.rand.nextInt(this.height - 8) + 8);
            int pz = z + this.rand.nextInt(16) + 8;

            if (py < 63 || this.rand.nextInt(10) == 0) {
                this.lake(Blocks.lava)
                    .generate(this.worldObj, this.rand, new BlockPos(px, py, pz));
            }
        }

        if (this.populates(provider, chunkX, chunkZ, villageGenerated, EventType.DUNGEON)) {
            for (int i = 0; i < 8; ++i) {
                this.dungeon()
                    .generate(
                        this.worldObj,
                        this.rand,
                        new BlockPos(
                            x + this.rand.nextInt(16) + 8,
                            this.rand.nextInt(this.height),
                            z + this.rand.nextInt(16) + 8));
            }
        }

        WorldType type = this.worldObj.getWorldType();
        boolean excluded = ModdedBiomes164.excludeBiomesOPlenty(type, ModdedBiomes164.isVanilla(biome.biomeID));

        try {
            if (Biome164.find(biome) == null) {
                biome.decorate(this.worldObj, this.rand, new BlockPos(x, 0, z));
            } else {
                this.decorator.decorate(this.worldObj, this.rand, biome, x, z);
            }
        } finally {
            ModdedBiomes164.excludeBiomesOPlenty(type, excluded);
        }

        if (this.populates(provider, chunkX, chunkZ, villageGenerated, EventType.ANIMALS)) {
            if (this.settings.animals189) {
                SpawnerAnimals.performWorldGenSpawning(this.worldObj, biome, x + 8, z + 8, 16, 16, this.rand);
            } else {
                SpawnerAnimals164.performWorldGenSpawning(this.worldObj, biome, x + 8, z + 8, 16, 16, this.rand);
            }
        }

        if (this.populates(provider, chunkX, chunkZ, villageGenerated, EventType.ICE)) {
            for (int bx = x + 8; bx < x + 24; ++bx) {
                for (int bz = z + 8; bz < z + 24; ++bz) {
                    BlockPos top = this.worldObj.getPrecipitationHeight(new BlockPos(bx, 0, bz));

                    if (this.canFreeze(top.down())) {
                        this.worldObj.setBlockState(top.down(), Blocks.ice.getDefaultState(), 2);
                    }

                    if (this.canSnow(top)) {
                        this.worldObj.setBlockState(top, Blocks.snow_layer.getDefaultState(), 2);
                    }
                }
            }
        }

        MinecraftForge.EVENT_BUS
            .post(new PopulateChunkEvent.Post(provider, this.worldObj, this.rand, chunkX, chunkZ, villageGenerated));
        BlockFalling.fallInstantly = false;
    }

    @Override
    public boolean populateChunk(IChunkProvider provider, Chunk chunk, int chunkX, int chunkZ) {
        return false;
    }

    private boolean populates(IChunkProvider provider, int chunkX, int chunkZ, boolean village, EventType type) {
        return TerrainGen.populate(provider, this.worldObj, this.rand, chunkX, chunkZ, village, type);
    }

    private WorldGenerator lake(Block block) {
        return this.settings.climate189 ? new WorldGenLakes(block) : new WorldGenLakes164(block);
    }

    private WorldGenerator dungeon() {
        return this.settings.dungeons189 ? new WorldGenDungeons() : new WorldGenDungeons164();
    }

    private boolean canFreeze(BlockPos pos) {
        return this.settings.climate189 ? this.worldObj.canBlockFreezeNoWater(pos)
            : Climate164.canBlockFreeze(this.worldObj, pos);
    }

    private boolean canSnow(BlockPos pos) {
        return this.settings.climate189 ? this.worldObj.canSnowAt(pos, true)
            : Climate164.canSnowAt(this.worldObj, pos);
    }

    @Override
    public boolean saveChunks(boolean saveAll, IProgressUpdate progress) {
        return true;
    }

    @Override
    public void saveExtraData() {}

    @Override
    public boolean unloadQueuedChunks() {
        return false;
    }

    @Override
    public boolean canSave() {
        return true;
    }

    @Override
    public String makeString() {
        return "RandomLevelSource";
    }

    @Override
    public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {
        if (creatureType == EnumCreatureType.MONSTER && this.scatteredFeatureGenerator.func_175798_a(pos)) {
            return this.scatteredFeatureGenerator.getScatteredFeatureSpawnList();
        }

        if (creatureType == EnumCreatureType.MONSTER && this.mapFeaturesEnabled
            && this.monumentGenerator != null
            && this.monumentGenerator.isPositionInStructure(this.worldObj, pos)) {
            return this.monumentGenerator.getScatteredFeatureSpawnList();
        }

        return this.worldObj.getBiomeGenForCoords(pos)
            .getSpawnableList(creatureType);
    }

    @Override
    public BlockPos getStrongholdGen(World world, String structureName, BlockPos pos) {
        if (!"Stronghold".equals(structureName)) {
            return null;
        }

        Settings164 outer = Generation164.swap(this.settings);

        try {
            return this.strongholdGenerator.getClosestStrongholdPos(world, pos);
        } finally {
            Generation164.swap(outer);
        }
    }

    @Override
    public int getLoadedChunkCount() {
        return 0;
    }

    @Override
    public void recreateStructures(Chunk chunk, int chunkX, int chunkZ) {
        this.generateStructures(chunkX, chunkZ, null);
    }

    private void generateStructures(int chunkX, int chunkZ, ChunkPrimer primer) {
        if (!this.mapFeaturesEnabled) {
            return;
        }

        Settings164 outer = Generation164.swap(this.settings);

        try {
            for (MapGenStructure generator : this.structureGenerators) {
                generator.generate(this, this.worldObj, chunkX, chunkZ, primer);
            }
        } finally {
            Generation164.swap(outer);
        }
    }
}
