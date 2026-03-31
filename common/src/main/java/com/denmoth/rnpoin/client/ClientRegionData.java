package com.denmoth.rnpoin.client;

import com.denmoth.rnpoin.world.CustomRegionData;

import java.util.HashMap;
import java.util.Map;

public class ClientRegionData {
    private static Map<String, CustomRegionData> customRegions = new HashMap<>();
    private static long worldSeed = 0;

    public static void updateRegions(Map<String, CustomRegionData> data, long seed) {
        customRegions = data;
        worldSeed = seed;
    }

    public static String getCustomName(String microId) {
        CustomRegionData data = customRegions.get(microId);
        return data != null ? data.customName : null;
    }

    public static long getWorldSeed() {
        return worldSeed;
    }
}