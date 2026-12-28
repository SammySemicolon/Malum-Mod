package com.sammy.malum.common.creativetab.entry.group;

import com.sammy.malum.registry.common.util.dye.OrderedDyeLookup;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CategorizedCreativeTab;
import team.lodestar.lodestone.modules.toolkit.creative_tab.entries.CategorizedTabEntry;
import team.lodestar.lodestone.modules.toolkit.creative_tab.entries.NextLineEntry;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotLocation;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

import java.util.ArrayList;
import java.util.List;

public class GroupSelectorEntry extends CategorizedTabEntry {

    protected final GroupSelectionTracker<?> tracker;
    protected final int index;

    public static List<CategorizedTabEntry> createSelector(GroupSelectionTracker<?>  tracker) {
        var result = new ArrayList<CategorizedTabEntry>();
        for (int i = 0; i < 9; i++) {
            result.add(new GroupSelectorEntry(tracker, i));
        }
        return result;
    }

    public GroupSelectorEntry(GroupSelectionTracker<?>  tracker, int index) {
        super();
        this.tracker = tracker;
        this.index = index;
    }

    @Override
    public SlotIdentity bake(CategorizedCreativeTab tab, SlotLocation location) {
        return new GroupSelectorButton(location, tracker, index);
    }
}