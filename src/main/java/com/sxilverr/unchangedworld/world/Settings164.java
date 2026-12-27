package com.sxilverr.unchangedworld.world;

import java.util.HashMap;
import java.util.Map;

public final class Settings164 {

    public static final int DEFAULT_BIOME_WEIGHT = 10;

    public boolean layout1710;
    public int biomeLayout;
    public boolean terrain1710;
    public int biomeHeights;
    public boolean amplified;
    public boolean caves1710;
    public boolean ravines1710;
    public boolean lighting1710;
    public boolean climate1710;
    public boolean surfaceRules1710;
    public boolean gravelOceanFloor;
    public boolean deepSandstone;
    public boolean hillsStonePatches;
    public boolean animals1710;
    public boolean dungeons1710;
    public boolean mineshafts1710;
    public boolean strongholdBiomes1710;
    public boolean chestBooks1710;
    public int biomeSize = 4;
    public boolean moddedBiomes = true;
    public int vanillaBiomeWeight = 10;
    public final Map<Integer, Integer> biomeWeights = new HashMap<Integer, Integer>();
    public boolean climateZones;
    public final int[] zoneWeights = { DEFAULT_BIOME_WEIGHT, DEFAULT_BIOME_WEIGHT, DEFAULT_BIOME_WEIGHT,
        DEFAULT_BIOME_WEIGHT };
    public boolean newBiomes;
    public boolean deepOceanIslands = true;
    public boolean flowers1710;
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
    public boolean forestTrees1710;
    public boolean hillsTrees1710;
    public boolean snowTrees1710;
    public boolean jungleTrees1710;

    public int height() {
        return this.amplified ? 256 : 128;
    }
}
