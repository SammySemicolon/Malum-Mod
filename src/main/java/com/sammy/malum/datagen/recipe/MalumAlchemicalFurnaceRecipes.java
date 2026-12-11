package com.sammy.malum.datagen.recipe;

import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import com.sammy.malum.datagen.recipe.builder.furnace.AlchemicalFurnaceRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

public class MalumAlchemicalFurnaceRecipes implements IConditionBuilder {

    protected static void buildRecipes(RecipeOutput recipeOutput) { //TODO add actual recipes
        new AlchemicalFurnaceRecipeBuilder(Ingredient.of(Items.DIAMOND), 1,
                new MalumSizedChanceResult(Items.EMERALD.getDefaultInstance(), 0.5F), 200)
                .save(recipeOutput);
    }
}
