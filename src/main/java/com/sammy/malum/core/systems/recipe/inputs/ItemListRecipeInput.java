package com.sammy.malum.core.systems.recipe.inputs;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;

public interface ItemListRecipeInput extends RecipeInput {

    List<ItemStack> getStackList();

    default boolean testItems(List<SizedIngredient> ingredients) {
        if (ingredients.isEmpty()) {
            return true;
        }
        if (getStackList().size() != ingredients.size()) {
            return false;
        }
        List<ItemStack> sortedStacks = sortItems(ingredients);
        if (sortedStacks.size() < getStackList().size()) {
            return false;
        }
        for (int i = 0; i < sortedStacks.size(); i++) {
            SizedIngredient ingredient = ingredients.get(i);
            ItemStack stack = sortedStacks.get(i);
            if (!ingredient.test(stack)) {
                return false;
            }
        }
        return true;
    }

    default List<ItemStack> sortItems(List<SizedIngredient> recipeIngredients) {
        List<ItemStack> sortedStacks = new ArrayList<>();
        for (SizedIngredient ingredient : recipeIngredients) {
            for (ItemStack stack : getStackList()) {
                if (ingredient.test(stack)) {
                    sortedStacks.add(stack);
                    break;
                }
            }
        }
        return sortedStacks;
    }
}
