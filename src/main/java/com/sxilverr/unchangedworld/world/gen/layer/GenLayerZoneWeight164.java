package com.sxilverr.unchangedworld.world.gen.layer;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerZoneWeight164 extends GenLayer {

    private static final int ROLLS = 1000;
    private static final int[] SHARES = { 10, 8, 5, 5 };

    private final GenLayer rolls = GenLayerZoom164.magnify(2300L, new GenLayerRoll164(11L, ROLLS), 2);
    private final double[] starts = new double[SHARES.length];
    private final double[] ends = new double[SHARES.length];

    public GenLayerZoneWeight164(long seed, GenLayer parent, int[] weights) {
        super(seed);
        this.parent = parent;
        double start = 0;
        double end = 0;

        for (int zone = 0; zone < SHARES.length; ++zone) {
            this.starts[zone] = start;
            start += SHARES[zone];
            end += SHARES[zone] * weights[zone];
            this.ends[zone] = end;
        }

        for (int zone = 0; zone < SHARES.length; ++zone) {
            this.ends[zone] = end == 0 ? this.starts[zone] + SHARES[zone] : this.ends[zone] * start / end;
        }
    }

    @Override
    public void initWorldGenSeed(long seed) {
        this.rolls.initWorldGenSeed(seed);
        super.initWorldGenSeed(seed);
    }

    @Override
    public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
        int[] zoneInts = this.parent.getInts(areaX, areaY, areaWidth, areaHeight);
        int[] rollInts = this.rolls.getInts(areaX, areaY, areaWidth, areaHeight);
        int[] out = IntCache.getIntCache(areaWidth * areaHeight);

        for (int i = 0; i < areaWidth * areaHeight; ++i) {
            int zone = zoneInts[i];
            double position = this.starts[zone] + SHARES[zone] * (rollInts[i] + 0.5) / ROLLS;
            int picked = 0;

            while (position >= this.ends[picked]) {
                ++picked;
            }

            out[i] = picked;
        }

        return out;
    }
}
