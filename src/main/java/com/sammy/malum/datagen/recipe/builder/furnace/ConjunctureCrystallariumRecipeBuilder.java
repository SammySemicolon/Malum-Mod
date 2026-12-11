package com.sammy.malum.datagen.recipe.builder.furnace;

import com.sammy.malum.common.data.component.soulstone.StoredInSoulstoneMetal;
import com.sammy.malum.common.recipe.furnace.crystallarium.ConjunctureCrystallariumRecipe;
import com.sammy.malum.core.systems.recipe.CrystalPropertyModifier;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import com.sammy.malum.datagen.recipe.builder.OreDerealizationRecipeBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import team.lodestar.lodestone.modules.toolkit.recipe.LodestoneRecipeBuilder;

import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class ConjunctureCrystallariumRecipeBuilder extends AbstractMalumFurnaceRecipeBuilder<ConjunctureCrystallariumRecipe> {

    private final Ingredient input;

    private Optional<CrystalPropertyModifier> propertyModifier;
    private Optional<StoredInSoulstoneMetal> metalData;

    public static ConjunctureCrystallariumRecipeBuilder crystallization(Ingredient input, MalumSizedChanceResult result, int processingTime) {
        return new ConjunctureCrystallariumRecipeBuilder(input, result, processingTime);
    }

    protected ConjunctureCrystallariumRecipeBuilder(Ingredient input, MalumSizedChanceResult result, int processingTime) {
        super(processingTime);
        this.input = input;
        results.add(result);
    }


    public ConjunctureCrystallariumRecipeBuilder setPropertyModifier(CrystalPropertyModifier propertyModifier) {
        this.propertyModifier = Optional.of(propertyModifier);
        return this;
    }

    public ConjunctureCrystallariumRecipeBuilder setMetalData(StoredInSoulstoneMetal metalData) {
        this.metalData = Optional.of(metalData);
        return this;
    }

    public ConjunctureCrystallariumRecipeBuilder growDefaultCrystal() {
        return setPropertyModifier(CrystalPropertyModifier.DEFAULT);
    }

    public ConjunctureCrystallariumRecipeBuilder withResultFallback(MalumSizedChanceResult resultFallback) {
        this.resultFallback = resultFallback;
        return this;
    }

    @Override
    public ConjunctureCrystallariumRecipe buildRecipe(ResourceLocation id) {
        return new ConjunctureCrystallariumRecipe(input, propertyModifier, metalData, results, Optional.ofNullable(resultFallback), processingTime);
    }

    @Override
    public String getRecipeSubfolder() {
        return "conjuncture_crystallarium";
    }
}
