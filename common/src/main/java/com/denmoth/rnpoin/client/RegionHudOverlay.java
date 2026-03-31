package com.denmoth.rnpoin.client;

import com.denmoth.rnpoin.config.NameConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class RegionHudOverlay {

    public static final RegionHudOverlay INSTANCE = new RegionHudOverlay();

    private String currentRegionName = "";
    private String subTitle = "";
    private long fadeOutStart = 0;

    private static final int DISPLAY_DURATION = 100;
    private static final int FADE_DURATION = 20;

    public void showNotification(String name, String sub) {
        this.currentRegionName = name;
        this.subTitle = sub;
        if (Minecraft.getInstance().level != null) {
            this.fadeOutStart = Minecraft.getInstance().level.getGameTime() + DISPLAY_DURATION;
        }
    }

    public void render(GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        if (NameConfig.data != null && !NameConfig.data.hud_enabled) return;

        if (currentRegionName.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        long now = mc.level.getGameTime();
        float alpha = 1.0f;

        if (!NameConfig.data.hud_always_on) {
            if (now > fadeOutStart + FADE_DURATION) {
                return;
            }

            if (now > fadeOutStart) {
                long fadeTime = now - fadeOutStart;
                alpha = 1.0f - (float) fadeTime / FADE_DURATION;
            }

            long lifeTime = DISPLAY_DURATION - (fadeOutStart - now);
            if (lifeTime < 10) {
                alpha = (float) lifeTime / 10.0f;
            }
        }

        int alphaInt = (int) (alpha * 255);
        if (alphaInt < 5) return;

        int titleColorHex = 0xFFD700;
        int subColorHex = 0xAAAAAA;
        try {
            if (NameConfig.data != null) {
                titleColorHex = Integer.decode(NameConfig.data.title_color.replace("#", "0x"));
                subColorHex = Integer.decode(NameConfig.data.subtitle_color.replace("#", "0x"));
            }
        } catch (Exception ignored) {}

        int color = (alphaInt << 24) | (titleColorHex & 0xFFFFFF);
        int subColor = (alphaInt << 24) | (subColorHex & 0xFFFFFF);

        float hPercent = (NameConfig.data != null) ? NameConfig.data.hud_horizontal_percent : 50.0f;
        float vPercent = (NameConfig.data != null) ? NameConfig.data.hud_vertical_percent : 25.0f;
        float scale = (NameConfig.data != null) ? NameConfig.data.hud_scale : 2.0f;

        int x = (int) (screenWidth * (hPercent / 100.0f));
        int y = (int) (screenHeight * (vPercent / 100.0f));

        RenderSystem.enableBlend();

        guiGraphics.pose().pushPose();

        guiGraphics.pose().scale(scale, scale, 1.0f);
        int textWidth = mc.font.width(currentRegionName);

        guiGraphics.drawString(mc.font, currentRegionName, (int)(x / scale - textWidth / 2), (int)(y / scale), color, true);

        guiGraphics.pose().popPose();

        int subWidth = mc.font.width(subTitle);
        guiGraphics.drawString(mc.font, subTitle, x - subWidth / 2, y + (int)(12 * scale), subColor, true);

        RenderSystem.disableBlend();
    }
}