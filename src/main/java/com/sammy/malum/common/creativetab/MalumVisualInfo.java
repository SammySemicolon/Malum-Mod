package com.sammy.malum.common.creativetab;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.creativetab.button.ItemChoiceSlotStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CreativeTabHeader;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CreativeTabVisualInfo;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotStorage;

import javax.annotation.Nullable;
import java.util.Optional;

public class MalumVisualInfo extends CreativeTabVisualInfo {

    public static final MalumVisualInfo VISUAL_INFO = new MalumVisualInfo();
    private static final ResourceLocation SLOT_WRAPPER = MalumMod.malumPath("slot_wrapper");
    private static final ResourceLocation SLOT_WRAPPER_LEFT = MalumMod.malumPath("slot_wrapper_left");
    private static final ResourceLocation SLOT_WRAPPER_RIGHT = MalumMod.malumPath("slot_wrapper_right");
    private static final ResourceLocation EMPTY_SLOT = MalumMod.malumPath("empty_slot");
    private static final ResourceLocation BUTTON_SLOT = MalumMod.malumPath("button_slot");

    @Override
    public Optional<ResourceLocation> getHeaderTexture(CreativeTabHeader header, int row, int column) {
        if (column == 0) {
            return Optional.of(SLOT_WRAPPER_LEFT);
        } else if (column == 8) {
            return Optional.of(SLOT_WRAPPER_RIGHT);
        }
        return Optional.of(SLOT_WRAPPER);
    }

    @Override
    public Optional<ResourceLocation> getEmptySlotTexture(SlotStorage slot) {
        if (slot instanceof ItemChoiceSlotStorage choice) {
            return Optional.of(BUTTON_SLOT);
        }
        return Optional.of(EMPTY_SLOT);
    }

    @Override
    public boolean handleSlotRendering(GuiGraphics guiGraphics, SlotStorage slot, int x, int y) {
        if (slot instanceof ItemChoiceSlotStorage choice) {

            return true;
        }
        return false;
    }

    @Override
    public void drawHeaderSlot(GuiGraphics guiGraphics, int x, int y, TextureAtlasSprite sprite) {
        guiGraphics.blit(x - 1, y - 2, 0, 18, 20, sprite);
    }

    @Override
    public void drawEmptySlot(GuiGraphics guiGraphics, int x, int y, TextureAtlasSprite sprite) {
        guiGraphics.blit(x, y, 0, 16, 16, sprite);
    }

    protected void renderItem(GuiGraphics guiGraphics, Slot slot, ItemStack itemstack, boolean decorations) {
        var font = Minecraft.getInstance().font;
        int x = slot.x;
        int y = slot.y;
        int seed = x + y * 195;
        if (slot.isFake()) {
            guiGraphics.renderFakeItem(itemstack, x, y, seed);
        } else {
            guiGraphics.renderItem(itemstack, x, y, seed);
        }

        guiGraphics.renderItemDecorations(font, itemstack, x, y);
    }
}
