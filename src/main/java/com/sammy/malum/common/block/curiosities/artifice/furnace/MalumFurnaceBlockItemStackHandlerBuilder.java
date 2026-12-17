package com.sammy.malum.common.block.curiosities.artifice.furnace;

import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryGroupingSystem;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryInsertCondition;
import team.lodestar.lodestone.modules.toolkit.inventory.handler.LodestoneItemStackBlockHandlerBuilder;

public class MalumFurnaceBlockItemStackHandlerBuilder extends LodestoneItemStackBlockHandlerBuilder {

    protected MalumFurnaceBlockItemStackHandlerBuilder(LodestoneBlockEntity parent, InventoryGroupingSystem groupingSystem) {
        super(parent);
        setGroupingSystem(groupingSystem);
    }

    @Override
    public MalumFurnaceBlockItemStackHandler build() {
        return new MalumFurnaceBlockItemStackHandler(parent, slotCount, allowedItemSize, groupingSystem, insertCondition, onContentsChanged);
    }
}
