package com.sammy.malum.common.creativetab.entry.group.selector;

import com.sammy.malum.registry.common.util.building.CommonStoneBuildingSet;
import com.sammy.malum.registry.common.util.dye.OrderedDyeLookup;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class GroupSelectionTracker<T> {

    protected final List<T> values;
    protected final Function<T, ItemStack> iconSupplier;

    protected int selectedValue;
    protected int offset;

    public static GroupSelectionTracker<DyeColor> dyeHandler() {
        List<DyeColor> dyes = OrderedDyeLookup.INSTANCE.getDyes();
        return new GroupSelectionTracker<>(dyes, c -> DyeItem.byColor(c).getDefaultInstance());
    }

    public static GroupSelectionTracker<ItemLike> itemCategories(ItemLike... items) {
        return new GroupSelectionTracker<>(Arrays.asList(items), i -> i.asItem().getDefaultInstance());
    }

    public GroupSelectionTracker(List<T> values, Function<T, ItemStack> iconSupplier) {
        this.values = values;
        this.iconSupplier = iconSupplier;
    }

    public List<T> getPossibleValues() {
        return values;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public void adjustOffset(boolean direction) {
        int maxOffset = values.size() - 9;
        if (maxOffset <= 0) {
            return;
        }
        if (direction) {
            offset++;
        }
        else {
            offset--;
        }
        offset = Mth.clamp(offset, 0, maxOffset);

    }

    public int getSelectedValue() {
        return selectedValue;
    }

    public boolean isSelected(int choiceIndex) {
        return getOffsetValue(choiceIndex) == selectedValue;
    }

    public void acceptChoiceIndex(int choiceIndex) {
        int offsetValue = getOffsetValue(choiceIndex);
        this.selectedValue = Mth.clamp(offsetValue, 0, values.size()-1);
    }

    public ItemStack getDisplayedItem(int choiceIndex) {
        int offset = getOffsetValue(choiceIndex);
        T value = values.get(offset);
        return iconSupplier.apply(value);
    }

    public int getOffsetValue(int choiceIndex) {
        return choiceIndex + offset;
    }
}
