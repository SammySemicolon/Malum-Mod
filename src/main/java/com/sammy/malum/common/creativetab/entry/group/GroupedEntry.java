package com.sammy.malum.common.creativetab.entry.group;

import com.sammy.malum.common.creativetab.entry.group.selector.GroupSelectionTracker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CategorizedCreativeTab;
import team.lodestar.lodestone.modules.toolkit.creative_tab.entries.CategorizedTabEntry;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotLocation;
import team.lodestar.lodestone.modules.toolkit.creative_tab.slot.SlotIdentity;

import java.util.ArrayList;
import java.util.function.Function;

public class GroupedEntry<T> extends CategorizedTabEntry {

    protected final GroupSelectionTracker<T> tracker;
    protected final Function<T, ItemStack> stackFunction;

    public static<T> GroupedEntry<T> groupVariant(GroupSelectionTracker<T> tracker, Function<T, ItemStack> stackFunction) {
        return new GroupedEntry<>(tracker, stackFunction);
    }

    protected GroupedEntry(GroupSelectionTracker<T> tracker, Function<T, ItemStack> stackFunction) {
        this.tracker = tracker;
        this.stackFunction = stackFunction;
    }

    @Override
    public SlotIdentity bake(CategorizedCreativeTab tab, SlotLocation location) {
        var stacks = new ArrayList<ItemStack>();
        for (T value : tracker.getPossibleValues()) {
            stacks.add(stackFunction.apply(value));
        }
        return new GroupedSlotIdentity<>(location, tracker, stacks);
    }
}