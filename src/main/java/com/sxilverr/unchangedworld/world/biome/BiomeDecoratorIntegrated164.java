package com.sxilverr.unchangedworld.world.biome;

import java.util.Random;

import net.minecraft.block.BlockDoublePlant.EnumPlantType;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockStone;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenDoublePlant;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMelon;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenSand;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.event.terraingen.OreGenEvent.GenerateMinable;
import net.minecraftforge.event.terraingen.TerrainGen;

import com.sxilverr.unchangedworld.world.Settings164;
import com.sxilverr.unchangedworld.world.World164;
import com.sxilverr.unchangedworld.world.gen.feature.WorldGenShrub164;
import com.sxilverr.unchangedworld.world.gen.feature.WorldGenTaiga2164;
import com.sxilverr.unchangedworld.world.gen.feature.WorldGenTrees164;

public class BiomeDecoratorIntegrated164 extends BiomeDecorator164 {

    private static final NoiseGeneratorPerlin PLANT_NOISE = new NoiseGeneratorPerlin(new Random(2345L), 1);
    private static final double FLOWER_FIELD_THRESHOLD = -0.8D;
    private static final IBlockState JUNGLE_LOG = Blocks.log.getStateFromMeta(3);
    private static final IBlockState JUNGLE_LEAVES = Blocks.leaves.getStateFromMeta(3);

    private final Settings164 options;
    private final WorldGenFlowers flowerGen = new WorldGenFlowers(
        Blocks.yellow_flower,
        BlockFlower.EnumFlowerType.DANDELION);
    private final WorldGenDoublePlant doublePlantGen = new WorldGenDoublePlant();
    private final WorldGenerator gravelGen = new WorldGenSand(Blocks.gravel, 6);
    private final WorldGenerator melonGen = new WorldGenMelon();
    private boolean flowerField;

    public BiomeDecoratorIntegrated164(Settings164 options) {
        this.options = options;
    }

    @Override
    protected void decorateBefore() {
        this.flowerField = false;

        switch (this.settings.kind) {
            case PLAINS:
                if (this.options.flowers189) {
                    double noise = PLANT_NOISE.func_151601_a((this.chunkX + 8) / 200.0D, (this.chunkZ + 8) / 200.0D);
                    this.flowerField = noise < FLOWER_FIELD_THRESHOLD;
                }

                if (this.options.doubleTallGrass && !this.flowerField) {
                    this.doublePlants(EnumPlantType.GRASS, 7);
                }

                break;
            case FOREST:
                if (!this.options.forestDoublePlants) {
                    break;
                }

                int patches = this.rand.nextInt(5) - 3;

                for (int i = 0; i < patches; ++i) {
                    int type = this.rand.nextInt(3);
                    this.doublePlantGen.setPlantType(
                        type == 0 ? EnumPlantType.SYRINGA : (type == 1 ? EnumPlantType.ROSE : EnumPlantType.PAEONIA));

                    for (int attempt = 0; attempt < 5 && !this.doublePlant(); ++attempt) {
                        ;
                    }
                }

                break;
            case TAIGA:
                if (this.options.taigaLargeFerns) {
                    this.doublePlants(EnumPlantType.FERN, 7);
                }

                break;
            default:
                break;
        }
    }

    @Override
    protected void decorateAfter() {
        if (this.settings.kind == Decoration164.Kind.JUNGLE && this.options.jungleMelons) {
            int x = this.randX();
            int z = this.randZ();
            int y = this.nextInt(World164.getHeight(this.world, x, z) * 2);
            this.melonGen.generate(this.world, this.rand, new BlockPos(x, y, z));
        }
    }

    @Override
    protected void stoneVariants() {
        if (this.options.stoneVariants) {
            this.stoneVariant(BlockStone.EnumType.DIORITE, GenerateMinable.EventType.DIORITE);
            this.stoneVariant(BlockStone.EnumType.GRANITE, GenerateMinable.EventType.GRANITE);
            this.stoneVariant(BlockStone.EnumType.ANDESITE, GenerateMinable.EventType.ANDESITE);
        }
    }

    private void stoneVariant(BlockStone.EnumType stone, GenerateMinable.EventType type) {
        WorldGenerator generator = new WorldGenMinable(Blocks.stone.getStateFromMeta(stone.getMetadata()), 33);

        if (TerrainGen
            .generateOre(this.world, this.rand, generator, new BlockPos(this.chunkX, 0, this.chunkZ), type)) {
            for (int i = 0; i < 10; ++i) {
                generator.generate(
                    this.world,
                    this.rand,
                    new BlockPos(
                        this.chunkX + this.rand.nextInt(16),
                        this.rand.nextInt(80),
                        this.chunkZ + this.rand.nextInt(16)));
            }
        }
    }

    @Override
    protected int treesPerChunk() {
        if (this.options.hillsTrees189 && this.biome == BiomeGenBase.extremeHillsEdge) {
            return 3;
        }

        return super.treesPerChunk();
    }

    @Override
    protected boolean sandPatches() {
        return this.settings.kind != Decoration164.Kind.SWAMP || !this.options.swampNoPatches;
    }

    @Override
    protected int flowersPerChunk() {
        switch (this.settings.kind) {
            case PLAINS:
                return this.flowerField ? 15 : super.flowersPerChunk();
            case SWAMP:
                return this.options.flowers189 ? 1 : super.flowersPerChunk();
            default:
                return super.flowersPerChunk();
        }
    }

    @Override
    protected int grassPerChunk() {
        switch (this.settings.kind) {
            case PLAINS:
                return this.flowerField ? 5 : super.grassPerChunk();
            case SWAMP:
                return this.options.swampGrass ? 5 : super.grassPerChunk();
            default:
                return super.grassPerChunk();
        }
    }

    @Override
    protected int mushroomsPerChunk() {
        if (this.settings.kind == Decoration164.Kind.TAIGA && this.options.taigaMushrooms) {
            return 1;
        }

        return super.mushroomsPerChunk();
    }

    @Override
    protected WorldGenerator secondSandGen() {
        return this.options.gravelPatches ? this.gravelGen : super.secondSandGen();
    }

    @Override
    protected boolean jungleVines() {
        return this.options.jungleVines;
    }

    @Override
    protected int height() {
        return this.options.height();
    }

    @Override
    protected WorldGenerator getRandomWorldGenForTrees() {
        switch (this.settings.kind) {
            case FOREST:
                if (this.options.forestTrees189) {
                    return this.rand.nextInt(5) != 0 ? this.treesGen : this.forestGen;
                }

                break;
            case HILLS:
                if (this.options.hillsTrees189 && this.rand.nextInt(3) > 0) {
                    return new WorldGenTaiga2164();
                }

                break;
            case SNOW:
                if (this.options.snowTrees189) {
                    return new WorldGenTaiga2164();
                }

                break;
            case JUNGLE:
                if (this.options.jungleTrees189) {
                    return this.rand.nextInt(10) == 0 ? this.bigTree()
                        : (this.rand.nextInt(2) == 0 ? new WorldGenShrub164()
                            : (this.rand.nextInt(3) == 0 ? new WorldGenMegaJungle(
                                false,
                                10,
                                20,
                                JUNGLE_LOG,
                                JUNGLE_LEAVES)
                                : new WorldGenTrees164(4 + this.rand.nextInt(7), 3, true, false)));
                }

                break;
            default:
                break;
        }

        return super.getRandomWorldGenForTrees();
    }

    @Override
    protected void decorateFlowers() {
        if (!this.options.flowers189) {
            super.decorateFlowers();
            return;
        }

        for (int i = 0; i < this.flowersPerChunk(); ++i) {
            int x = this.randX();
            int z = this.randZ();
            BlockPos pos = new BlockPos(x, this.nextInt(World164.getHeight(this.world, x, z) + 32), z);
            BlockFlower.EnumFlowerType type = this.biome.pickRandomFlower(this.rand, pos);
            BlockFlower flower = type.getBlockType()
                .getBlock();

            if (flower.getMaterial() != Material.air) {
                this.flowerGen.setGeneratedBlock(flower, type);
                this.flowerGen.generate(this.world, this.rand, pos);
            }
        }
    }

    @Override
    protected void decorateGrass() {
        for (int i = 0; i < this.grassPerChunk(); ++i) {
            int x = this.randX();
            int z = this.randZ();
            int y = this.nextInt(World164.getHeight(this.world, x, z) * 2);
            this.grassGen()
                .generate(this.world, this.rand, new BlockPos(x, y, z));
        }
    }

    private WorldGenerator grassGen() {
        if (this.settings.kind == Decoration164.Kind.TAIGA && !this.options.taigaFerns) {
            return new WorldGenTallGrass(BlockTallGrass.EnumType.GRASS);
        }

        return this.biome.getRandomWorldGenForGrass(this.rand);
    }

    private void doublePlants(EnumPlantType type, int count) {
        this.doublePlantGen.setPlantType(type);

        for (int i = 0; i < count; ++i) {
            this.doublePlant();
        }
    }

    private boolean doublePlant() {
        int x = this.randX();
        int z = this.randZ();
        int y = this.rand.nextInt(World164.getHeight(this.world, x, z) + 32);
        return this.doublePlantGen.generate(this.world, this.rand, new BlockPos(x, y, z));
    }

    private int nextInt(int bound) {
        return bound <= 1 ? 0 : this.rand.nextInt(bound);
    }
}
