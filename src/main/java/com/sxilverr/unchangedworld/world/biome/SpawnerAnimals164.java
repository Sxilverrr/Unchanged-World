package com.sxilverr.unchangedworld.world.biome;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLiving.SpawnPlacementType;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.BlockPos;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;


public final class SpawnerAnimals164 {

    private static final float SPAWNING_CHANCE = 0.1F;
    private static final List<SpawnListEntry> DEFAULT = Collections.unmodifiableList(
        Arrays.asList(
            new SpawnListEntry(EntitySheep.class, 12, 4, 4),
            new SpawnListEntry(EntityPig.class, 10, 4, 4),
            new SpawnListEntry(EntityChicken.class, 10, 4, 4),
            new SpawnListEntry(EntityCow.class, 8, 4, 4)));
    @SuppressWarnings("unchecked")
    private static final List<SpawnListEntry>[] TABLE = new List[BiomeGenBase.getBiomeGenArray().length];

    static {
        put(
            Collections.emptyList(),
            BiomeGenBase.ocean,
            BiomeGenBase.frozenOcean,
            BiomeGenBase.river,
            BiomeGenBase.frozenRiver,
            BiomeGenBase.desert,
            BiomeGenBase.desertHills,
            BiomeGenBase.beach);
        put(with(new SpawnListEntry(EntityHorse.class, 5, 2, 6)), BiomeGenBase.plains);
        put(with(new SpawnListEntry(EntityWolf.class, 5, 4, 4)), BiomeGenBase.forest, BiomeGenBase.forestHills);
        put(with(new SpawnListEntry(EntityWolf.class, 8, 4, 4)), BiomeGenBase.taiga, BiomeGenBase.taigaHills);
        put(with(new SpawnListEntry(EntityChicken.class, 10, 4, 4)), BiomeGenBase.jungle, BiomeGenBase.jungleHills);
        put(
            Collections.singletonList(new SpawnListEntry(EntityMooshroom.class, 8, 4, 8)),
            BiomeGenBase.mushroomIsland,
            BiomeGenBase.mushroomIslandShore);
    }

    private SpawnerAnimals164() {}

    private static List<SpawnListEntry> with(SpawnListEntry extra) {
        List<SpawnListEntry> list = new ArrayList<SpawnListEntry>(DEFAULT);
        list.add(extra);
        return Collections.unmodifiableList(list);
    }

    private static void put(List<SpawnListEntry> list, BiomeGenBase... biomes) {
        for (BiomeGenBase biome : biomes) {
            TABLE[biome.biomeID] = list;
        }
    }

    public static List<SpawnListEntry> creatures(BiomeGenBase biome) {
        if (biome != null && Biome164.find(biome) == null) {
            return biome.getSpawnableList(EnumCreatureType.CREATURE);
        }

        List<SpawnListEntry> list = biome == null ? null : TABLE[biome.biomeID];
        return list == null ? DEFAULT : list;
    }

    public static void performWorldGenSpawning(World world, BiomeGenBase biome, int x, int z, int width, int length,
        Random rand) {
        List<SpawnListEntry> list = creatures(biome);

        if (list.isEmpty()) {
            return;
        }

        while (rand.nextFloat() < SPAWNING_CHANCE) {
            SpawnListEntry entry = WeightedRandom.getRandomItem(world.rand, list);
            IEntityLivingData data = null;
            int count = entry.minGroupCount + rand.nextInt(1 + entry.maxGroupCount - entry.minGroupCount);
            int spawnX = x + rand.nextInt(width);
            int spawnZ = z + rand.nextInt(length);
            int centerX = spawnX;
            int centerZ = spawnZ;

            for (int i = 0; i < count; ++i) {
                boolean spawned = false;

                for (int attempt = 0; !spawned && attempt < 4; ++attempt) {
                    BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos(spawnX, 0, spawnZ));

                    if (SpawnerAnimals.canCreatureTypeSpawnAtLocation(SpawnPlacementType.ON_GROUND, world, pos)) {
                        float posX = (float) spawnX + 0.5F;
                        float posY = (float) pos.getY();
                        float posZ = (float) spawnZ + 0.5F;
                        EntityLiving entity;

                        try {
                            entity = (EntityLiving) entry.entityClass.getConstructor(World.class)
                                .newInstance(world);
                        } catch (Exception e) {
                            e.printStackTrace();
                            continue;
                        }

                        entity.setLocationAndAngles(
                            (double) posX,
                            (double) posY,
                            (double) posZ,
                            rand.nextFloat() * 360.0F,
                            0.0F);
                        world.spawnEntityInWorld(entity);
                        data = entity.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entity)), data);
                        spawned = true;
                    }

                    spawnX += rand.nextInt(5) - rand.nextInt(5);

                    for (spawnZ += rand.nextInt(5) - rand.nextInt(5); spawnX < x || spawnX >= x + width
                        || spawnZ < z
                        || spawnZ >= z + width; spawnZ = centerZ + rand.nextInt(5) - rand.nextInt(5)) {
                        spawnX = centerX + rand.nextInt(5) - rand.nextInt(5);
                    }
                }
            }
        }
    }
}
