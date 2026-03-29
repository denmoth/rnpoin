package com.denmoth.rnpoin.world;

import com.denmoth.rnpoin.config.NameConfig;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.Random;

public class RegionNameGenerator {

    public static Component generateNameComponent(Holder<Biome> biomeHolder, long seed) {
        if (NameConfig.data == null) NameConfig.load();

        Random r = new Random(seed);
        String category = getCategory(biomeHolder);

        String adj;

        if (r.nextBoolean()) {
            adj = pick(r, NameConfig.data.resource_adjectives.getOrDefault(category, NameConfig.data.resource_adjectives.get("generic")));
        } else {
            adj = pick(r, NameConfig.data.adjectives.getOrDefault(category, NameConfig.data.adjectives.get("generic")));
        }

        String noun = pick(r, NameConfig.data.nouns.getOrDefault(category, NameConfig.data.nouns.get("generic")));

        Component adjComp = getTranslatableOrLiteral(adj);
        Component nounComp = getTranslatableOrLiteral(noun);

        if (r.nextFloat() < 0.15f && !NameConfig.data.generic_prefixes.isEmpty()) {
            String prefix = pick(r, NameConfig.data.generic_prefixes);
            Component prefixComp = getTranslatableOrLiteral(prefix);
            return Component.empty().append(prefixComp).append(" ").append(adjComp).append(" ").append(nounComp);
        }

        return Component.empty().append(adjComp).append(" ").append(nounComp);
    }

    private static Component getTranslatableOrLiteral(String text) {
        if (text.startsWith("rnpoin.word.")) {
            return Component.translatable(text);
        }
        return Component.literal(text);
    }

    public static String generateName(Holder<Biome> biomeHolder, long seed) {
        return generateNameComponent(biomeHolder, seed).getString();
    }

    private static String getCategory(Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_RIVER)) return "river";
        if (biome.is(BiomeTags.IS_FOREST)) return "forest";
        if (biome.is(BiomeTags.IS_MOUNTAIN)) return "mountain";
        if (biome.is(BiomeTags.IS_BADLANDS)) return "desert"; // Fallback vanilla tag for desert-like
        if (biome.is(net.minecraft.tags.BiomeTags.HAS_SWAMP_HUT)) return "swamp";
        if (biome.is(BiomeTags.IS_OCEAN)) return "ocean";
        return "generic";
    }

    private static String pick(Random r, List<String> list) {
        if (list == null || list.isEmpty()) return "Unknown";
        return list.get(r.nextInt(list.size()));
    }
}