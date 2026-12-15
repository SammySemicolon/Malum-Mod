package com.sammy.malum.common.container;

import com.sammy.malum.common.block.storage.coffer.CofferBlockEntity;
import com.sammy.malum.common.block.storage.coffer.CofferStorageData;
import com.sammy.malum.registry.common.MalumContainers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import team.lodestar.lodestone.modules.toolkit.inventory.LodestoneBlockEntityContainer;
import team.lodestar.lodestone.modules.toolkit.inventory.handler.LodestoneItemStackBlockHandler;

public class CofferContainer extends LodestoneBlockEntityContainer<CofferBlockEntity> {
    public CofferContainer(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, ContainerLevelAccess.create(playerInventory.player.level(), data.readBlockPos()));
    }

    public CofferContainer(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public CofferContainer(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(MalumContainers.COFFER.get(), containerId, playerInventory, access);
        if (blockEntity != null) {
            var itemHandler = getItemStackHandler();
            for (int i = 0; i < itemHandler.getSlotCount(); i++) {
                int x = 42 + (i % 9) * 18;
                int y = 35 + (i / 9) * 18;
                addSlot(i, x, y);
            }
        }
    }

    @Override
    public int[] getPlayerInventoryTopLeft() {
        return new int[]{43, 174};
    }

    @Override
    public Class<CofferBlockEntity> getBlockEntityClass() {
        return CofferBlockEntity.class;
    }

    @Override
    public LodestoneItemStackBlockHandler getItemStackHandler() {
        return blockEntity.getInventory();
    }

    public CofferStorageData getStateData() {
        return blockEntity.getStateData();
    }

    public boolean[] createPinArray() {
        var stateData = blockEntity.getStateData();
        return stateData.createPinArray();
    }

    @Override
    public boolean stillValid(Player player) {
        return true; //TODO Wildcard had something going here but i forgor
    }
}