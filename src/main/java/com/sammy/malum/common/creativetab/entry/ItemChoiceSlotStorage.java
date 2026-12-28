package com.sammy.malum.common.creativetab.entry;

import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotLocation;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

public class ItemChoiceSlotStorage extends SlotIdentity {

    public ItemChoiceSlotStorage(SlotLocation location, ItemStack left, ItemStack right) {
        super(location, left, right);
    }
}
