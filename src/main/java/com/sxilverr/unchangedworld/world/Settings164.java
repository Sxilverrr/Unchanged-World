package com.sxilverr.unchangedworld.world;

import java.util.HashMap;
import java.util.Map;

public final class Settings164 {

    public static final int DEFAULT_BIOME_WEIGHT = 10;

    public boolean layout189;
    public int biomeLayout;
    public boolean terrain189;
    public int biomeHeights;
    public boolean amplified;
    public boolean caves189;
    public boolean ravines189;
    public boolean lighting189;
    public boolean climate189;
    public boolean surfaceRules189;
    public boolean gravelOceanFloor;
    public boolean deepSandstone;
    public boolean hillsStonePatches;
    public boolean animals189;
    public boolean dungeons189;
    public boolean mineshafts189;
    public boolean strongholdBiomes189;
    public boolean chestBooks189;
    public int biomeSize = 4;
    public boolean moddedBiomes = true;
    public int vanillaBiomeWeight = 10;
    public final Map<Integer, Integer> biomeWeights = new HashMap<Integer, Integer>();
    public boolean climateZones;
    public final int[] zoneWeights = { DEFAULT_BIOME_WEIGHT, DEFAULT_BIOME_WEIGHT, DEFAULT_BIOME_WEIGHT,
        DEFAULT_BIOME_WEIGHT };
    public boolean newBiomes;
    public boolean deepOceanIslands = true;
    public boolean oceanMonuments;
    public boolean stoneVariants;
    public boolean flowers189;
    public boolean doubleTallGrass = true;
    public boolean forestDoublePlants;
    public boolean taigaLargeFerns;
    public boolean taigaFerns;
    public boolean taigaMushrooms;
    public boolean swampGrass;
    public boolean swampNoPatches;
    public boolean jungleMelons;
    public boolean gravelPatches;
    public boolean jungleVines = true;
    public boolean forestTrees189;
    public boolean hillsTrees189;
    public boolean snowTrees189;
    public boolean jungleTrees189;

    public int height() {
        return this.amplified ? 256 : 128;
    }
}
