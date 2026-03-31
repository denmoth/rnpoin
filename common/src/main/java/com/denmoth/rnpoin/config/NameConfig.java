package com.denmoth.rnpoin.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class NameConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = com.denmoth.rnpoin.platform.Services.PLATFORM.getConfigDir().resolve("rnpoin_names.json");

    public static NameData data;

    public static class NameData {
        public int stability_ticks = 20;
        public float hud_horizontal_percent = 50.0f;
        public float hud_vertical_percent = 25.0f;
        public float hud_scale = 2.0f;
        public boolean hud_enabled = true;
        public boolean hud_always_on = false;
        public boolean show_title_on_enter = false;
        public boolean show_actionbar_always = false;
        public String title_color = "#FFD700";
        public String subtitle_color = "#AAAAAA";
        public int max_renames_per_region = -1; // -1 = infinite, 0 = disabled, >0 = limit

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
        data.hud_always_on = false;
        data.show_title_on_enter = false;
        data.show_actionbar_always = false;
        data.title_color = "#FFD700";
        data.subtitle_color = "#AAAAAA";
        data.max_renames_per_region = -1;

        data.adjectives.put("generic", Arrays.asList("rnpoin.word.adj.great", "rnpoin.word.adj.lesser", "rnpoin.word.adj.old", "rnpoin.word.adj.new", "rnpoin.word.adj.high", "rnpoin.word.adj.far"));
        data.adjectives.put("forest", Arrays.asList("rnpoin.word.adj.whispering", "rnpoin.word.adj.dark", "rnpoin.word.adj.emerald", "rnpoin.word.adj.mossy", "rnpoin.word.adj.silent", "rnpoin.word.adj.dense"));
        data.adjectives.put("mountain", Arrays.asList("rnpoin.word.adj.jagged", "rnpoin.word.adj.windy", "rnpoin.word.adj.cloud", "rnpoin.word.adj.frosty", "rnpoin.word.adj.majestic", "rnpoin.word.adj.cold"));
        data.adjectives.put("desert", Arrays.asList("rnpoin.word.adj.scorched", "rnpoin.word.adj.burning", "rnpoin.word.adj.dusty", "rnpoin.word.adj.endless", "rnpoin.word.adj.dry"));
        data.adjectives.put("swamp", Arrays.asList("rnpoin.word.adj.murky", "rnpoin.word.adj.fetid", "rnpoin.word.adj.gloomy", "rnpoin.word.adj.sinking", "rnpoin.word.adj.dank"));

        data.resource_adjectives.put("generic", Arrays.asList("rnpoin.word.res.rich", "rnpoin.word.res.barren", "rnpoin.word.res.fertile", "rnpoin.word.res.stony"));
        data.resource_adjectives.put("forest", Arrays.asList("rnpoin.word.res.timber", "rnpoin.word.res.lumber", "rnpoin.word.res.wood", "rnpoin.word.res.oak", "rnpoin.word.res.birch", "rnpoin.word.res.game"));
        data.resource_adjectives.put("mountain", Arrays.asList("rnpoin.word.res.iron", "rnpoin.word.res.coal", "rnpoin.word.res.stone", "rnpoin.word.res.granite", "rnpoin.word.res.emerald", "rnpoin.word.res.gold", "rnpoin.word.res.copper"));
        data.resource_adjectives.put("desert", Arrays.asList("rnpoin.word.res.sand", "rnpoin.word.res.gold", "rnpoin.word.res.cactus", "rnpoin.word.res.oil", "rnpoin.word.res.salt"));
        data.resource_adjectives.put("swamp", Arrays.asList("rnpoin.word.res.peat", "rnpoin.word.res.slime", "rnpoin.word.res.mud", "rnpoin.word.res.reed"));
        data.resource_adjectives.put("ocean", Arrays.asList("rnpoin.word.res.coral", "rnpoin.word.res.pearl", "rnpoin.word.res.fish", "rnpoin.word.res.salt"));

        data.nouns.put("generic", Arrays.asList("rnpoin.word.noun.lands", "rnpoin.word.noun.expanse", "rnpoin.word.noun.region", "rnpoin.word.noun.territory"));
        data.nouns.put("forest", Arrays.asList("rnpoin.word.noun.woods", "rnpoin.word.noun.forest", "rnpoin.word.noun.grove", "rnpoin.word.noun.thicket", "rnpoin.word.noun.canopy"));
        data.nouns.put("mountain", Arrays.asList("rnpoin.word.noun.peaks", "rnpoin.word.noun.mountains", "rnpoin.word.noun.cliffs", "rnpoin.word.noun.highlands", "rnpoin.word.noun.summit", "rnpoin.word.noun.crags"));
        data.nouns.put("desert", Arrays.asList("rnpoin.word.noun.sands", "rnpoin.word.noun.desert", "rnpoin.word.noun.wastes", "rnpoin.word.noun.dunes", "rnpoin.word.noun.barrens"));
        data.nouns.put("swamp", Arrays.asList("rnpoin.word.noun.swamp", "rnpoin.word.noun.bog", "rnpoin.word.noun.marsh", "rnpoin.word.noun.mire", "rnpoin.word.noun.fen"));
        data.nouns.put("ocean", Arrays.asList("rnpoin.word.noun.ocean", "rnpoin.word.noun.sea", "rnpoin.word.noun.depths", "rnpoin.word.noun.waters"));

        data.generic_prefixes = Arrays.asList("rnpoin.word.prefix.west", "rnpoin.word.prefix.east", "rnpoin.word.prefix.north", "rnpoin.word.prefix.south", "rnpoin.word.prefix.upper", "rnpoin.word.prefix.lower");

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