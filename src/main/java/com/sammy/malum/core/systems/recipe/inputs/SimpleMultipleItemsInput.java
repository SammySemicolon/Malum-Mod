package com.sammy.malum.core.systems.recipe.inputs;

import net.minecraft.world.item.ItemStack;
import java.util.List;

public record SimpleMultipleItemsInput(List<ItemStack> items) implements ItemListRecipeInput {

    @Override
    public ItemStack getItem(int index) {
        return this.items.get(index);
    }

    @Override
    public int size() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.items.isEmpty();
    }

    @Override
    public List<ItemStack> getStackList() {
        return this.items;
    }
}
