package com.sxilverr.unchangedworld.world.biome;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.BiomeManager.BiomeType;

import cpw.mods.fml.common.Loader;

public final class Highlands164 {

    private static final String MOD_ID = "Highlands";
    private static final String REGISTRY = "fabricator77.multiworld.api.biomeregistry.AdvancedBiomeRegistry";
    private static final String ENTRY = "fabricator77.multiworld.api.biomeregistry.AdvancedBiomeEntry";
    private static final String[] TYPES = { "hot", "warm", "cool", "ice" };

    private static boolean resolved;
    private static Field entries;
    private static Field modName;
    private static Field type;
    private static Field subBiomes;
    private static Field hillsBiomes;
    private static Field riverBiome;

    private Highlands164() {}

    private static synchronized boolean isLoaded() {
        if (!resolved) {
            resolved = true;

            if (Loader.isModLoaded(MOD_ID)) {
                try {
                    Class<?> entry = Class.forName(ENTRY);
                    modName = entry.getField("modName");
                    type = entry.getField("type");
                    subBiomes = entry.getField("subBiomes");
                    hillsBiomes = entry.getField("hillsBiomes");
                    riverBiome = entry.getField("riverBiome");
                    entries = Class.forName(REGISTRY)
                        .getField("biomeEntries");
                } catch (ReflectiveOperationException e) {
                    entries = null;
                }
            }
        }

        return entries != null;
    }

    public static List<BiomeEntry> biomes(BiomeType temperature) {
        List<BiomeEntry> biomes = new ArrayList<BiomeEntry>();

        for (int id = 0, count = entries().length; id < count; ++id) {
            Object entry = entry(id);

            if (entry != null && TYPES[temperature.ordinal()].equals(get(type, entry))) {
                biomes.add((BiomeEntry) entry);
            }
        }

        return biomes;
    }

    public static List<BiomeEntry> subBiomes(int parentId) {
        return children(subBiomes, parentId);
    }

    public static List<BiomeEntry> hills(int parentId) {
        return children(hillsBiomes, parentId);
    }

    public static int river(int parentId) {
        Object entry = entry(parentId);
        Object river = entry == null ? null : get(riverBiome, entry);
        return river instanceof Integer ? (Integer) river : -1;
    }

    private static List<BiomeEntry> children(Field field, int parentId) {
        List<BiomeEntry> children = new ArrayList<BiomeEntry>();
        Object entry = entry(parentId);
        Object array = entry == null ? null : get(field, entry);

        if (array instanceof BiomeEntry[]) {
            for (BiomeEntry child : (BiomeEntry[]) array) {
                if (child != null && child.biome != null && child.itemWeight > 0) {
                    children.add(child);
                }
            }
        }

        return children;
    }

    private static Object entry(int id) {
        Object[] all = entries();
        Object entry = id >= 0 && id < all.length ? all[id] : null;
        return entry instanceof BiomeEntry && MOD_ID.equals(get(modName, entry)) ? entry : null;
    }

    private static Object[] entries() {
        Object all = isLoaded() ? get(entries, null) : null;
        return all instanceof Object[] ? (Object[]) all : new Object[0];
    }

    private static Object get(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException e) {
            return null;
        }
    }
}
