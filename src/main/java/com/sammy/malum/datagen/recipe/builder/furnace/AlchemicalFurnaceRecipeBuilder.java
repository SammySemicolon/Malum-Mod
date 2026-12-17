package com.sammy.malum.datagen.recipe.builder.furnace;

import com.sammy.malum.common.recipe.furnace.AlchemicalFurnaceRecipe;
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

public class AlchemicalFurnaceRecipeBuilder extends AbstractMalumFurnaceRecipeBuilder<AlchemicalFurnaceRecipe> {

    private final NonNullList<SizedIngredient> ingredients = NonNullList.create();

    public AlchemicalFurnaceRecipeBuilder(Ingredient input, int count, MalumSizedChanceResult result, int processingTime) {
        super(processingTime);
        this.ingredients.add(new SizedIngredient(input, count));
        this.results.add(result);
    }

    public AlchemicalFurnaceRecipeBuilder addAdditionalIngredient(Ingredient item, int count) {
        var sizedIngredient = new SizedIngredient(item, count);
        this.ingredients.add(sizedIngredient);
        return this;
    }

    public AlchemicalFurnaceRecipeBuilder addAdditionalResult(Item item, int count, float chance) {
        ItemStack stack = new ItemStack(item, count);
        this.results.add(new MalumSizedChanceResult(stack, chance));
        return this;
    }

    public AlchemicalFurnaceRecipeBuilder addAdditionalResult(Item item, float chance) {
        return addAdditionalResult(item, 1, chance);
    }

    public AlchemicalFurnaceRecipeBuilder addAdditionalResult(Item item, int count) {
        return addAdditionalResult(item, count, 1);
    }

    public AlchemicalFurnaceRecipeBuilder addAdditionalResult(Item item) {
        return addAdditionalResult(item, 1);
    }

    public AlchemicalFurnaceRecipeBuilder withResultFallback(Item item, int count, float chance) {
        ItemStack stack = new ItemStack(item, count);
        resultFallback = new MalumSizedChanceResult(stack, chance);
        return this;
    }

    public AlchemicalFurnaceRecipeBuilder withResultFallback(Item item, float chance) {
        return withResultFallback(item, 1, chance);
    }

    public AlchemicalFurnaceRecipeBuilder withResultFallback(Item item, int count) {
        return withResultFallback(item, count, 1);
    }

    public AlchemicalFurnaceRecipeBuilder withResultFallback(Item item) {
        return withResultFallback(item, 1);
    }

    @Override
    public AlchemicalFurnaceRecipe buildRecipe(ResourceLocation id) {
        return new AlchemicalFurnaceRecipe(ingredients, results, Optional.ofNullable(resultFallback), processingTime);
    }

    @Override
    public String getRecipeSubfolder() {
        return "alchemical_furnace";
    }
}
