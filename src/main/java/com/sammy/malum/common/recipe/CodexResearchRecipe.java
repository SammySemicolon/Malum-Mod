package com.sammy.malum.common.recipe;

import com.sammy.malum.common.data.component.ResearchNotesComponent;
import com.sammy.malum.common.item.codex.EncyclopediaArcanaItem;
import com.sammy.malum.registry.common.recipe.MalumRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

import static com.sammy.malum.registry.common.item.MalumDataComponents.*;

public class CodexResearchRecipe extends CustomRecipe {

    public static final String NAME = "codex_research";

    public CodexResearchRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !combine(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return combine(input);
    }

    private static ItemStack combine(CraftingInput input) {
        ItemStack book = ItemStack.EMPTY;
        List<ResourceLocation> notes = new ArrayList<>();
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof EncyclopediaArcanaItem) {
                if (!book.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                book = stack;
                continue;
            }
            var research = stack.get(RESEARCH_INFO);
            if (research == null) {
                return ItemStack.EMPTY;
            }
            notes.addAll(research.notes());
        }
        if (book.isEmpty() || notes.isEmpty()) {
            return ItemStack.EMPTY;
        }
        var unlocked = book.getOrDefault(UNLOCKED_RESEARCH, ResearchNotesComponent.EMPTY);
        if (unlocked.containsAll(notes)) {
            return ItemStack.EMPTY;
        }
        var result = book.copyWithCount(1);
        result.set(UNLOCKED_RESEARCH, unlocked.with(notes));
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MalumRecipeSerializers.CODEX_RESEARCH_RECIPE_SERIALIZER.get();
    }
}
