package com.denmoth.rnpoin.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class NameConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("rnpoin_names.json");

    public static NameData data;

    public static class NameData {
        public int stability_ticks = 20;
        public float hud_horizontal_percent = 50.0f;
        public float hud_vertical_percent = 25.0f;
        public float hud_scale = 2.0f;
        public boolean hud_enabled = true;

        public Map<String, List<String>> adjectives = new HashMap<>();
        public Map<String, List<String>> resource_adjectives = new HashMap<>();
        public Map<String, List<String>> nouns = new HashMap<>();
        public List<String> generic_prefixes = new ArrayList<>();
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                Reader reader = Files.newBufferedReader(CONFIG_PATH);
                data = GSON.fromJson(reader, NameData.class);
                reader.close();

                if (data == null) {
                    generateDefault();
                } else {
                    validateAndFillMissing();
                    save();
                }
            } else {
                generateDefault();
            }
        } catch (Exception e) {
            e.printStackTrace();
            generateDefault();
        }
    }

    private static void validateAndFillMissing() {
        if (data.adjectives == null) data.adjectives = new HashMap<>();
        if (data.resource_adjectives == null) data.resource_adjectives = new HashMap<>();
        if (data.nouns == null) data.nouns = new HashMap<>();
        if (data.generic_prefixes == null) data.generic_prefixes = new ArrayList<>();

        // TODO: Add more aggressive checks here if needed in future versions
    }

    private static void generateDefault() {
        data = new NameData();
        data.stability_ticks = 20;
        data.hud_horizontal_percent = 50.0f;
        data.hud_vertical_percent = 25.0f;
        data.hud_scale = 2.0f;
        data.hud_enabled = true;

        data.adjectives.put("generic", Arrays.asList("Great", "Lesser", "Old", "New", "High", "Far"));
        data.adjectives.put("forest", Arrays.asList("Whispering", "Dark", "Emerald", "Mossy", "Silent", "Dense"));
        data.adjectives.put("mountain", Arrays.asList("Jagged", "Windy", "Cloud", "Frosty", "Majestic", "Cold"));
        data.adjectives.put("desert", Arrays.asList("Scorched", "Burning", "Dusty", "Endless", "Dry"));
        data.adjectives.put("swamp", Arrays.asList("Murky", "Fetid", "Gloomy", "Sinking", "Dank"));

        data.resource_adjectives.put("generic", Arrays.asList("Rich", "Barren", "Fertile", "Stony"));
        data.resource_adjectives.put("forest", Arrays.asList("Timber", "Lumber", "Wood", "Oak", "Birch", "Game"));
        data.resource_adjectives.put("mountain", Arrays.asList("Iron", "Coal", "Stone", "Granite", "Emerald", "Gold", "Copper"));
        data.resource_adjectives.put("desert", Arrays.asList("Sand", "Gold", "Cactus", "Oil", "Salt"));
        data.resource_adjectives.put("swamp", Arrays.asList("Peat", "Slime", "Mud", "Reed"));
        data.resource_adjectives.put("ocean", Arrays.asList("Coral", "Pearl", "Fish", "Salt"));

        data.nouns.put("generic", Arrays.asList("Lands", "Expanse", "Region", "Territory"));
        data.nouns.put("forest", Arrays.asList("Woods", "Forest", "Grove", "Thicket", "Canopy"));
        data.nouns.put("mountain", Arrays.asList("Peaks", "Mountains", "Cliffs", "Highlands", "Summit", "Crags"));
        data.nouns.put("desert", Arrays.asList("Sands", "Desert", "Wastes", "Dunes", "Barrens"));
        data.nouns.put("swamp", Arrays.asList("Swamp", "Bog", "Marsh", "Mire", "Fen"));
        data.nouns.put("ocean", Arrays.asList("Ocean", "Sea", "Depths", "Waters"));

        data.generic_prefixes = Arrays.asList("West", "East", "North", "South", "Upper", "Lower");

        save();
    }

    public static void save() {
        try {
            Writer writer = Files.newBufferedWriter(CONFIG_PATH);
            GSON.toJson(data, writer);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}