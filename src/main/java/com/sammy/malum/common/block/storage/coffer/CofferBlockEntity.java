package com.sammy.malum.common.block.storage.coffer;

import com.mojang.serialization.Codec;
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
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntity;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;

public class CofferBlockEntity extends LodestoneBlockEntity implements BlockEntityDataUpdatePayload.StateUpdatePayloadResponder<CofferStorageData>, MenuProvider, WorldlyContainer {

    private final CofferItemStackHandler handler = new CofferItemStackHandler(this);
    private CofferStorageData pinStorageData = new CofferStorageData();

    public CofferBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public CofferBlockEntity(BlockPos pos, BlockState state) {
        super(MalumBlockEntities.COFFER.get(), pos, state);
    }

    public CofferItemStackHandler getItemHandler() {
        return handler;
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
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CofferContainer(id, inventory, ContainerLevelAccess.create(player.level(), getBlockPos()));
    }

    @Override
    public ItemInteractionResult onUse(Player player, InteractionHand pHand) {
        if (player instanceof ServerPlayer serverPlayer)
            serverPlayer.openMenu(this, worldPosition);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void onBreak(@Nullable Player player) {
        handler.dumpItems(level, worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        handler.save(registries, tag);
        save(tag, CofferStorageData.CODEC, "pin_data", pinStorageData);
        super.saveAdditional(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        handler.load(registries, tag);
        pinStorageData = load(tag, CofferStorageData.CODEC, "pin_data");
        super.loadAdditional(tag, registries);
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
        return direction != Direction.DOWN;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack itemStack, Direction direction) {
        return direction == Direction.DOWN;
    }

    @Override
    public int getContainerSize() {
        return 54;
    }

    @Override
    public boolean isEmpty() {
        return handler.isEmpty();
    }

    @Override
    public ItemStack getItem(int index) {
        return handler.getStackInSlot(index);
    }

    @Override
    public ItemStack removeItem(int index, int amount) {
        return handler.extractItem(index, amount, false);
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return handler.extractItem(index, handler.getStackInSlot(index).getCount(), false);
    }

    @Override
    public void setItem(int index, ItemStack itemStack) {
        handler.setStackInSlot(index, itemStack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        handler.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.empty();
    }
}
