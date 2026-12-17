package com.sammy.malum.common.recipe.furnace.crystallarium;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.data.component.soulstone.StoredInSoulstoneMetal;
import com.sammy.malum.core.systems.recipe.CrystalPropertyModifier;
import com.sammy.malum.common.recipe.furnace.MalumAbstractFurnaceRecipe;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import com.sammy.malum.registry.common.recipe.MalumRecipeSerializers;
import com.sammy.malum.registry.common.recipe.MalumRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class ConjunctureCrystallariumRecipe extends MalumAbstractFurnaceRecipe<SingleRecipeInput> {

    public static final MapCodec<ConjunctureCrystallariumRecipe> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            Ingredient.CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
            CrystalPropertyModifier.CODEC.optionalFieldOf("crystal_to_grow").forGetter(recipe -> recipe.crystalToGrow),
            StoredInSoulstoneMetal.CODEC.optionalFieldOf("metal_data").forGetter(recipe -> recipe.metalData),
            NonNullList.codecOf(MalumSizedChanceResult.CODEC).validate(l -> !l.isEmpty() && l.size() <= 3
                    ? DataResult.success(l)
                    : DataResult.error(() -> "The recipe must have at least 1 result but no more than 3")).fieldOf("results").forGetter(MalumAbstractFurnaceRecipe::getFurnaceResults),
            MalumSizedChanceResult.CODEC.optionalFieldOf("fallback").forGetter(MalumAbstractFurnaceRecipe::getResultFallback),
            Codec.INT.optionalFieldOf("processing_time", 0).forGetter(MalumAbstractFurnaceRecipe::getProcessingTime)
    ).apply(obj, ConjunctureCrystallariumRecipe::new));

    public static final String NAME = "conjuncture_crystallarium";
    private final Ingredient input;
    private final Optional<CrystalPropertyModifier> crystalToGrow;
    private final Optional<StoredInSoulstoneMetal> metalData;

    public ConjunctureCrystallariumRecipe(Ingredient input, Optional<CrystalPropertyModifier> crystalToGrow, Optional<StoredInSoulstoneMetal> metalData, NonNullList<MalumSizedChanceResult> results, Optional<MalumSizedChanceResult> resultFallback, int processingTime) {
        super(results, resultFallback, processingTime);
        this.input = input;
        this.crystalToGrow = crystalToGrow;
        this.metalData = metalData;
    }

    @Override
    public boolean matches(SingleRecipeInput singleRecipeInput, Level level) {
        return this.input.test(singleRecipeInput.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput singleRecipeInput, HolderLookup.Provider provider) {
        return getResultItem(provider).copy();
    }

    @Override
    public boolean canCraftInDimensions(int i, int i1) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return this.getFurnaceResults().getFirst().result();
    }

    public Ingredient getInput() {
        return input;
    }

    public Optional<CrystalPropertyModifier> getCrystalToGrow() {
        return crystalToGrow;
    }

    public Optional<StoredInSoulstoneMetal> getMetalData() {
        return metalData;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MalumRecipeSerializers.CONJUNCTURE_CRYSTALLARIUM_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return MalumRecipeTypes.CONJUNCTURE_CRYSTALLARIUM.get();
    }
}
