package com.sammy.malum.common.block;

import com.sammy.malum.registry.common.MalumTags;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.modules.toolkit.inventory.*;
import team.lodestar.lodestone.modules.toolkit.inventory.handler.LodestoneItemStackBlockHandlerBuilder;
import team.lodestar.lodestone.modules.toolkit.inventory.handler.LodestoneItemStackHandler;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class MalumBlockItemStackHandlerBuilder extends LodestoneItemStackBlockHandlerBuilder {

    protected MalumBlockItemStackHandlerBuilder(LodestoneBlockEntity parent) {
        super(parent);
    }


    @Override
    public MalumBlockItemStackHandlerBuilder setSlotCount(int slotCount) {
        return (MalumBlockItemStackHandlerBuilder) super.setSlotCount(slotCount);
    }

    @Override
    public MalumBlockItemStackHandlerBuilder limitItemSize(int allowedItemSize) {
        return (MalumBlockItemStackHandlerBuilder) super.limitItemSize(allowedItemSize);
    }

    @Override
    public MalumBlockItemStackHandlerBuilder onContentsChanged(Runnable contentsChangeBehavior) {
        return (MalumBlockItemStackHandlerBuilder) super.onContentsChanged(contentsChangeBehavior);
    }

    @Override
    public MalumBlockItemStackHandlerBuilder setInsertCondition(InventoryInsertCondition insertCondition) {
        return (MalumBlockItemStackHandlerBuilder) super.setInsertCondition(insertCondition);
    }

    @Override
    public MalumBlockItemStackHandler build() {
        return new MalumBlockItemStackHandler(parent, slotCount, allowedItemSize, groupingSystem, insertCondition, onContentsChanged);
    }

    public MalumBlockItemStackHandlerBuilder onlyAugments() {
        setInsertCondition(p -> p.is(MalumTags.Items.AUGMENTS) && !p.is(MalumTags.Items.CORE_AUGMENTS));
        return this;
    }

    public MalumBlockItemStackHandlerBuilder onlyCoreAugments() {
        setInsertCondition(p -> p.is(MalumTags.Items.CORE_AUGMENTS));
        return this;
    }

    public MalumBlockItemStackHandlerBuilder onlySpirits() {
        setInsertCondition(s -> s.is(MalumTags.Items.SPIRITS));
        return this;
    }

    public MalumBlockItemStackHandlerBuilder noSpirits() {
        setInsertCondition(p -> !p.is(MalumTags.Items.SPIRITS));
        return this;
    }
}