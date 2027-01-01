package com.sxilverr.unchangedworld.world;

import java.io.File;
import java.util.Arrays;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.config.Configuration;

public final class IntegratedConfig164 {

    public static final String CATEGORY = "integrated";
    private static final String BIOMES = "integrated.biomes";
    private static final String WEIGHTS = "integrated.biomes.weights";
    private static final String ZONE_WEIGHTS = "integrated.biomes.zones";
    private static final String SURFACE = "integrated.surface";
    private static final String DECORATION = "integrated.decoration";
    private static final String TREES = "integrated.trees";
    private static final String WEIGHT = "Higher values will make the biome more common. A value of 0 will disable the biome.";
    private static final String NEW_WEIGHT = WEIGHT + " Needs newBiomes.";
    private static final String ZONE_WEIGHT = "Higher values will make the zone more common. A value of 0 will disable the zone.";
    private static final String V164 = "1.6.4";
    private static final String V189 = "1.8.9";
    private static final String[] VERSIONS = { V164, V189 };
    private static final String[] OLD_VERSIONS = { V164, "1.1", "Beta 1.8" };
    private static final String[] BIOME_LAYOUTS = { V164, V189, "1.1", "Beta 1.8" };
    private static final String[] ZONES = { "warm", "temperate", "cool", "cold" };
    private static final String[] BIOME_SIZES = { "0.5x", "1x (Vanilla)", "2x", "4x (Large Biomes)", "8x" };

    private static Configuration config;
    private static Settings164 settings = new Settings164();

    private IntegratedConfig164() {}

    public static Settings164 settings() {
        return settings;
    }

    public static Configuration config() {
        return config;
    }

    public static void load(File file) {
        config = new Configuration(file);
        reload();
    }

    public static void reload() {
        Settings164 loaded = new Settings164();
        config.setCategoryComment(CATEGORY, "Integrated 1.6.4 world type. Changes only affect newly generated chunks.");
        config.setCategoryComment(BIOMES, "Options for the 1.6.4, 1.1 and Beta 1.8 biome layouts.");
        config.setCategoryComment(WEIGHTS, "How common each vanilla biome is.");
        config.setCategoryComment(ZONE_WEIGHTS, "How common each climate zone is. Needs climateZones.");
        config.setCategoryComment(SURFACE, "1.8.9 surface details, used with 1.6.4 surface rules.");
        config.setCategoryComment(DECORATION, "1.8.9 plants added to the 1.6.4 biomes.");
        config.setCategoryComment(TREES, "1.8.9 tree selection for the 1.6.4 biomes.");

        String layout = config.getString("biomeLayout", CATEGORY, V164, "Biome layout.", BIOME_LAYOUTS);
        loaded.layout189 = V189.equals(layout);
        loaded.biomeLayout = Math.max(
            0,
            Arrays.asList(OLD_VERSIONS)
                .indexOf(layout));
        loaded.terrain189 = is189(
            CATEGORY,
            "terrain",
            "Terrain generator. With 1.8.9, only the biome and lighting options will apply.");
        loaded.biomeHeights = Math.max(
            0,
            Arrays.asList(OLD_VERSIONS)
                .indexOf(
                    config
                        .getString("biomeHeights", CATEGORY, V164, "Biome heights for 1.6.4 terrain.", OLD_VERSIONS)));
        loaded.amplified = config.getBoolean("amplified", CATEGORY, false, "Amplified terrain. Needs 1.6.4 terrain.");
        loaded.caves189 = is189(CATEGORY, "caves", "Caves.");
        loaded.ravines189 = is189(CATEGORY, "ravines", "Ravines.");
        loaded.lighting189 = is189(CATEGORY, "lighting", "Chunk lighting rules.");
        loaded.climate189 = is189(
            CATEGORY,
            "climate",
            "Temperatures, snow and ice. 1.8.9 gets colder with height and has no snowy taiga.");
        loaded.surfaceRules189 = is189(
            CATEGORY,
            "surfaceRules",
            "Surface blocks. 1.8.9 has gravel sea floors, deeper sandstone and stone patches on extreme hills.");
        loaded.animals189 = is189(CATEGORY, "animalSpawns", "Animal spawn lists.");
        loaded.dungeons189 = is189(CATEGORY, "dungeons", "Dungeon mobs and loot.");
        loaded.mineshafts189 = is189(CATEGORY, "mineshafts", "Mineshaft frequency. 1.6.4 is more common.");
        loaded.strongholdBiomes189 = is189(CATEGORY, "strongholdBiomes", "Biomes that can hold strongholds.");
        loaded.chestBooks189 = is189(CATEGORY, "chestBooks", "Enchanted books in generated chests.");

        boolean largeBiomes = config.hasKey(BIOMES, "largeBiomes") && config.getCategory(BIOMES)
            .remove("largeBiomes")
            .getBoolean(false);
        int biomeSize = Arrays.asList(BIOME_SIZES)
            .indexOf(
                config.getString(
                    "biomeSize",
                    BIOMES,
                    BIOME_SIZES[largeBiomes ? 3 : 1],
                    "Biome width compared to vanilla.",
                    BIOME_SIZES));
        loaded.biomeSize = (biomeSize < 0 ? 1 : biomeSize) + 3;
        loaded.moddedBiomes = config.getBoolean("moddedBiomes", BIOMES, true, "Biomes from other mods.");
        loaded.vanillaBiomeWeight = config.getInt(
            "vanillaBiomeWeight",
            BIOMES,
            10,
            1,
            1000,
            "Weight of each vanilla biome against modded biome weights.");
        loaded.climateZones = config.getBoolean(
            "climateZones",
            BIOMES,
            false,
            "Warm, temperate, cool, and cold climate zones. 1.6.4 layout only.");
        loaded.newBiomes = config.getBoolean(
            "newBiomes",
            BIOMES,
            false,
            "1.8.9 biomes such as savanna, mesa, birch forest, deep oceans, etc. 1.6.4 layout only.");
        loaded.deepOceanIslands = config
            .getBoolean("deepOceanIslands", BIOMES, true, "Tiny islands inside deep oceans. Needs newBiomes.");
        loaded.oceanMonuments = config
            .getBoolean("oceanMonuments", BIOMES, true, "Ocean monuments in deep oceans. Needs newBiomes.");

        weight(loaded, "desert", BiomeGenBase.desert, WEIGHT);
        weight(loaded, "forest", BiomeGenBase.forest, WEIGHT);
        weight(loaded, "extremeHills", BiomeGenBase.extremeHills, WEIGHT);
        weight(loaded, "swampland", BiomeGenBase.swampland, WEIGHT);
        weight(loaded, "plains", BiomeGenBase.plains, WEIGHT);
        weight(loaded, "taiga", BiomeGenBase.taiga, WEIGHT);
        weight(loaded, "jungle", BiomeGenBase.jungle, WEIGHT);
        weight(loaded, "icePlains", BiomeGenBase.icePlains, WEIGHT);
        weight(loaded, "savanna", BiomeGenBase.savanna, NEW_WEIGHT);
        weight(loaded, "mesa", BiomeGenBase.mesaPlateau, NEW_WEIGHT);
        weight(loaded, "roofedForest", BiomeGenBase.roofedForest, NEW_WEIGHT);
        weight(loaded, "birchForest", BiomeGenBase.birchForest, NEW_WEIGHT);
        weight(loaded, "megaTaiga", BiomeGenBase.megaTaiga, NEW_WEIGHT);
        weight(loaded, "coldTaiga", BiomeGenBase.coldTaiga, NEW_WEIGHT);

        for (int i = 0; i < ZONES.length; ++i) {
            loaded.zoneWeights[i] = config
                .getInt(ZONES[i], ZONE_WEIGHTS, Settings164.DEFAULT_BIOME_WEIGHT, 0, 1000, ZONE_WEIGHT);
        }

        loaded.gravelOceanFloor = config.getBoolean("gravelOceanFloor", SURFACE, false, "Gravel under deep water.");
        loaded.deepSandstone = config.getBoolean("deepSandstone", SURFACE, false, "Deeper sandstone under sand.");
        loaded.hillsStonePatches = config
            .getBoolean("hillsStonePatches", SURFACE, false, "Bare stone patches on extreme hills.");
        loaded.stoneVariants = config
            .getBoolean("stoneVariants", SURFACE, false, "Granite, diorite and andesite underground.");

        loaded.flowers189 = config
            .getBoolean("flowers", DECORATION, true, "1.8.9 flowers: tulips, orchids, daisies and poppies.");
        boolean plainsDoubleGrass = !config.hasKey(DECORATION, "plainsDoubleGrass") || config.getCategory(DECORATION)
            .remove("plainsDoubleGrass")
            .getBoolean(true);
        loaded.doubleTallGrass = config
            .getBoolean("doubleTallGrass", DECORATION, plainsDoubleGrass, "Allow double tall grass to generate.");
        loaded.forestDoublePlants = config
            .getBoolean("forestDoublePlants", DECORATION, true, "Lilacs, rose bushes and peonies in forests.");
        loaded.taigaLargeFerns = config.getBoolean("taigaLargeFerns", DECORATION, true, "Large ferns in taigas.");
        loaded.taigaFerns = config.getBoolean("taigaFerns", DECORATION, true, "Ferns instead of most grass in taigas.");
        loaded.taigaMushrooms = config.getBoolean("taigaMushrooms", DECORATION, true, "Mushrooms in taigas.");
        loaded.swampGrass = config.getBoolean("swampGrass", DECORATION, true, "More grass in swamps.");
        loaded.swampNoPatches = config
            .getBoolean("swampNoPatches", DECORATION, false, "No sand or gravel patches in swamps.");
        loaded.jungleMelons = config.getBoolean("jungleMelons", DECORATION, true, "Melons in jungles.");
        loaded.gravelPatches = config.getBoolean("gravelPatches", DECORATION, true, "Gravel patches on shores.");
        loaded.jungleVines = config.getBoolean("jungleVines", DECORATION, true, "Extra vines in jungles.");

        loaded.forestTrees189 = config.getBoolean("forest", TREES, false, "1.8.9 forest trees: no big oaks.");
        loaded.hillsTrees189 = config.getBoolean(
            "hills",
            TREES,
            false,
            "1.8.9 extreme hills trees: mostly spruce, and trees on the hill edges.");
        loaded.snowTrees189 = config
            .getBoolean("snow", TREES, false, "Spruce instead of oak in ice plains and ice mountains.");
        loaded.jungleTrees189 = config.getBoolean("jungle", TREES, false, "1.8.9 jungle trees.");

        if (config.hasChanged()) {
            config.save();
        }

        settings = loaded;
    }

    private static void weight(Settings164 loaded, String name, BiomeGenBase biome, String comment) {
        loaded.biomeWeights
            .put(biome.biomeID, config.getInt(name, WEIGHTS, Settings164.DEFAULT_BIOME_WEIGHT, 0, 1000, comment));
    }

    private static boolean is189(String category, String name, String comment) {
        return V189.equals(config.getString(name, category, V164, comment, VERSIONS));
    }
}
