package com.sammy.malum.common.block.curiosities.artifice.furnace.alchemical;

import com.sammy.malum.common.block.curiosities.artifice.furnace.MalumFurnaceBlockItemStackHandler;
import com.sammy.malum.registry.common.MalumContainers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import team.lodestar.lodestone.modules.toolkit.inventory.LodestoneBlockEntityContainer;

public class AlchemicalFurnaceContainer extends LodestoneBlockEntityContainer<AlchemicalFurnaceBlockEntity> {

    public static final Component ALCHEMICAL_FURNACE = Component.translatable("container.malum.alchemical_furnace");
    private final ContainerData data;

    public AlchemicalFurnaceContainer(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, ContainerLevelAccess.create(playerInventory.player.level(), data.readBlockPos()), new SimpleContainerData(4));
    }

    public AlchemicalFurnaceContainer(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL, new SimpleContainerData(4));
    }

    public AlchemicalFurnaceContainer(int containerId, Inventory playerInventory, final ContainerLevelAccess access, ContainerData dataAccess) {
        super(MalumContainers.ALCHEMICAL_FURNACE.get(), containerId, playerInventory, access);
        this.data = dataAccess;
        if (blockEntity != null) {

            var itemHandler = getItemStackHandler();
            var grouping = itemHandler.getGroupingSystem();

            //fuel
            addSlot(0, 80, 114);
            //input
            grouping.processSlots(1, s -> {
                int relative = s.getRelativeIndex();
                int x = relative % 3;
                int y = relative / 3;
                int slotX = 71 + x * 18;
                int slotY = 49 + y * 18;
                addSlot(s.getSlotIndex(), slotX, slotY);
            });
            //output
            grouping.processSlots(2, s -> addSlot(s.getSlotIndex(), 138, 49 + 18 * s.getRelativeIndex()));
            //augments
            grouping.processSlots(3, s -> addSlot(s.getSlotIndex(), 22, 49 + 18 * s.getRelativeIndex()));
        }
        addDataSlots(dataAccess);
    }

    public float getBurnProgress() {
        int cookingProgress = data.get(2);
        int cookingTimeTotal = data.get(3);
        return cookingTimeTotal != 0 && cookingProgress != 0 ? Mth.clamp((float) cookingProgress / (float) cookingTimeTotal, 0.0F, 1.0F) : 0.0F;
    }

    public float getLitProgress() {
        int litDuration = data.get(1);
        if (litDuration == 0) {
            litDuration = 200;
        }

        return Mth.clamp((float) data.get(0) / (float) litDuration, 0.0F, 1.0F);
    }

    public boolean isLit() {
        return data.get(0) > 0;
    }

    @Override
    public int[] getPlayerInventoryTopLeft() {
        return new int[]{8, 158};
    }

    @Override
    public Class<AlchemicalFurnaceBlockEntity> getBlockEntityClass() {
        return AlchemicalFurnaceBlockEntity.class;
    }

    @Override
    public MalumFurnaceBlockItemStackHandler getItemStackHandler() {
        return blockEntity.inventory();
    }

    @Override
    public boolean stillValid(Player player) {
        return true; //TODO: The usual stuff
    }
}