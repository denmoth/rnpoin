package com.denmoth.rnpoin.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class RegionDataStorage extends SavedData {

    private static final String DATA_NAME = "rnpoin_regions";

    private final Map<String, CustomRegionData> regions = new HashMap<>();

    public static RegionDataStorage get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                RegionDataStorage::load,
                RegionDataStorage::new,
                DATA_NAME
        );
    }

    public CustomRegionData getRegionData(String microId) {
        return regions.get(microId);
    }

    public void setRegionData(String microId, String newName, int newCount) {
        if (newName == null) {
            regions.remove(microId);
        } else {
            regions.put(microId, new CustomRegionData(newName, newCount));
        }
        this.setDirty();
    }

    public Map<String, CustomRegionData> getAllData() {
        return regions;
    }

    public static RegionDataStorage load(CompoundTag nbt) {
        RegionDataStorage storage = new RegionDataStorage();
        if (nbt.contains("regions")) {
            CompoundTag regionsTag = nbt.getCompound("regions");
            for (String key : regionsTag.getAllKeys()) {
                CompoundTag dataTag = regionsTag.getCompound(key);
                storage.regions.put(key, CustomRegionData.load(dataTag));
            }
        }
        return storage;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        CompoundTag regionsTag = new CompoundTag();
        for (Map.Entry<String, CustomRegionData> entry : regions.entrySet()) {
            regionsTag.put(entry.getKey(), entry.getValue().save());
        }
        nbt.put("regions", regionsTag);
        return nbt;
    }
}