package com.denmoth.rnpoin.world;

import com.denmoth.rnpoin.config.NameConfig;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.Tags;

import java.util.List;
import java.util.Random;

public class RegionNameGenerator {

    public static String generateName(Holder<Biome> biomeHolder, long seed) {
        if (NameConfig.data == null) NameConfig.load();

        Random r = new Random(seed);
        String category = getCategory(biomeHolder);

        // ВЫБОР ТИПА ИМЕНИ
        String adj;

        // 50% шанс на "Ресурсное" имя (Iron, Timber, Gold)
        // 50% шанс на "Атмосферное" имя (Whispering, Dark)
        if (r.nextBoolean()) {
            adj = pick(r, NameConfig.data.resource_adjectives.getOrDefault(category, NameConfig.data.resource_adjectives.get("generic")));
        } else {
            adj = pick(r, NameConfig.data.adjectives.getOrDefault(category, NameConfig.data.adjectives.get("generic")));
        }

        String noun = pick(r, NameConfig.data.nouns.getOrDefault(category, NameConfig.data.nouns.get("generic")));

        // Префиксы (West, Upper)
        if (r.nextFloat() < 0.15f && !NameConfig.data.generic_prefixes.isEmpty()) {
            String prefix = pick(r, NameConfig.data.generic_prefixes);
            return prefix + " " + adj + " " + noun;
        }

        return adj + " " + noun;
    }

    private static String getCategory(Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_RIVER)) return "river";
        if (biome.is(BiomeTags.IS_FOREST)) return "forest";
        if (biome.is(BiomeTags.IS_MOUNTAIN)) return "mountain";
        if (biome.is(Tags.Biomes.IS_DESERT)) return "desert";
        if (biome.is(Tags.Biomes.IS_SWAMP)) return "swamp";
        if (biome.is(BiomeTags.IS_OCEAN)) return "ocean";
        return "generic";
    }

    private static String pick(Random r, List<String> list) {
        if (list == null || list.isEmpty()) return "Unknown";
        return list.get(r.nextInt(list.size()));
    }
}