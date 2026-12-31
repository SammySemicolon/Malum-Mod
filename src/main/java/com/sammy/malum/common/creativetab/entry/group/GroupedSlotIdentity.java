package com.sammy.malum.common.creativetab.entry.group;

import com.sammy.malum.common.creativetab.entry.group.selector.GroupSelectionTracker;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotLocation;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

import java.util.ArrayList;

public class GroupedSlotIdentity<T> extends SlotIdentity {

    protected final GroupSelectionTracker<T> tracker;
    protected final ArrayList<ItemStack> itemSelection;

    public GroupedSlotIdentity(SlotLocation location, GroupSelectionTracker<T> tracker, ArrayList<ItemStack> itemSelection) {
        super(location);
        this.tracker = tracker;
        this.itemSelection = itemSelection;
    }

    @Override
    public ItemStack getDisplayedItem() {
        return itemSelection.get(tracker.getSelectedValue());
    }
}
