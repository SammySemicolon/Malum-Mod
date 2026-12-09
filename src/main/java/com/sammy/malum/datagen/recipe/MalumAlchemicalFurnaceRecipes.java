package com.sammy.malum.datagen.recipe;

import com.sammy.malum.common.data.component.soulstone.StoredInSoulstoneMetal;
import com.sammy.malum.core.systems.recipe.CrystalPropertyModifier;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import com.sammy.malum.datagen.recipe.builder.AlchemicalFurnaceRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.ConjunctureCrystallariumRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.OreDerealizationRecipeBuilder;
import com.sammy.malum.registry.common.MalumContent;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

public class MalumAlchemicalFurnaceRecipes implements IConditionBuilder {

    protected static void buildRecipes(RecipeOutput recipeOutput) { //TODO add actual recipes
        new AlchemicalFurnaceRecipeBuilder(Ingredient.of(Items.DIAMOND), 1,
                new MalumSizedChanceResult(Items.EMERALD.getDefaultInstance(), 0.5F), 200)
                .save(recipeOutput);
    }
}
