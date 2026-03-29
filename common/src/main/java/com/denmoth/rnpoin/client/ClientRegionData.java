package com.denmoth.rnpoin.client;

import com.denmoth.rnpoin.world.CustomRegionData;

import java.util.HashMap;
import java.util.Map;

public class ClientRegionData {
    private static Map<Long, CustomRegionData> customRegions = new HashMap<>();
    private static long worldSeed = 0;

    public static void updateRegions(Map<Long, CustomRegionData> data, long seed) {
        customRegions = data;
        worldSeed = seed;
    }

    public static String getCustomName(long zoneId) {
        CustomRegionData data = customRegions.get(zoneId);
        return data != null ? data.customName : null;
    }

    public static long getWorldSeed() {
        return worldSeed;
    }
}