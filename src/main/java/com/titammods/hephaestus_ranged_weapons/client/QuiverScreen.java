package com.titammods.hephaestus_ranged_weapons.client;

import com.titammods.hephaestus_ranged_weapons.ranged.QuiverMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Simple chest-style screen for quivers. */
public class QuiverScreen extends AbstractContainerScreen<QuiverMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int ROW = 18;

    public QuiverScreen(QuiverMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        int rows = menu.rows();
        this.imageHeight = 114 + rows * ROW;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int rows = this.menu.rows();
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, 17);
        for (int i = 0; i < rows; i++) {
            graphics.blit(TEXTURE, x, y + 17 + i * ROW, 0, 17, this.imageWidth, ROW);
        }
        int bottomY = y + 17 + rows * ROW;
        graphics.blit(TEXTURE, x, bottomY, 0, 125, this.imageWidth, 97);
    }
}
