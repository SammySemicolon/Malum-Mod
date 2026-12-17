package com.sammy.malum.common.block.storage.coffer;

import com.mojang.serialization.Codec;
import com.sammy.malum.common.block.MalumBlockItemStackHandler;
import com.sammy.malum.common.block.curiosities.artifice.furnace.MalumFurnaceBlockItemStackHandler;
import com.sammy.malum.common.container.CofferContainer;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import com.sammy.malum.registry.common.block.MalumBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.modules.toolkit.blockentity.IInventoryCapabilityProvider;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;
import team.lodestar.lodestone.modules.toolkit.inventory.InventoryGroupingSystem;
import team.lodestar.lodestone.modules.toolkit.inventory.InventorySection;
import team.lodestar.lodestone.modules.toolkit.inventory.handler.LodestoneItemStackBlockHandler;

public class CofferBlockEntity extends LodestoneBlockEntity implements BlockEntityDataUpdatePayload.StateUpdatePayloadResponder<CofferStorageData>, MenuProvider, Nameable, IInventoryCapabilityProvider {

    private final MalumBlockItemStackHandler inventory = MalumBlockItemStackHandler.create(this)
            .setSlotCount(54)
            .build();

    private CofferStorageData pinStorageData = new CofferStorageData();
    private Component name;

    public CofferBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public CofferBlockEntity(BlockPos pos, BlockState state) {
        super(MalumBlockEntities.COFFER.get(), pos, state);
    }

    public MalumBlockItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        inventory.save(registries, tag);
        save(tag, CofferStorageData.CODEC, "pin_data", pinStorageData);
        if (name != null) {
            tag.putString("CustomName", Component.Serializer.toJson(name, registries));
        }
        super.saveAdditional(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        inventory.load(registries, tag);
        pinStorageData = load(tag, CofferStorageData.CODEC, "pin_data");
        if (tag.contains("CustomName", 8)) {
            name = parseCustomNameSafe(tag.getString("CustomName"), registries);
        }
        super.loadAdditional(tag, registries);
    }

    @Override
    public ItemInteractionResult onUse(Player player, InteractionHand pHand) {
        if (player instanceof ServerPlayer serverPlayer)
            serverPlayer.openMenu(this, worldPosition);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CofferContainer(id, inventory, ContainerLevelAccess.create(player.level(), getBlockPos()));
    }

    @Override
    public void acceptStateData(ServerLevel level, CofferStorageData data) {
        setStateData(data);
    }

    @Override
    public void setStateData(CofferStorageData data) {
        pinStorageData = data;
    }

    @Override
    public CofferStorageData getStateData() {
        return pinStorageData;
    }

    @Override
    public Codec<CofferStorageData> getStateDataCodec() {
        return CofferStorageData.CODEC;
    }

    @Override
    public IItemHandler getInventory(Direction direction) {
        return inventory;
    }

    @Override
    public void onBreak(@Nullable Player player) {
        inventory.dumpItems(level, worldPosition);
    }

    @Override
    public @NotNull Component getName() {
        if (name == null) {
            return getBlock().getName();
        }
        return name;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return getName();
    }
}
