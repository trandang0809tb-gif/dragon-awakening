package com.dragonawakening.client.gui;

import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.network.SelectVariantPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class DragonSelectionScreen extends Screen {
    public DragonSelectionScreen() {
        super(Component.translatable("gui.dragonawakening.select_title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        addRenderableWidget(Button.builder(
                Component.translatable("gui.dragonawakening.choose_eastern"),
                btn -> {
                    PacketDistributor.sendToServer(new SelectVariantPayload(DragonVariant.EASTERN.ordinal()));
                    onClose();
                }).bounds(cx - 155, cy + 12, 145, 28).build());

        addRenderableWidget(Button.builder(
                Component.translatable("gui.dragonawakening.choose_western"),
                btn -> {
                    PacketDistributor.sendToServer(new SelectVariantPayload(DragonVariant.WESTERN.ordinal()));
                    onClose();
                }).bounds(cx + 10, cy + 12, 145, 28).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;

        g.fill(cx - 175, cy - 85, cx + 175, cy + 60, 0xCC0E111A);
        g.fill(cx - 175, cy - 85, cx + 175, cy - 82, 0xFFFF9B26);

        g.drawCenteredString(this.font, this.title, cx, cy - 68, 0xFFFFD166);
        g.drawCenteredString(this.font, Component.translatable("gui.dragonawakening.eastern_desc"), cx - 82, cy - 28, 0xFF56F0C8);
        g.drawCenteredString(this.font, Component.translatable("gui.dragonawakening.western_desc"), cx + 82, cy - 28, 0xFF7BE366);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
