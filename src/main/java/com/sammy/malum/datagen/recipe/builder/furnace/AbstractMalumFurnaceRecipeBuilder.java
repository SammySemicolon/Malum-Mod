package com.sammy.malum.datagen.recipe.builder.furnace;

import com.sammy.malum.common.recipe.furnace.AlchemicalFurnaceRecipe;
import com.sammy.malum.common.recipe.furnace.MalumAbstractFurnaceRecipe;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import team.lodestar.lodestone.modules.toolkit.recipe.LodestoneRecipeBuilder;

import java.util.Optional;


public abstract class AbstractMalumFurnaceRecipeBuilder<T extends MalumAbstractFurnaceRecipe<?>> implements LodestoneRecipeBuilder<T> {

    protected final NonNullList<MalumSizedChanceResult> results = NonNullList.create();
    protected MalumSizedChanceResult resultFallback;
    protected final int processingTime;

    public AbstractMalumFurnaceRecipeBuilder(int processingTime) {
        this.processingTime = processingTime;
    }

    public void save(RecipeOutput recipeOutput) {
        save(recipeOutput, results.getFirst().result().getItem());
    }

}
