package com.sammy.malum.common.creativetab.core;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.creativetab.entry.ItemChoiceSlotStorage;
import com.sammy.malum.common.creativetab.entry.dye.GroupedSlotIdentity;
import com.sammy.malum.common.creativetab.entry.group.GroupSelectorButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import team.lodestar.lodestone.modules.toolkit.creative_tab.*;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

import java.util.Optional;

public class MalumSlotInterface extends CreativeTabSlotInterface {

    public static final MalumSlotInterface VISUAL_INFO = new MalumSlotInterface();
    private static final ResourceLocation SLOT_WRAPPER = MalumMod.malumPath("slot_wrapper");
    private static final ResourceLocation SLOT_WRAPPER_LEFT = MalumMod.malumPath("slot_wrapper_left");
    private static final ResourceLocation SLOT_WRAPPER_RIGHT = MalumMod.malumPath("slot_wrapper_right");
    private static final ResourceLocation EMPTY_SLOT = MalumMod.malumPath("empty_slot");

    public static final ResourceLocation SELECTION_SLOT = MalumMod.malumPath("selection_slot");
    public static final ResourceLocation SELECTION_SLOT_ACTIVE = MalumMod.malumPath("selection_slot_active");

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
    public Optional<ResourceLocation> getEmptySlotTexture() {
        return Optional.of(EMPTY_SLOT);
    }

    @Override
    public boolean renderSlot(CreativeModeInventoryScreen screen, GuiGraphics guiGraphics, CategorizedCreativeTab tab, SlotIdentity identity, int x, int y) {
        var minecraft = Minecraft.getInstance();
        var font = minecraft.font;
        if (identity instanceof ItemChoiceSlotStorage choice) {
            var stack = choice.getDisplayedItem();
            renderSlotContents(guiGraphics, font, stack, x, y);
            return true;
        }
        if (identity instanceof GroupSelectorButton button) {
            var stack = button.getDisplayedItem();
            var sprite = CategorizedCreativeTabHandler.getSprite(SELECTION_SLOT);
            guiGraphics.blit(x - 1, y - 1, 0, 18, 20, sprite);

            renderSlotContents(guiGraphics, font, stack, x, y);

            if (button.isSelected()) {
                sprite = CategorizedCreativeTabHandler.getSprite(SELECTION_SLOT_ACTIVE);
                guiGraphics.blit(x - 2, y - 2, 10, 20, 20, sprite);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean renderSlotHighlight(CreativeModeInventoryScreen screen, GuiGraphics guiGraphics, CategorizedCreativeTab tab, SlotIdentity identity, int x, int y) {
        if (identity != null && identity.getDisplayedItem().isEmpty()) {
            return true;
        }
        return super.renderSlotHighlight(screen, guiGraphics, tab, identity, x, y);
    }

    @Override
    public boolean clickSlot(CreativeModeInventoryScreen screen, CategorizedCreativeTab tab, SlotIdentity identity, int x, int y) {
        if (identity instanceof GroupSelectorButton button) {
            button.select();
            CategorizedCreativeTabHandler.updateSlots(screen, tab, button.getCategory());
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(CreativeModeInventoryScreen screen, CategorizedCreativeTab categorizedTab, double mouseX, double mouseY, double scrollX, double scrollY) {
        var slot = screen.findSlot(mouseX, mouseY);
        if (slot == null) {
            return false;
        }
        var optional = CategorizedCreativeTabHandler.gatherData(slot);
        if (optional.isEmpty()) {
            return false;
        }
        var data = optional.get();
        var slotIdentity = data.getSlotIdentity();
        if (slotIdentity instanceof GroupSelectorButton button) {
            button.scroll(scrollY > 0);
            CategorizedCreativeTabHandler.updateSlots(screen, data.tab(), button.getCategory());
            return   true;
        }
        return false;
    }

    @Override
    public void drawHeaderSlot(GuiGraphics guiGraphics, int x, int y, TextureAtlasSprite sprite) {
        guiGraphics.blit(x - 1, y - 2, 0, 18, 20, sprite);
    }
}