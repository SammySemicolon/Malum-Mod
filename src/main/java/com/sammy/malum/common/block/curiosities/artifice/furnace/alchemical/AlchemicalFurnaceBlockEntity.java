package com.sammy.malum.common.block.curiosities.artifice.furnace.alchemical;

import com.sammy.malum.common.block.curiosities.artifice.furnace.MalumAbstractFurnaceBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.furnace.MalumFurnaceBlockItemStackHandler;
import com.sammy.malum.common.recipe.furnace.AlchemicalFurnaceRecipe;
import com.sammy.malum.core.systems.recipe.inputs.SimpleMultipleItemsInput;
import com.sammy.malum.registry.common.block.MalumBlockEntities;
import com.sammy.malum.registry.common.recipe.MalumRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryGroupingSystem;
import team.lodestar.lodestone.modules.toolkit.inventory.InventorySection;

public class AlchemicalFurnaceBlockEntity extends MalumAbstractFurnaceBlockEntity<SimpleMultipleItemsInput, AlchemicalFurnaceRecipe> {

    private final MalumFurnaceBlockItemStackHandler inventory = MalumFurnaceBlockItemStackHandler.create(this, new InventoryGroupingSystem(
                    new InventorySection(0).addInsertCondition(this::isFuel),
                    new InventorySection(1, 4),
                    new InventorySection(5, 8).disablePlayerAccess(),
                    new InventorySection(9, 10).disablePlayerAccess() //TODO: augments and whatever
            ))
            .build();

    public AlchemicalFurnaceBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, MalumRecipeTypes.ALCHEMICAL_FURNACE.get());
    }

    public AlchemicalFurnaceBlockEntity(BlockPos pos, BlockState state) {
        this(MalumBlockEntities.ALCHEMICAL_FURNACE.get(), pos, state);
    }

    @Override
    public ItemInteractionResult onUse(Player player, InteractionHand pHand) {
        if (player instanceof ServerPlayer serverPlayer) {
            var container = new SimpleMenuProvider((containerId, inventory, player1) ->
                    new AlchemicalFurnaceContainer(containerId, inventory, ContainerLevelAccess.create(player1.level(), getBlockPos()), this.dataAccess),
                    AlchemicalFurnaceContainer.ALCHEMICAL_FURNACE
            );
            serverPlayer.openMenu(container, buf -> buf.writeBlockPos(this.getBlockPos()));
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void clientTick(Level level) {

    }

    @Override
    protected MalumFurnaceBlockItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    protected SimpleMultipleItemsInput getRecipeInput() {
        var inputStack = inventory.getItemsInSection(1);
        return new SimpleMultipleItemsInput(inputStack);
    }

    @Override
    protected int getBurnDuration(ItemStack fuel) {
        var burnData = fuel.getItemHolder().getData(NeoForgeDataMaps.FURNACE_FUELS);
        return burnData != null ? burnData.burnTime() : 0;
    }

    private boolean isFuel(ItemStack stack) {
        return stack.getItemHolder().getData(NeoForgeDataMaps.FURNACE_FUELS) != null;
    }
}