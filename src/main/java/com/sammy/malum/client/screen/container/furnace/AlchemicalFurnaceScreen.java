package com.sammy.malum.client.screen.container.furnace;

import com.sammy.malum.MalumMod;
import com.sammy.malum.client.screen.container.AbstractMalumContainerScreen;
import com.sammy.malum.common.block.curiosities.artifice.furnace.alchemical.AlchemicalFurnaceContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class AlchemicalFurnaceScreen extends AbstractMalumContainerScreen<AlchemicalFurnaceContainer> {

    private static final ResourceLocation TEXTURE = MalumMod.malumPath("textures/gui/container/furnace/container.png");
    private static final ResourceLocation BURN = MalumMod.malumPath("textures/gui/container/furnace/burn_overlay.png");

    private static final ResourceLocation PROGRESS = MalumMod.malumPath("textures/gui/container/progress.png");
    private static final ResourceLocation PROGRESS_WEIGHT = MalumMod.malumPath("textures/gui/container/progress_weight.png");

    public AlchemicalFurnaceScreen(AlchemicalFurnaceContainer menu, Inventory pPlayerInventory, Component pTitle) {
        super(menu, pPlayerInventory, pTitle);
        imageWidth = 176;
        imageHeight = 240;
        titleLabelX = 9;
        titleLabelY = 7;
        inventoryLabelX = 8;
        inventoryLabelY = 145;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);

        if (menu.isLit()) {
            int textureSize = 14;
            float litProgress = menu.getLitProgress();
            int height = Mth.ceil(litProgress * (textureSize-1)) + 1;
            guiGraphics.blit(BURN, leftPos + 81, topPos + 95 + textureSize - height , 0, (float)0, (float)14 - height, 14, height, textureSize, textureSize);
        }

//        float burnProgress = menu.getBurnProgress();
//        int width = Mth.ceil(burnProgress * 27.0F);

//        guiGraphics.blit(ARROW_RIGHT, leftPos + 103, topPos + 56 + 27 - burnProgress, 0, (float)0, (float)27 - burnProgress, 19, burnProgress, 19, 27);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 2893864, false);
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY+1, 3617587, false);

        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }


    @Override
    public ResourceLocation getBackgroundTexture() {
        return TEXTURE;
    }
}