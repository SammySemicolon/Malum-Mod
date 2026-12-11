package com.sammy.malum.common.recipe.furnace;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.recipe.furnace.crystallarium.ConjunctureCrystallariumRecipe;
import com.sammy.malum.core.systems.recipe.inputs.SimpleMultipleItemsInput;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import com.sammy.malum.registry.common.recipe.MalumRecipeSerializers;
import com.sammy.malum.registry.common.recipe.MalumRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.Optional;

public class AlchemicalFurnaceRecipe extends MalumAbstractFurnaceRecipe<SimpleMultipleItemsInput> {

    public static final MapCodec<AlchemicalFurnaceRecipe> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            SizedIngredient.FLAT_CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.input),
            NonNullList.codecOf(MalumSizedChanceResult.CODEC).validate(l ->
                            !l.isEmpty() && l.size() <= 3 ?
                                    DataResult.success(l) :
                                    DataResult.error(() -> "The recipe must have at least 1 result but no more than 3"))
                    .fieldOf("results").forGetter(MalumAbstractFurnaceRecipe::getFurnaceResults),
            MalumSizedChanceResult.CODEC.optionalFieldOf("fallback").forGetter(MalumAbstractFurnaceRecipe::getResultFallback),
            Codec.INT.optionalFieldOf("processing_time", 0).forGetter(MalumAbstractFurnaceRecipe::getProcessingTime)
    ).apply(obj, AlchemicalFurnaceRecipe::new));

    public static final String NAME = "alchemical_furnace";
    public final List<SizedIngredient> input;

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public AlchemicalFurnaceRecipe(List<SizedIngredient> input, NonNullList<MalumSizedChanceResult> results, Optional<MalumSizedChanceResult> resultFallback, int processingTime) {
        super(results, resultFallback, processingTime);
        this.input = input;
    }

    @Override
    public boolean matches(SimpleMultipleItemsInput input, Level level) {
        return input.testItems(this.input);
    }

    @Override
    public ItemStack assemble(SimpleMultipleItemsInput input, HolderLookup.Provider registries) {
        return getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.getFurnaceResults().getFirst().result();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MalumRecipeSerializers.ALCHEMICAL_FURNACE_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return MalumRecipeTypes.ALCHEMICAL_FURNACE.get();
    }
}
