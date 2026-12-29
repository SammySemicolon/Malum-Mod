package com.sammy.malum.common.creativetab.entry.group;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotLocation;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

import java.util.ArrayList;

public class GroupSelectorButton extends SlotIdentity {

    private final GroupSelectionTracker<?> tracker;
    protected final int choiceIndex;

    public GroupSelectorButton(SlotLocation location, GroupSelectionTracker<?>  tracker, int choiceIndex) {
        super(location);
        this.tracker = tracker;
        this.choiceIndex = choiceIndex;
    }

    @Override
    public ItemStack getDisplayedItem() {
        return tracker.getDisplayedItem(choiceIndex);
    }

    public void select() {
        tracker.acceptChoiceIndex(choiceIndex);
    }

    public boolean isSelected() {
        return tracker.isSelected(choiceIndex);
    }

    public void scroll(boolean direction) {
        tracker.adjustOffset(direction);
    }
}
