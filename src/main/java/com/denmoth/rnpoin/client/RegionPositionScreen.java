package com.denmoth.rnpoin.client;

import com.denmoth.rnpoin.config.NameConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RegionPositionScreen extends Screen {

    private final Screen parent;
    private boolean isDragging = false;

    // Temporary variables to hold current state while screen is open
    private float hPercent;
    private float vPercent;
    private float currentScale;
    private boolean isEnabled;

    public RegionPositionScreen(Screen parent) {
        super(Component.literal("Region HUD Configuration"));
        this.parent = parent;
        
        if (NameConfig.data != null) {
            this.hPercent = NameConfig.data.hud_horizontal_percent;
            this.vPercent = NameConfig.data.hud_vertical_percent;
            this.currentScale = NameConfig.data.hud_scale;
            this.isEnabled = NameConfig.data.hud_enabled;
        } else {
            this.hPercent = 50.0f;
            this.vPercent = 25.0f;
            this.currentScale = 2.0f;
            this.isEnabled = true;
        }
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;

        this.addRenderableWidget(Button.builder(Component.literal("Scale: " + String.format("%.1f", currentScale)), b -> {
            currentScale = 2.0f; // Reset to default on click
            b.setMessage(Component.literal("Scale: " + String.format("%.1f", currentScale)));
        }).bounds(centerX - 100, this.height - 50, 60, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Toggle: " + (isEnabled ? "ON" : "OFF")), b -> {
            isEnabled = !isEnabled;
            b.setMessage(Component.literal("Toggle: " + (isEnabled ? "ON" : "OFF")));
        }).bounds(centerX - 35, this.height - 50, 70, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Save & Close"), b -> {
            saveAndClose();
        }).bounds(centerX + 40, this.height - 50, 80, 20).build());
    }

    private void saveAndClose() {
        if (NameConfig.data != null) {
            NameConfig.data.hud_horizontal_percent = this.hPercent;
            NameConfig.data.hud_vertical_percent = this.vPercent;
            NameConfig.data.hud_scale = this.currentScale;
            NameConfig.data.hud_enabled = this.isEnabled;
            NameConfig.save();
        }
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseY < this.height - 60) {
            isDragging = true;
            updatePositionFromMouse(mouseX, mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isDragging) {
            updatePositionFromMouse(mouseX, mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && isDragging) {
            isDragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updatePositionFromMouse(double mouseX, double mouseY) {
        this.hPercent = (float) (mouseX / this.width * 100.0);
        this.vPercent = (float) (mouseY / this.height * 100.0);
        
        if (this.hPercent < 0) this.hPercent = 0;
        if (this.hPercent > 100) this.hPercent = 100;
        if (this.vPercent < 0) this.vPercent = 0;
        if (this.vPercent > 100) this.vPercent = 100;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta > 0) {
            currentScale += 0.1f;
            if (currentScale > 4.0f) currentScale = 4.0f;
        } else if (delta < 0) {
            currentScale -= 0.1f;
            if (currentScale < 0.5f) currentScale = 0.5f;
        }
        
        // Update the button text if it exists
        this.renderables.forEach(renderable -> {
            if (renderable instanceof Button button) {
                if (button.getMessage().getString().startsWith("Scale:")) {
                    button.setMessage(Component.literal("Scale: " + String.format("%.1f", currentScale)));
                }
            }
        });
        
        return true;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(this.font, "Click and drag to move. Scroll wheel to scale.", this.width / 2, 20, 0xFFFFFF);

        if (isEnabled) {
            renderDummyHUD(guiGraphics);
        }
    }

    private void renderDummyHUD(GuiGraphics guiGraphics) {
        String title = "Sample Region";
        String sub = "Sample Biome";

        int color = 0xFFD700;
        int subColor = 0xAAAAAA;

        int x = (int) (this.width * (this.hPercent / 100.0f));
        int y = (int) (this.height * (this.vPercent / 100.0f));

        RenderSystem.enableBlend();

        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(this.currentScale, this.currentScale, 1.0f);
        
        int textWidth = this.font.width(title);
        guiGraphics.drawString(this.font, title, (int)(x / this.currentScale - textWidth / 2), (int)(y / this.currentScale), color, true);
        guiGraphics.pose().popPose();

        int subWidth = this.font.width(sub);
        guiGraphics.drawString(this.font, sub, x - subWidth / 2, y + (int)(12 * this.currentScale), subColor, true);

        RenderSystem.disableBlend();
    }
    
    @Override
    public void onClose() {
        saveAndClose();
    }
}