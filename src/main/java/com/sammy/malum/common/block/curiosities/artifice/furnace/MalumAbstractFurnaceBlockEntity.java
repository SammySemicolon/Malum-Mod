package com.sammy.malum.common.block.curiosities.artifice.furnace;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.recipe.furnace.MalumAbstractFurnaceRecipe;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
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

import java.util.Optional;

public abstract class MalumAbstractFurnaceBlockEntity<I extends RecipeInput, R extends MalumAbstractFurnaceRecipe<I>> extends LodestoneBlockEntity implements IInventoryCapabilityProvider {
    public int litTime;
    public int litDuration;
    public int cookingProgress;
    public int cookingTotalTime;
    private boolean stalling;
    protected final ContainerData dataAccess;
    private final RecipeType<R> recipeType;
    private final NonNullList<ItemStack> currentOutputRolled = NonNullList.create();
    private Optional<R> cachedRecipe = Optional.empty();

    public MalumAbstractFurnaceBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipeType) {
        super(type, pos, state);
        this.dataAccess = createDataAccess();
        this.recipeType = recipeType;
    }

    //TODO:
    // 1. Pre-validation should also be checked right before the recipe finishes, in case the condition isn't true anymore.
    //    Enter stalling mode in that case probably.
    // 2. Removing the current input doesn't stop the process, cuz of the caching
    // 3. Rn, when stalling mode is entered the progress stops right there.
    //    Instead it should probably proceed until the end and then wait.
    @Override
    public void serverTick(ServerLevel level) {
        boolean shouldSync = false;
        if (this.isLit()) {
            this.litTime--;
        }

        if (isStalling()) {
            this.stalling = failedFillingOutput(this.currentOutputRolled, true);
        } else {
            if (this.isLit() || (hasFuel() && hasInput())) {
                if (!hasInput()) {
                    resetProgress();
                }

                if (this.currentOutputRolled.isEmpty()) {
                    var optionalRecipeHolder = getValidRecipe(level);
                    boolean isCached = optionalRecipeHolder.equals(this.cachedRecipe);
                    if (isCached || optionalRecipeHolder.isPresent()) {
                        validateAndRoll(level, optionalRecipeHolder.get(), isCached);
                    }
                } else if (!failedFillingOutput(this.currentOutputRolled, true)) { //In case the output is already full when starting
                    if (!isLit()) {
                        shouldSync = lightFurnace();
                    }

                    if (isLit() && this.cachedRecipe.isPresent()) { //I don't think there is a case where the cachedRecipe isn't present at this point (?)
                        shouldSync = process(this.cachedRecipe.get(), this.currentOutputRolled, level);
                    } else {
                        resetProgress();
                    }
                }
            } else if (this.cookingProgress > 0) {
                this.cookingProgress = Mth.clamp(this.cookingProgress - 2, 0, this.cookingTotalTime);
            }
        }


        if (shouldSync) {
            this.setDirty();
        }

    }

    private void validateAndRoll(ServerLevel level, R recipe, boolean isCached) {
        if (optionalPreValidation(level, recipe)) {
            rollOutputs(recipe.getFurnaceResults(), recipe.getResultFallback(), level.getRandom());
            if (!isCached) {
                this.cachedRecipe = Optional.of(recipe);
            }
        } else {
            resetProgress();
        }
    }

    //Tries to light the furnace and returns true (for syncing) if successful
    private boolean lightFurnace() {
        int newLitTime = this.getBurnDuration(this.getFuelStack());
        this.litTime = newLitTime;
        this.litDuration = newLitTime;
        if (newLitTime > 0) {
            var fuelStack = this.getFuelStack();
            var inv = this.inventory();
            int fuelSlot = 0;
            if (fuelStack.hasCraftingRemainingItem()) {
                inv.setStackInSlot(fuelSlot, fuelStack.getCraftingRemainingItem());
            } else if (!fuelStack.isEmpty()) {
                fuelStack.shrink(1);
                if (fuelStack.isEmpty()) {
                    inv.setStackInSlot(fuelSlot, fuelStack.getCraftingRemainingItem());
                }
            }
            return true;
        }
        return false;
    }

    protected void rollOutputs(NonNullList<MalumSizedChanceResult> results, Optional<ItemStack> fallback, RandomSource random) {
        if (!this.currentOutputRolled.isEmpty()) return;
        if (results.isEmpty()) return;

        for (MalumSizedChanceResult result : results) {
            float rand = random.nextFloat();
            if (rand < result.chance()) {
                this.currentOutputRolled.add(result.result().copy());
            }
        }

        if (this.currentOutputRolled.isEmpty() && fallback.isPresent()) {
            this.currentOutputRolled.add(fallback.get().copy());
        }
    }

    protected boolean process(R recipe, NonNullList<ItemStack> results, ServerLevel serverLevel) {
        ++this.cookingProgress;
        this.cookingTotalTime = recipe.getProcessingTime();
        if (this.cookingProgress < this.cookingTotalTime) {
            return false;
        } else {
            if (failedFillingOutput(results, false)) {
                this.stalling = true;
                this.cookingProgress = recipe.getProcessingTime();
                //TODO: furnace needs to enter a stalling state here. (almost done)
                // While stalling, the furnace will only ever tick to decrement its fuel
                // progress is to be kept at max, indicating the furnace is done but cannot proceed for another reason
                // stalling state is turned off as soon as there is room in the output menu, or the furnace stops burning
                // (additional fuel items are not consumed if the furnace is stalling)
                MalumMod.LOGGER.info("Was not able to insert all result items for recipetype {}", recipe.getType());
            }
            if (!isStalling()) {
                resetProgress();
                this.inventory().shrinkAllInputs();
                onFinishRecipe(recipe, serverLevel);
            }
            return true;
        }
    }

    private boolean failedFillingOutput(NonNullList<ItemStack> results, boolean simulate) {
        int resultAmount = results.size();
        int filledProgress = 0;
        for (ItemStack result : results) {
            if (this.inventory().fillOutputSlotsStacked(result, simulate).isEmpty()) {
                filledProgress++;
            }
        }
        return filledProgress < resultAmount;
    }

    public void resetProgress() {
        if (!isStalling()) {
            this.cookingProgress = 0;
            this.currentOutputRolled.clear();
        }
    }

    public Optional<R> getValidRecipe(Level level) {
        if (this.cachedRecipe.isPresent() && this.cachedRecipe.get().matches(getRecipeInput(), level)) {
            return cachedRecipe;
        }
        return hasInput() ? Optional.ofNullable(LodestoneRecipeSearch.search(level, recipeType).findRecipe(getRecipeInput())) : Optional.empty();
    }

    @Override
    public IItemHandler getInventory(Direction direction) { //TODO check if we actually need this interface
        return inventory();
    }

    public boolean isLit() {
        return litTime > 0;
    }

    public boolean hasFuel() {
        return !getFuelStack().isEmpty();
    }

    public ItemStack getFuelStack() {
        return inventory().getStackInSlot(0);
    }

    public boolean hasInput() {
        return inventory().getItemsInSection(1).stream().anyMatch(i -> !i.isEmpty());
    }

    public boolean isStalling() {
        return stalling;
    }

    protected abstract MalumFurnaceBlockItemStackHandler inventory();

    protected abstract I getRecipeInput();

    protected abstract int getBurnDuration(ItemStack fuel);

    //In case other aspects need to be validated before outputs are rolled and cooking progress starts
    protected boolean optionalPreValidation(ServerLevel level, R recipe) {
        return true;
    }

    protected void onFinishRecipe(R recipe, ServerLevel level) {}

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.inventory().save(registries, tag);
        tag.putInt("BurnTime", this.litTime);
        tag.putInt("CookTime", this.cookingProgress);
        tag.putInt("CookTimeTotal", this.cookingTotalTime);
    }

    @Override
    public void loadAdditional(CompoundTag compound, HolderLookup.Provider pRegistries) {
        this.inventory().load(pRegistries, compound);
        super.loadAdditional(compound, pRegistries);
        this.litTime = compound.getInt("BurnTime");
        this.cookingProgress = compound.getInt("CookTime");
        this.cookingTotalTime = compound.getInt("CookTimeTotal");
        this.litDuration = this.getBurnDuration(this.getFuelStack());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        this.inventory().save(registries, tag);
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
