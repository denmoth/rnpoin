package com.denmoth.rnpoin.world;

import net.minecraft.nbt.CompoundTag;

public class CustomRegionData {
    public String customName;
    public int renameCount;

    public CustomRegionData(String name, int count) {
        this.customName = name;
        this.renameCount = count;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", customName);
        tag.putInt("renames", renameCount);
        return tag;
    }

    public static CustomRegionData load(CompoundTag tag) {
        return new CustomRegionData(
            tag.getString("name"),
            tag.getInt("renames")
        );
    }
}