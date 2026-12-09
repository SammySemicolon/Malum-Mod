package com.sammy.malum.datagen.recipe.builder;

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

public class AlchemicalFurnaceRecipeBuilder implements LodestoneRecipeBuilder<AlchemicalFurnaceRecipe> {

    private final NonNullList<SizedIngredient> ingredients = NonNullList.create();
    private final int processingTime;
    private final NonNullList<MalumSizedChanceResult> results = NonNullList.create();
    private Optional<ItemStack> resultFallback = Optional.empty();

    public AlchemicalFurnaceRecipeBuilder(Ingredient input, int count, MalumSizedChanceResult result, int processingTime) {
        this.ingredients.add(new SizedIngredient(input, count));
        this.results.add(result);
        this.processingTime = processingTime;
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

    public AlchemicalFurnaceRecipeBuilder addAdditionalResult(Item item) {
        return addAdditionalResult(item, 1, 1.0F);
    }

    public AlchemicalFurnaceRecipeBuilder addAdditionalResult(Item item, int count) {
        return addAdditionalResult(item, count, 1.0F);
    }

    public AlchemicalFurnaceRecipeBuilder addResultFallback(Item item) {
        return addResultFallback(item, 1);
    }

    public AlchemicalFurnaceRecipeBuilder addResultFallback(Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        this.resultFallback = Optional.of(stack);
        return this;
    }

    public void save(RecipeOutput recipeOutput) {
        this.save(recipeOutput, this.results.getFirst().result().getItem());
    }

    @Override
    public AlchemicalFurnaceRecipe buildRecipe(ResourceLocation id) {
        return new AlchemicalFurnaceRecipe(this.ingredients, this.processingTime, this.results, this.resultFallback);
    }

    @Override
    public String getRecipeSubfolder() {
        return "alchemical_furnace";
    }
}
