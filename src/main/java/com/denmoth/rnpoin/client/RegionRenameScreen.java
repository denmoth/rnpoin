package com.denmoth.rnpoin.client;

import com.denmoth.rnpoin.network.PacketHandler;
import com.denmoth.rnpoin.network.RenameRegionPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RegionRenameScreen extends Screen {

    private EditBox nameInput;

    public RegionRenameScreen() {
        super(Component.literal("Rename Region"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.nameInput = new EditBox(this.font, centerX - 100, centerY - 20, 200, 20, Component.literal("New Name"));
        this.nameInput.setMaxLength(50);
        this.addRenderableWidget(this.nameInput);

        this.addRenderableWidget(Button.builder(Component.literal("Rename"), b -> {
            String newName = this.nameInput.getValue().trim();
            if (!newName.isEmpty()) {
                PacketHandler.INSTANCE.sendToServer(new RenameRegionPacket(newName, false));
                this.onClose();
            }
        }).bounds(centerX - 100, centerY + 10, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> {
            this.onClose();
        }).bounds(centerX + 5, centerY + 10, 95, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 40, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}