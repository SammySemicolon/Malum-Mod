package com.sammy.malum.common.block.curiosities.artifice.furnace;

import com.sammy.malum.common.recipe.furnace.MalumAbstractFurnaceRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import team.lodestar.lodestone.modules.toolkit.blockentity.IInventoryCapabilityProvider;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;
import team.lodestar.lodestone.modules.toolkit.recipe.LodestoneRecipeSearch;

public abstract class MalumAbstractFurnaceBlockEntity<I extends RecipeInput, R extends MalumAbstractFurnaceRecipe<I>> extends LodestoneBlockEntity implements IInventoryCapabilityProvider {
    public int litTime;
    public int litDuration;
    public int cookingProgress;
    public int cookingTotalTime;

    protected final ContainerData dataAccess;
    private final RecipeType<R> recipeType;

    private final NonNullList<ItemStack> rolledRecipeOutputs = NonNullList.create();
    private R cachedRecipe;

    public MalumAbstractFurnaceBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipeType) {
        super(type, pos, state);
        this.dataAccess = createDataAccess();
        this.recipeType = recipeType;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.getInventory().save(registries, tag);
        tag.putInt("BurnTime", this.litTime);
        tag.putInt("CookTime", this.cookingProgress);
        tag.putInt("CookTimeTotal", this.cookingTotalTime);
    }

    @Override
    public void loadAdditional(CompoundTag compound, HolderLookup.Provider pRegistries) {
        this.getInventory().load(pRegistries, compound);
        super.loadAdditional(compound, pRegistries);
        this.litTime = compound.getInt("BurnTime");
        this.cookingProgress = compound.getInt("CookTime");
        this.cookingTotalTime = compound.getInt("CookTimeTotal");
        this.litDuration = this.getBurnDuration(this.getFuelStack());
    }

    protected abstract MalumFurnaceBlockItemStackHandler getInventory();

    protected abstract I getRecipeInput();

    protected abstract int getBurnDuration(ItemStack fuel);

    protected boolean validateRecipe(ServerLevel level, R recipe) {
        return true;
    }

    protected void onRecipeCompletion(R recipe, ServerLevel level) {}

    //TODO:
    // 1. Pre-validation should also be checked right before the recipe finishes, in case the condition isn't true anymore.
    //    Enter stalling mode in that case probably.
    // 2. Removing the current input doesn't stop the process, cuz of the caching
    // 3. Rn, when stalling mode is entered the progress stops right there.
    //    Instead it should probably proceed until the end and then wait.
    @Override
    public void serverTick(ServerLevel level) {
        boolean shouldSync = false;

        boolean lit = isLit();
        boolean fuel = hasFuel();
        boolean input = hasInput();
        if (lit) {
            litTime--;
        }

        if (lit || (fuel && input)) {
            if (input) {
                updateRecipe(level);
            } else {
                resetProgress();
            }
            if (cachedRecipe != null) {
                if (handleFuel()) {
                    shouldSync = true;
                }
                if (handleRecipe(level)) {
                    shouldSync = true;
                }
            }
        } else if (cookingProgress > 0) {
            cookingProgress = Math.max(0, cookingProgress - 2);
        }

        if (shouldSync) {
            this.setDirty();
        }
    }

    private boolean handleFuel() {
        if (litTime > 0) {
            litTime--;
        }
        if (litTime == 0) {
            var fuelStack = getFuelStack();
            int burnDuration = getBurnDuration(fuelStack);
            if (burnDuration > 0) {
                this.litTime = burnDuration;
                this.litDuration = burnDuration;
                if (fuelStack.hasCraftingRemainingItem()) {
                    var inv = getInventory();
                    inv.setStackInSlot(0, fuelStack.getCraftingRemainingItem());
                } else if (!fuelStack.isEmpty()) {
                    fuelStack.shrink(1);
                }
                return true;
            }
        }
        return false;
    }

    protected boolean handleRecipe(ServerLevel level) {
        var previous = cookingProgress;
        if (cookingProgress < cookingTotalTime) {
            cookingProgress++;
        }
        if (cookingProgress == cookingTotalTime) {
            if (previous != cookingProgress && rolledRecipeOutputs.isEmpty()) {
                rollRecipeOutputs(level.random);
            }
            boolean rolledNothing = rolledRecipeOutputs.isEmpty();
            if (rolledNothing || fillOutputSlots(rolledRecipeOutputs, true)) {
                if (!validateRecipe(level, cachedRecipe)) {
                    return false;
                }
                if (!rolledNothing) {
                    fillOutputSlots(rolledRecipeOutputs, false);
                }
                finalizeRecipe(level);
                return true;
            }
        }
        return false;
    }

    protected void finalizeRecipe(ServerLevel level) {
        getInventory().shrinkAllInputs();
        onRecipeCompletion(cachedRecipe, level);
        resetProgress();
    }

    protected void rollRecipeOutputs(RandomSource random) {
        rolledRecipeOutputs.clear();
        rolledRecipeOutputs.addAll(cachedRecipe.rollItems(random));
    }

    //TODO: Move to a general utils or somewhere into lodestone
    private boolean fillOutputSlots(NonNullList<ItemStack> results, boolean simulate) {
        int resultAmount = results.size();
        int filledProgress = 0;
        for (ItemStack result : results) {
            if (getInventory().fillOutputSlotsStacked(result, simulate).isEmpty()) {
                filledProgress++;
            }
        }
        return filledProgress == resultAmount;
    }

    public void resetProgress() {
        if (cookingProgress > 0) {
            cookingProgress = 0;
            cachedRecipe = null;
            rolledRecipeOutputs.clear();
        }
    }

    public void updateRecipe(Level level) {
        cachedRecipe = getValidRecipe(level);
        cookingTotalTime = cachedRecipe != null ? cachedRecipe.getProcessingTime() : 0;
    }

    public R getValidRecipe(Level level) {
        if (cachedRecipe != null && cachedRecipe.matches(getRecipeInput(), level)) {
            return cachedRecipe;
        }
        return hasInput() ? LodestoneRecipeSearch.search(level, recipeType).findRecipe(getRecipeInput()) : null;
    }

    @Override
    public IItemHandler getInventory(Direction direction) { //TODO check if we actually need this interface
        return getInventory();
    }

    public boolean isLit() {
        return litTime > 0;
    }

    public boolean hasFuel() {
        return !getFuelStack().isEmpty();
    }

    public ItemStack getFuelStack() {
        return getInventory().getStackInSlot(0);
    }

    public boolean hasInput() {
        return getInventory().getItemsInSection(1).stream().anyMatch(i -> !i.isEmpty());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        this.getInventory().save(registries, tag);
        return tag;
    }

    private ContainerData createDataAccess() {
        return new ContainerData()
        {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> MalumAbstractFurnaceBlockEntity.this.litTime;
                    case 1 -> MalumAbstractFurnaceBlockEntity.this.litDuration;
                    case 2 -> MalumAbstractFurnaceBlockEntity.this.cookingProgress;
                    case 3 -> MalumAbstractFurnaceBlockEntity.this.cookingTotalTime;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> MalumAbstractFurnaceBlockEntity.this.litTime = value;
                    case 1 -> MalumAbstractFurnaceBlockEntity.this.litDuration = value;
                    case 2 -> MalumAbstractFurnaceBlockEntity.this.cookingProgress = value;
                    case 3 -> MalumAbstractFurnaceBlockEntity.this.cookingTotalTime = value;
                }
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
    }
}
