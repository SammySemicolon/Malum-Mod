package com.sammy.malum.client.screen.container.coffer;

import com.sammy.malum.MalumMod;
import com.sammy.malum.client.screen.container.AbstractMalumContainerScreen;
import com.sammy.malum.common.block.storage.coffer.CofferStorageData;
import com.sammy.malum.common.container.CofferContainer;
import com.sammy.malum.common.payloads.block.coffer.CofferStateUpdatePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;

public class CofferContainerScreen extends AbstractMalumContainerScreen<CofferContainer> {

    private static final ResourceLocation TEXTURE = MalumMod.malumPath("textures/gui/container/coffer/container.png");
    private static final ResourceLocation ROW = MalumMod.malumPath("textures/gui/container/coffer/coffer_row.png");

    protected final CofferContainer container;
    protected final CofferPinButton[] buttons = new CofferPinButton[5];
    protected final int[] offsets = new int[6];

    public CofferContainerScreen(CofferContainer container, Inventory inventory, Component title) {
        super(container, inventory, title);
        this.container = container;
        this.imageWidth = 246;
        this.imageHeight = 256;
        this.inventoryLabelX = 43;
        this.inventoryLabelY = 162;
    }

    public void updateCofferState() {
        for (int i = 0; i < 5; i++) {
            var button = buttons[i];
            var result = countPins(i, true);
            int yPos = button.getBaseY() + result.getOffset();
            button.setY(yPos);
        }
        for (int i = 0; i < 6; i++) {
            var result = countPins(i, false);
            offsets[i] = result.getOffset();
        }
    }

    public void notifyServer() {
        //TODO: This is a bit ineffective, we're sending the entire updated pin data which consists of 90% the same exact data already on the server
        // Ideally our payload would instead communicate a pin index and an enum defining the desired operation and that is it, the server would resolve everything else on its own
        PacketDistributor.sendToServer(new CofferStateUpdatePayload(container.blockEntity.getBlockPos(), getStateData()));
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 5; i++) {
            int xPos = leftPos + 207;
            int yPos = topPos + 45 + 18 * i;
            var button = new CofferPinButton(this, xPos, yPos, i);
            addRenderableWidget(button);
            buttons[i] = button;
        }
        updateCofferState();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);
        int xPos = leftPos + 40;
        int yPos = topPos + 33;
        int yStep = 2;

        var builder = VFXBuilders.createScreen()
                .setShader(GameRenderer::getPositionTexShader)
                .setTexture(ROW);
        for (int pinIndex = 0; pinIndex < 6; pinIndex++) {
            var result = countPins(pinIndex, false);

            int finalYPos = yPos + 18 * pinIndex;
            finalYPos += result.pinsAbove * yStep;
            finalYPos -= result.pinsBelow * yStep;
            int trimming = 2;
            if (result.isHeader) {
                trimming = 0;
                finalYPos -= 2;
            }


            int sectionHeight = 20 - trimming;
            builder.setUVWithWidth(0, trimming, 164, sectionHeight, 164, 20);
            builder.setPositionWithWidth(xPos, finalYPos, 164, sectionHeight);
            builder.blit(guiGraphics);

        }
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        var updatedSlot = applySlotOffset(slot); //TODO: Cache this thing somehow
        super.renderSlot(guiGraphics, updatedSlot);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics guiGraphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        var updatedSlot = applySlotOffset(slot); //TODO: Cache this thing somehow
        super.renderSlotHighlight(guiGraphics, updatedSlot, mouseX, mouseY, partialTick);
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return TEXTURE;
    }

    private Slot applySlotOffset(Slot slot) {
        var toRender = slot;
        if (slot.index >= 36) {
            int row = slot.getSlotIndex() / 9;
            int offset = offsets[row];
            var copy = new SlotWrapper(slot, slot.getItem(), slot.x, slot.y + offset);
            copy.index = slot.index;
            toRender = copy;
        }
        return toRender;
    }

    public @NotNull CofferContainerScreen.CountedPins countPins(int index, boolean pinMode) {
        var data = getStateData();
        var pinArray = data.createPinArray();
        int pressedAbove = 0;
        int pressedBelow = 0;
        for (int pinIndex = 0; pinIndex < pinArray.length; pinIndex++) {
            if (!pinArray[pinIndex]) {
                continue;
            }
            if (pinMode) {
                if (pinIndex > index) {
                    pressedBelow++;
                }
                else if (pinIndex < index) {
                    pressedAbove++;
                }
                continue;
            }

            if (pinIndex >= index) {
                pressedBelow++;
            }
            else {
                pressedAbove++;
            }
        }
        boolean isHeader = index == 0 || pinArray[index-1];
        return new CountedPins(pressedAbove, pressedBelow, isHeader);
    }

    public CofferStorageData getStateData() {
        return container.blockEntity.getStateData();
    }

    public record CountedPins(int pinsAbove, int pinsBelow, boolean isHeader) {

        public int getOffset() {
            return getOffset(2);
        }
        public int getOffset(int ratio) {
            return (pinsAbove() - pinsBelow()) * ratio;
        }
    }

    public static class SlotWrapper extends Slot {

        private final ItemStack displayedItem;
        public SlotWrapper(Slot slot, ItemStack displayedItem, int x, int y) {
            super(slot.container, slot.getSlotIndex(), x, y);
            this.displayedItem = displayedItem;
        }

        @Override
        public ItemStack getItem() {
            return displayedItem;
        }
    }
}
