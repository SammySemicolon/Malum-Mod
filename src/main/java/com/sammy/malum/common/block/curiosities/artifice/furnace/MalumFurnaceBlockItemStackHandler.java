package com.sammy.malum.common.block.curiosities.artifice.furnace;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryGroupingSystem;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryInsertCondition;
import team.lodestar.lodestone.modules.toolkit.inventory.InventorySection;
import team.lodestar.lodestone.modules.toolkit.inventory.handler.LodestoneItemStackBlockHandler;

import java.util.List;

public class MalumFurnaceBlockItemStackHandler extends LodestoneItemStackBlockHandler {

    public static MalumFurnaceBlockItemStackHandlerBuilder create(LodestoneBlockEntity parent, InventoryGroupingSystem groupingSystem) {
        return new MalumFurnaceBlockItemStackHandlerBuilder(parent, groupingSystem);
    }

    public MalumFurnaceBlockItemStackHandler(LodestoneBlockEntity parent, int slotCount, int allowedItemSize, InventoryGroupingSystem groupingSystem, InventoryInsertCondition insertCondition, Runnable contentsChangeBehavior) {
        super(parent, slotCount, allowedItemSize, groupingSystem, insertCondition, contentsChangeBehavior);
    }

    @Override
    public void onContentsChanged(int slot) {
        super.onContentsChanged(slot);
        parent.setDirty();
    }

    public List<ItemStack> getItemsInSection(int sectionIndex) {
        return getGroupingSystem().getItemsInSection(this, sectionIndex);
    }

    //TODO rewrite to use existing lodestone inventory infrastructure
    //Copied & modified from ItemHandlerHelper
    public ItemStack fillOutputSlots(ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return stack;
        }
        int[] outputSlots = this.getOutputSlots();
        for (int i : outputSlots) {
            stack = this.insertItem(i, stack, simulate);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }

        return stack;
    }

    //TODO rewrite to use existing lodestone inventory infrastructure
    /** Copied & modified from ItemHandlerHelper. Original javadoc: <br>
     * Inserts the ItemStack into the inventory, filling up already present stacks first.
     * This is equivalent to the behaviour of a player picking up an item. <br>
     * Note: This function stacks items without subtypes with different metadata together.
     */
    public ItemStack fillOutputSlotsStacked(ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return stack;
        }

        // not stackable -> just insert into a new slot
        if (!stack.isStackable()) {
            return this.fillOutputSlots(stack, simulate);
        }

        int[] outputSlots = this.getOutputSlots();

        // go through the inventory and try to fill up already existing items
        for (int i : outputSlots) {
            ItemStack slot = this.getStackInSlot(i);
            if (ItemStack.isSameItemSameComponents(slot, stack)) {
                stack = this.insertItem(i, stack, simulate);

                if (stack.isEmpty()) {
                    break;
                }
            }
        }


        // insert remainder into empty slots
        if (!stack.isEmpty()) {
            // find empty slot
            for (int i : outputSlots) {
                if (this.getStackInSlot(i).isEmpty()) {
                    stack = this.insertItem(i, stack, simulate);
                    if (stack.isEmpty()) {
                        break;
                    }
                }
            }
        }

        return stack;
    }

    public void shrinkAllInputs() {
        getGroupingSystem().processSlots(1, s -> {
            int index = s.getSlotIndex();
            var stack = this.getStackInSlot(index);
            if (stack.hasCraftingRemainingItem()) {
                var remainder = stack.getCraftingRemainingItem();
                setStackInSlot(index, remainder);
            } else {
                stack.shrink(1);
            }
        });
    }

    public int[] getOutputSlots() {
        return getGroupingSystem().getSection(2).getSlotArray();
    }
}
