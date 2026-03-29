package com.denmoth.rnpoin.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class RegionDataStorage extends SavedData {

    private static final String DATA_NAME = "rnpoin_regions";

    private final Map<Long, CustomRegionData> regions = new HashMap<>();

    public static RegionDataStorage get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                RegionDataStorage::load,
                RegionDataStorage::new,
                DATA_NAME
        );
    }

    public CustomRegionData getRegionData(long zoneId) {
        return regions.get(zoneId);
    }

    public void setRegionData(long zoneId, String newName, int newCount) {
        if (newName == null) {
            regions.remove(zoneId);
        } else {
            regions.put(zoneId, new CustomRegionData(newName, newCount));
        }
        this.setDirty();
    }

    public Map<Long, CustomRegionData> getAllData() {
        return regions;
    }

    public static RegionDataStorage load(CompoundTag nbt) {
        RegionDataStorage storage = new RegionDataStorage();
        if (nbt.contains("regions")) {
            CompoundTag regionsTag = nbt.getCompound("regions");
            for (String key : regionsTag.getAllKeys()) {
                try {
                    long zoneId = Long.parseLong(key);
                    CompoundTag dataTag = regionsTag.getCompound(key);
                    storage.regions.put(zoneId, CustomRegionData.load(dataTag));
                } catch (NumberFormatException ignored) {}
            }
        }
        return storage;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        CompoundTag regionsTag = new CompoundTag();
        for (Map.Entry<Long, CustomRegionData> entry : regions.entrySet()) {
            regionsTag.put(entry.getKey().toString(), entry.getValue().save());
        }
        nbt.put("regions", regionsTag);
        return nbt;
    }
}