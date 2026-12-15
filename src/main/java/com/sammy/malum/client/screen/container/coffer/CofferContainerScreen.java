package com.sammy.malum.client.screen.container.coffer;

import com.sammy.malum.MalumMod;
import com.sammy.malum.client.screen.container.AbstractMalumContainerScreen;
import com.sammy.malum.common.block.storage.coffer.CofferStorageData;
import com.sammy.malum.common.container.CofferContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;

public class CofferContainerScreen extends AbstractMalumContainerScreen<CofferContainer> {

    private static final ResourceLocation TEXTURE = MalumMod.malumPath("textures/gui/container/coffer/container.png");
    private static final ResourceLocation ROW = MalumMod.malumPath("textures/gui/container/coffer/coffer_row.png");

    protected final CofferContainer container;

    public CofferContainerScreen(CofferContainer container, Inventory inventory, Component title) {
        super(container, inventory, title);
        this.container = container;
        this.imageWidth = 246;
        this.imageHeight = 256;
        this.inventoryLabelX = 43;
        this.inventoryLabelY = 162;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 5; i++) {
            int xPos = leftPos + 28;
            int yPos = topPos + 39 + 18 * i;
//            addRenderableWidget(new CofferPinButton(this, xPos, yPos, i));
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);
        int passedGroups = 0;
        int xPos = leftPos + 39;
        int yPos = topPos + 26;
        int yStep = 2;

        var builder = VFXBuilders.createScreen()
                .setShader(GameRenderer::getPositionTexShader)
                .setTexture(ROW);
        for (int i = 0; i < 6; i++) {
            boolean header = i == 0 || container.isPinPressed(i-1);
            boolean tail = i == 5 || container.isPinPressed(i);

            int finalYPos = yPos + 18 * i + passedGroups * yStep;
            int trimming = 2;
            if (header) {
                trimming = 0;
                passedGroups++;
            }
            if (tail) {
                passedGroups++;
            }


            int sectionHeight = 20 - trimming;
            builder.setUVWithWidth(0, trimming, 164, sectionHeight, 164, 20);
            builder.setPositionWithWidth(xPos, finalYPos, 164, sectionHeight);
            builder.blit(guiGraphics);

        }
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return TEXTURE;
    }

    public CofferStorageData getStateData() {
        return container.blockEntity.getStateData();
    }
}
