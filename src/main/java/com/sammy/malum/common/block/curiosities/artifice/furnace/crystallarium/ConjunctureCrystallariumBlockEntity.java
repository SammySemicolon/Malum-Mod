package com.sammy.malum.common.block.curiosities.artifice.furnace.crystallarium;

import com.sammy.malum.common.block.curiosities.artifice.furnace.MalumAbstractFurnaceBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.furnace.MalumFurnaceBlockItemStackHandler;
import com.sammy.malum.common.block.soulstone.SoulstoneBudBlockEntity;
import com.sammy.malum.common.recipe.furnace.crystallarium.ConjunctureCrystallariumRecipe;
import com.sammy.malum.registry.common.MalumDataMaps;
import com.sammy.malum.registry.common.block.MalumBlockEntities;
import com.sammy.malum.registry.common.recipe.MalumRecipeTypes;
import com.sammy.malum.visual_effects.block.ConjunctureCrystallariumParticleEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.blockentity.*;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryGroupingSystem;
import team.lodestar.lodestone.modules.toolkit.inventory.InventorySection;

import java.util.Collections;

import static com.sammy.malum.common.block.curiosities.artifice.furnace.crystallarium.ConjunctureCrystallariumContainer.*;

public class ConjunctureCrystallariumBlockEntity extends MalumAbstractFurnaceBlockEntity<SingleRecipeInput, ConjunctureCrystallariumRecipe> {

    private final MalumFurnaceBlockItemStackHandler inv = MalumFurnaceBlockItemStackHandler.create(this, new InventoryGroupingSystem(
                    new InventorySection(0).addInsertCondition(this::isFuel),
                    new InventorySection(1),
                    new InventorySection(2, 4).disablePlayerAccess()
            ))
            .build();

    public ConjunctureCrystallariumBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, MalumRecipeTypes.CONJUNCTURE_CRYSTALLARIUM.get());
    }

    public ConjunctureCrystallariumBlockEntity(BlockPos pos, BlockState state) {
        this(MalumBlockEntities.CONJUNCTURE_CRYSTALLARIUM.get(), pos, state);
    }

    @Override
    public ItemInteractionResult onUse(Player player, InteractionHand pHand) {
        if (player instanceof ServerPlayer serverPlayer) {
            var container = new SimpleMenuProvider((w, p, pl) -> new ConjunctureCrystallariumContainer(w, p, ContainerLevelAccess.create(pl.level(), getBlockPos()), this.dataAccess), CONJUNCTURE_CRYSTALLARIUM);
            serverPlayer.openMenu(container, buf -> buf.writeBlockPos(this.getBlockPos()));
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void clientTick(Level level) {
        ConjunctureCrystallariumParticleEffects.passiveCrystallariumParticles(this);
    }

    @Override
    protected MalumFurnaceBlockItemStackHandler getInventory() {
        return inv;
    }

    /**
     * For this BE the method checks if there is a crystal that might grow. <br>
     * If so, the method has to validate that the int operation that is executed later can succeed for this crystal with the given block property.
     *
     */
    @Override
    protected boolean validateRecipe(ServerLevel level, ConjunctureCrystallariumRecipe recipe) {
        var posAbove = this.getBlockPos().above();
        var stateAbove = level.getBlockState(posAbove);
        var optional = recipe.getCrystalToGrow();
        if (optional.isEmpty()) return true; //If no crystal is required to grow, then just proceed.

        var crystal = optional.get();
        var crystalBlock = crystal.getBlock();
        if (!stateAbove.is(crystalBlock)) {
            return false;
        }
        var propertyOptional = crystal.getOptionalIntProperty(crystalBlock.getStateDefinition());
        if (propertyOptional.isEmpty()) {
            return false;
        }
        var property = propertyOptional.get();
        var operation = crystal.operation();

        //If ADD -> don't allow if current property is maxValue or higher
        var possibleValues = property.getPossibleValues();
        var value = stateAbove.getValue(property);

        return switch (operation) {
            case ADD -> value < Collections.max(possibleValues);
            case SUBTRACT -> value > Collections.min(possibleValues);
        };
    }

    /**
     * If recipe requires a crystal to grow and has this crystal block placed above, it will execute the property modification.
     */
    @Override
    protected void onRecipeCompletion(ConjunctureCrystallariumRecipe recipe, ServerLevel level) {
        var optional = recipe.getCrystalToGrow();
        if (optional.isEmpty()) return;

        var crystal = optional.get();
        var posAbove = getBlockPos().above();
        var stateAbove = level.getBlockState(posAbove);
        if (!stateAbove.isAir() && !stateAbove.is(crystal.getBlock())) return;

        var modifiedState = crystal.modify(stateAbove);
        level.setBlock(posAbove, modifiedState, Block.UPDATE_CLIENTS);

        //No special handling for other crystals for now
        if (level.getBlockEntity(posAbove) instanceof SoulstoneBudBlockEntity blockEntity && recipe.getMetalData().isPresent()) {
            blockEntity.budData = blockEntity.budData.addMetal(recipe.getMetalData().get(), 5);
        }
    }

    @Override
    protected SingleRecipeInput getRecipeInput() {
        var inputStack = getInventory().getStackInSlot(1);
        return new SingleRecipeInput(inputStack);
    }

    @Override
    protected int getBurnDuration(ItemStack fuel) {
        var burnData = fuel.getItemHolder().getData(MalumDataMaps.CONJUNCTURE_CRYSTALLARIUM_FUEL);
        return burnData != null ? burnData.burnTime() : 0;
    }

    private boolean isFuel(ItemStack stack) {
        return stack.getItemHolder().getData(MalumDataMaps.CONJUNCTURE_CRYSTALLARIUM_FUEL) != null;
    }
}