package com.denmoth.rnpoin.world;

import com.denmoth.rnpoin.client.RegionHudOverlay;
import com.denmoth.rnpoin.config.NameConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;

import java.util.Random;

import com.denmoth.rnpoin.client.ClientRegionData;

public class RegionManager {

    private static String currentDisplayedName = "";
    private static String pendingName = "";
    private static long updateDeadline = 0;

    public static final int PROVINCE_SCALE = 1000;

    public static void tick(Player player) {
        if (player.level().isClientSide) {
            updateClientRegion(player);
        }
    }

    public static String getRegionNameForPlayer(Player player) {
        BlockPos pos = player.blockPosition();
        Holder<Biome> biomeHolder = player.level().getBiome(pos);

        long zoneId = getZoneSeed(pos.getX(), pos.getZ());
        String biomeKey = getBiomeKeyString(biomeHolder);
        String microId = getMicroRegionId(zoneId, biomeKey);
        
        long worldSeed;
        if (player.level().isClientSide) {
            worldSeed = ClientRegionData.getWorldSeed();
        } else {
            worldSeed = ((net.minecraft.server.level.ServerLevel)player.level()).getSeed();
        }
        
        long nameSeed = zoneId ^ (biomeKey.hashCode() * 31L) ^ worldSeed;

        String customName;
        if (player.level().isClientSide) {
            customName = ClientRegionData.getCustomName(microId);
        } else {
            RegionDataStorage storage = RegionDataStorage.get((net.minecraft.server.level.ServerLevel)player.level());
            CustomRegionData cd = storage.getRegionData(microId);
            customName = cd != null ? cd.customName : null;
        }
        
        return customName != null ? customName : RegionNameGenerator.generateName(biomeHolder, nameSeed);
    }

    private static void updateClientRegion(Player player) {
        if (NameConfig.data == null) NameConfig.load();

        BlockPos pos = player.blockPosition();
        Holder<Biome> biomeHolder = player.level().getBiome(pos);

        long zoneId = getZoneSeed(pos.getX(), pos.getZ());
        String biomeKey = getBiomeKeyString(biomeHolder);
        String microId = getMicroRegionId(zoneId, biomeKey);
        long worldSeed = ClientRegionData.getWorldSeed();
        long nameSeed = zoneId ^ (biomeKey.hashCode() * 31L) ^ worldSeed;

        String customName = ClientRegionData.getCustomName(microId);
        String calculatedName = customName != null ? customName : RegionNameGenerator.generateName(biomeHolder, nameSeed);
        String subTitle = formatBiomeName(biomeKey);

        long now = player.level().getGameTime();

        // Если имя изменилось
        if (!calculatedName.equals(pendingName)) {
            pendingName = calculatedName;
            // Берем задержку из конфига!
            updateDeadline = now + NameConfig.data.stability_ticks;
        }

        // Если время вышло и имя все еще актуально
        if (now > updateDeadline && !pendingName.equals(currentDisplayedName)) {
            currentDisplayedName = pendingName;
            
            // On region change trigger notifications
            if (NameConfig.data.show_title_on_enter) {
                net.minecraft.client.Minecraft.getInstance().gui.setTitle(net.minecraft.network.chat.Component.literal(currentDisplayedName));
                net.minecraft.client.Minecraft.getInstance().gui.setSubtitle(net.minecraft.network.chat.Component.literal(subTitle));
            }
            
            RegionHudOverlay.INSTANCE.showNotification(currentDisplayedName, subTitle);
        }

        if (NameConfig.data.show_actionbar_always && !currentDisplayedName.isEmpty()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(currentDisplayedName + " - " + subTitle), true);
        }
    }

    public static long getZoneSeed(int x, int z) {
        int cellX = Math.floorDiv(x, PROVINCE_SCALE);
        int cellZ = Math.floorDiv(z, PROVINCE_SCALE);
        long bestSeed = 0;
        double minDst = Double.MAX_VALUE;

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                long chunkSeed = ((long)(cellX + i) * 341873128712L + (long)(cellZ + j) * 132897987541L);
                Random r = new Random(chunkSeed);
                int pX = (cellX + i) * PROVINCE_SCALE + r.nextInt(PROVINCE_SCALE);
                int pZ = (cellZ + j) * PROVINCE_SCALE + r.nextInt(PROVINCE_SCALE);
                double dist = (double)(x - pX) * (x - pX) + (double)(z - pZ) * (z - pZ);
                if (dist < minDst) {
                    minDst = dist;
                    bestSeed = chunkSeed;
                }
            }
        }
        return bestSeed;
    }

    public static String getMicroRegionId(long zoneId, String biomeKey) {
        return zoneId + "_" + biomeKey;
    }

    private static String getBiomeKeyString(Holder<Biome> biome) {
        return biome.unwrapKey().map(key -> key.location().toString()).orElse("unknown");
    }

    private static String formatBiomeName(String key) {
        String path = key.contains(":") ? key.split(":")[1] : key;
        path = path.replace("_", " ");
        StringBuilder sb = new StringBuilder();
        for (String word : path.split(" ")) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1).toLowerCase());
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }
}