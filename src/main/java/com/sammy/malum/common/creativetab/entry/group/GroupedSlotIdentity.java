package com.sammy.malum.common.creativetab.entry.group;

import com.sammy.malum.common.creativetab.entry.group.selector.GroupSelectionTracker;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotLocation;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

import java.util.ArrayList;

public class GroupedSlotIdentity<T> extends SlotIdentity {

    protected final GroupSelectionTracker<T> tracker;

    public GroupedSlotIdentity(SlotLocation location, GroupSelectionTracker<T> tracker, ArrayList<ItemStack> itemSelection) {
        super(location, itemSelection.toArray(ItemStack[]::new));
        this.tracker = tracker;
    }

    @Override
    public ItemStack getStoredItem() {
        return storedItems.get(tracker.getSelectedValue());
    }
}
