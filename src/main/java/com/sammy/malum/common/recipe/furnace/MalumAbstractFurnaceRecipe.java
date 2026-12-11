package com.sammy.malum.common.recipe.furnace;

import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import net.minecraft.core.NonNullList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.Optional;

public abstract class MalumAbstractFurnaceRecipe<I extends RecipeInput> implements Recipe<I> {
    private final int processingTime;
    private final NonNullList<MalumSizedChanceResult> results;
    private final MalumSizedChanceResult resultFallback;

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public MalumAbstractFurnaceRecipe(NonNullList<MalumSizedChanceResult> results, Optional<MalumSizedChanceResult> resultFallback, int processingTime) {
        this.results = results;
        this.resultFallback = resultFallback.orElse(null);
        this.processingTime = processingTime;
    }

    public NonNullList<MalumSizedChanceResult> getFurnaceResults() {
        return results;
    }

    public int getProcessingTime() {
        return processingTime;
    }

    public Optional<MalumSizedChanceResult> getResultFallback() {
        return Optional.ofNullable(resultFallback);
    }

    public NonNullList<ItemStack> rollItems(RandomSource random) {
        NonNullList<ItemStack> list = NonNullList.create();
        if (results.isEmpty()) {
            return list;
        }
        for (MalumSizedChanceResult result : results) {
            result.roll(random).ifPresent(list::add);
        }
        if (list.isEmpty() && resultFallback != null) {
            resultFallback.roll(random).ifPresent(list::add);
        }
        return list;
    }
}